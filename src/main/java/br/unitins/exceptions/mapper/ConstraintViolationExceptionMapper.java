package br.unitins.exceptions.mapper;

import br.unitins.exceptions.ProblemDetail;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        Map<String, String> errors = new LinkedHashMap<>();

        for (ConstraintViolation<?> violation : exception.getConstraintViolations()) {
            String field = extractFieldName(violation.getPropertyPath());
            errors.merge(field, violation.getMessage(), (existing, incoming) -> existing + "; " + incoming);
        }

        ProblemDetail detail = new ProblemDetail(
                "urn:kuasys:problem:validation",
                "Validation Error",
                Response.Status.BAD_REQUEST.getStatusCode(),
                "Um ou mais campos estão inválidos.",
                null,
                LocalDateTime.now(),
                errors
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(detail)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private String extractFieldName(Path propertyPath) {
        if (propertyPath == null) {
            return "parametro";
        }
        StringBuilder sb = new StringBuilder();
        String lastNode = null;
        for (Path.Node node : propertyPath) {
            lastNode = node.toString();
            ElementKind kind = node.getKind();
            if (kind == ElementKind.METHOD || kind == ElementKind.PARAMETER || kind == ElementKind.CONSTRUCTOR) {
                continue;
            }
            if (!sb.isEmpty()) {
                sb.append('.');
            }
            sb.append(node);
        }
        if (!sb.isEmpty()) {
            return sb.toString();
        }
        return lastNode != null && !lastNode.isBlank() ? lastNode : "parametro";
    }
}
