package br.unitins.exceptions.mapper;

import br.unitins.exceptions.ConflictException;
import br.unitins.exceptions.ProblemDetail;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class ConflictExceptionMapper implements ExceptionMapper<ConflictException> {

    @Override
    public Response toResponse(ConflictException exception) {
        String message = exception.getMessage() != null && !exception.getMessage().isBlank()
                ? exception.getMessage()
                : "Conflito com o estado atual do recurso.";

        ProblemDetail detail = new ProblemDetail(
                "urn:kuasys:problem:conflict",
                "Conflict",
                Response.Status.CONFLICT.getStatusCode(),
                message,
                null,
                LocalDateTime.now(),
                null
        );

        return Response.status(Response.Status.CONFLICT)
                .entity(detail)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
