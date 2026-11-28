package com.expensetracker.app.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class InstanceIdentificationFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(InstanceIdentificationFilter.class);

    @Value("${app.instance-id:local}")
    private String instanceId;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        response.setHeader("X-Instance-Id", instanceId);

        log.info("Instance: {} | Method: {} | URI: {}",
                instanceId,
                request.getMethod(),
                request.getRequestURI());

        filterChain.doFilter(request, response);
    }
}