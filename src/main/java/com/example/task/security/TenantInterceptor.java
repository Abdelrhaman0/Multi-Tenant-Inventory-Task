package com.example.task.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * Intercepts all requests to extract and validate the X-Tenant-Id header.
 * Admin endpoints (/admin/**) are excluded from tenant validation.
 */
@Component
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // Admin endpoints don't require tenant context
        if (requestURI.startsWith("/admin")) {
            return true;
        }

        String tenantIdHeader = request.getHeader("X-Tenant-Id");

        if (tenantIdHeader == null || tenantIdHeader.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Missing X-Tenant-Id header\"}");
            return false;
        }

        try {
            UUID tenantId = UUID.fromString(tenantIdHeader);
            TenantContext.setCurrentTenantId(tenantId);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Invalid X-Tenant-Id format. Must be a valid UUID.\"}");
            return false;
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContext.clear();
    }
}
