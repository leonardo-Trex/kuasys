package br.unitins.exceptions.mapper;

import br.unitins.exceptions.ProblemDetail;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {

    @Override
    public Response toResponse(ForbiddenException exception) {
        String message = exception.getMessage() != null && !exception.getMessage().isBlank()
                ? exception.getMessage()
                : "Acesso negado.";

        ProblemDetail detail = new ProblemDetail(
                "urn:kuasys:problem:forbidden",
                "Forbidden",
                Response.Status.FORBIDDEN.getStatusCode(),
                message,
                null,
                LocalDateTime.now(),
                null
        );

        return Response.status(Response.Status.FORBIDDEN)
                .entity(detail)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
