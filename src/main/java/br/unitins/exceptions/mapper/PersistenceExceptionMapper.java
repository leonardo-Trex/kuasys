package br.unitins.exceptions.mapper;

import br.unitins.exceptions.ProblemDetail;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.StaleStateException;
import org.hibernate.exception.ConstraintViolationException;

import java.sql.SQLException;
import java.time.LocalDateTime;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    @Override
    public Response toResponse(PersistenceException exception) {
        if (hasCause(exception, OptimisticLockException.class) || hasCause(exception, StaleStateException.class)) {
            return buildResponse(
                    Response.Status.CONFLICT,
                    "urn:kuasys:problem:optimistic-lock",
                    "Conflict",
                    "Conflito de concorrência: o recurso foi atualizado por outra requisição. Tente novamente."
            );
        }

        String sqlState = extractSqlState(exception);
        boolean isHibernateConstraint = hasCause(exception, ConstraintViolationException.class);

        if ("23505".equals(sqlState)) {
            return buildResponse(
                    Response.Status.CONFLICT,
                    "urn:kuasys:problem:conflict",
                    "Conflict",
                    "Registro duplicado: já existe um registro com os dados informados."
            );
        }

        if ("23503".equals(sqlState)) {
            return buildResponse(
                    Response.Status.CONFLICT,
                    "urn:kuasys:problem:conflict",
                    "Conflict",
                    "Operação não permitida: o registro está vinculado a outros dados."
            );
        }

        if (isHibernateConstraint || (sqlState != null && sqlState.startsWith("23"))) {
            return buildResponse(
                    Response.Status.CONFLICT,
                    "urn:kuasys:problem:conflict",
                    "Conflict",
                    "Violação de integridade dos dados."
            );
        }

        return buildResponse(
                Response.Status.INTERNAL_SERVER_ERROR,
                "urn:kuasys:problem:internal-error",
                "Internal Server Error",
                "Erro interno ao persistir os dados."
        );
    }

    private Response buildResponse(Response.Status status, String type, String title, String message) {
        ProblemDetail detail = new ProblemDetail(
                type,
                title,
                status.getStatusCode(),
                message,
                null,
                LocalDateTime.now(),
                null
        );
        return Response.status(status)
                .entity(detail)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private boolean hasCause(Throwable throwable, Class<? extends Throwable> target) {
        Throwable current = throwable;
        while (current != null) {
            if (target.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private String extractSqlState(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException sqlException && sqlException.getSQLState() != null) {
                return sqlException.getSQLState();
            }
            current = current.getCause();
        }
        return null;
    }
}
