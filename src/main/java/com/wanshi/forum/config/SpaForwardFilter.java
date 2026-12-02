package com.wanshi.forum.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * SPA 路由回退：生产构建后，非 /api 的 GET 路径统一交给 index.html，
 * 保证刷新 /boards/1 不会 404。开发期（无 dist）不生效。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SpaForwardFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean staticReady = new ClassPathResource("static/index.html").exists();
        if (staticReady
                && "GET".equals(request.getMethod())
                && !path.startsWith("/api")
                && !path.startsWith("/h2-console")
                && !path.startsWith("/actuator")
                && !path.contains(".")) {
            request.getRequestDispatcher("/index.html").forward(request, response);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
