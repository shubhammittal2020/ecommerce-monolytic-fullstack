package com.mittal.shopping.common.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String method = request.getMethod();
        String uri = request.getRequestURI();

        long startTime = System.nanoTime();

        log.info("Incoming request: {} {}", method, uri);

        try {

            //throw new ServletException("Testing filter exception");
            filterChain.doFilter(request, response);

        }
        finally {
            long executionTime = (System.nanoTime() - startTime) / 1_000_000;

            int status = response.getStatus();

            if (status >= 500) {
                log.error("Request Failed: {} {} | Status: {} | Time: {} ms",
                        method, uri, status, executionTime);
            } else if (status >= 400) {
                log.warn("Request Error: {} {} | Status: {} | Time: {} ms",
                        method, uri, status, executionTime);
            } else {
                log.info("Request Completed: {} {} | Status: {} | Time: {} ms",
                        method, uri, status, executionTime);
            }

        }

    }

}
