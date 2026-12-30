package br.unitins.observability;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

@Provider
@Priority(Priorities.AUTHENTICATION - 50)
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";
    private static final String REQUEST_PROPERTY = "kuasys.correlationId";
    private static final Pattern VALID_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String incoming = requestContext.getHeaderString(CORRELATION_ID_HEADER);
        String correlationId = isValidCorrelationId(incoming)
                ? incoming.trim()
                : UUID.randomUUID().toString();

        requestContext.setProperty(REQUEST_PROPERTY, correlationId);
        MDC.put(MDC_KEY, correlationId);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        try {
            Object prop = requestContext.getProperty(REQUEST_PROPERTY);
            String correlationId = prop instanceof String s && !s.isBlank()
                    ? s
                    : UUID.randomUUID().toString();
            responseContext.getHeaders().putSingle(CORRELATION_ID_HEADER, correlationId);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private static boolean isValidCorrelationId(String value) {
        return value != null && VALID_ID.matcher(value.trim()).matches();
    }
}
