package br.unitins.exceptions.mapper;

import br.unitins.exceptions.ProblemDetail;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException exception) {
        String message = exception.getMessage() != null && !exception.getMessage().isBlank()
                ? exception.getMessage()
                : "Recurso não encontrado.";

        ProblemDetail detail = new ProblemDetail(
                "urn:kuasys:problem:not-found",
                "Not Found",
                Response.Status.NOT_FOUND.getStatusCode(),
                message,
                null,
                LocalDateTime.now(),
                null
        );

        return Response.status(Response.Status.NOT_FOUND)
                .entity(detail)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
