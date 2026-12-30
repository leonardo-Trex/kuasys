package br.unitins.security;

import br.unitins.exceptions.ProblemDetail;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.LocalDateTime;

@RateLimited
@Provider
@Priority(Priorities.AUTHENTICATION - 10)
public class RateLimitFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String DECISION_PROPERTY = "kuasys.rateLimitDecision";

    @Inject
    RateLimiterService rateLimiterService;

    @Context
    RoutingContext routingContext;

    @ConfigProperty(name = "kuasys.rate-limit.enabled", defaultValue = "true")
    boolean enabled;

    @ConfigProperty(name = "kuasys.rate-limit.signup-max-requests", defaultValue = "10")
    int maxRequests;

    @ConfigProperty(name = "kuasys.rate-limit.signup-window-seconds", defaultValue = "60")
    long windowSeconds;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (!enabled) {
            return;
        }

        String clientKey = resolveClientIp(requestContext) + ":" + requestContext.getMethod() + ":" + requestContext.getUriInfo().getPath();
        RateLimiterService.RateLimitDecision decision = rateLimiterService.tryConsume(clientKey, maxRequests, windowSeconds);
        requestContext.setProperty(DECISION_PROPERTY, decision);

        if (!decision.allowed()) {
            ProblemDetail problem = new ProblemDetail(
                    "about:blank",
                    "Too Many Requests",
                    429,
                    "Limite de requisições excedido. Tente novamente em " + decision.retryAfterSeconds() + " segundos.",
                    requestContext.getUriInfo().getPath(),
                    LocalDateTime.now(),
                    null
            );

            requestContext.abortWith(Response.status(429)
                    .type(MediaType.APPLICATION_JSON)
                    .header("X-RateLimit-Limit", decision.limit())
                    .header("X-RateLimit-Remaining", 0)
                    .header("Retry-After", decision.retryAfterSeconds())
                    .entity(problem)
                    .build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        Object attr = requestContext.getProperty(DECISION_PROPERTY);
        if (attr instanceof RateLimiterService.RateLimitDecision decision) {
            responseContext.getHeaders().putSingle("X-RateLimit-Limit", decision.limit());
            responseContext.getHeaders().putSingle("X-RateLimit-Remaining", decision.remaining());
        }
    }

    private String resolveClientIp(ContainerRequestContext requestContext) {
        String forwarded = requestContext.getHeaderString("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return (comma > 0 ? forwarded.substring(0, comma) : forwarded).trim();
        }
        if (routingContext != null && routingContext.request() != null && routingContext.request().remoteAddress() != null) {
            return routingContext.request().remoteAddress().hostAddress();
        }
        return "unknown";
    }
}
