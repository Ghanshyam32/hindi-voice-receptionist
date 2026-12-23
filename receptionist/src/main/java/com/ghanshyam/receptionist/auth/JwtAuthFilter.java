package com.ghanshyam.receptionist.auth;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;

/** If the request has a valid "Bearer" token, mark it as logged in. Otherwise do nothing. */
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwt;

    public JwtAuthFilter(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            try {
                OwnerPrincipal owner = jwt.parse(header.substring(7));   // text after "Bearer "
                var auth = new UsernamePasswordAuthenticationToken(owner, null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);   // "this request is owner X"
            } catch (JwtException | IllegalArgumentException e) {
                // Fake or expired token: stay "not logged in"; the security rules will return 401
            }
        }
        chain.doFilter(request, response);
    }
}