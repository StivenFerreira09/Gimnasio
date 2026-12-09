package com.gimnasio.ms_notificaciones.config;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

public class InternalKeyFilter extends OncePerRequestFilter {

    private final String expectedKey;

    public InternalKeyFilter(String expectedKey) { this.expectedKey = expectedKey; }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        if (req.getRequestURI().startsWith("/internal/")
                && !expectedKey.equals(req.getHeader("X-Internal-Key"))) {
            res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Clave interna inválida");
            return;
        }
        chain.doFilter(req, res);
    }
}