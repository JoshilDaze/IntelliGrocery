package com.intelligrocery.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

/**
 * Middleware servlet filter that logs every inbound HTTP request and its response.
 * <p>
 * Attaches a unique {@code X-Request-Id} header to correlate logs per request.
 * Logs: method, URI, query string, remote IP, status code, and elapsed time.
 */
@Slf4j
@Component
@Order(1)
public class RequestLoggingFilter implements Filter {

    private static final String REQUEST_ID_HEADER = "X-Request-Id";

    @Override
    public void doFilter(ServletRequest servletRequest,
                         ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // Generate a correlation ID for this request
        String requestId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        response.setHeader(REQUEST_ID_HEADER, requestId);

        long startTime = System.currentTimeMillis();

        String queryString = request.getQueryString();
        String fullUri = request.getRequestURI() + (queryString != null ? "?" + queryString : "");

        log.info("[{}] --> {} {} | IP: {}",
                requestId, request.getMethod(), fullUri, request.getRemoteAddr());

        try {
            chain.doFilter(request, response);
        } finally {
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("[{}] <-- {} {} | Status: {} | Time: {}ms",
                    requestId, request.getMethod(), fullUri,
                    response.getStatus(), elapsed);
        }
    }
}
