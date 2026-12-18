package com.ghanshyam.receptionist.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Security guard: every /agent/** request must carry the correct X-Agent-Key header. */
@Component
public class AgentApiKeyFilter extends OncePerRequestFilter {

    private final byte[] expectedKey;

    public AgentApiKeyFilter(@Value("${agent.api-key}") String apiKey) {
        this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Only guard the agent's URLs, leave /api/** alone
        return !request.getRequestURI().startsWith("/agent/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String given = request.getHeader("X-Agent-Key");

        boolean valid = given != null
                && MessageDigest.isEqual(expectedKey, given.getBytes(StandardCharsets.UTF_8));

        if (!valid) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);   // 401
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or missing X-Agent-Key\"}");
            return;   // stop here, the request never reaches the controller
        }

        chain.doFilter(request, response);   // key is OK, let the request continue
    }
}