package com.ghanshyam.receptionist.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwt) throws Exception {
        http
            .csrf(csrf -> csrf.disable())          // not needed: we use tokens, not cookies
            .cors(Customizer.withDefaults())       // use our CorsConfig
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // no server sessions
            .authorizeHttpRequests(rules -> rules
                // Open to everyone: login/register, and the AI (it has its own API-key filter)
                .requestMatchers("/auth/**", "/agent/**", "/error").permitAll()
                // A business's data: only its own owner
                .requestMatchers("/api/businesses/{businessId}/**").access((authentication, context) ->
                        new AuthorizationDecision(
                                ownsBusiness(authentication.get(), context.getVariables().get("businessId"))))
                // Everything else (like listing ALL businesses): blocked
                .anyRequest().denyAll())
            // Not logged in → plain 401 (instead of a login web page)
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            // Read the Bearer token before Spring Security's own checks
            .addFilterBefore(new JwtAuthFilter(jwt), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** True if the logged-in owner's business is the one in the URL. */
    private static boolean ownsBusiness(Authentication auth, String businessIdInUrl) {
        return auth != null
                && auth.getPrincipal() instanceof OwnerPrincipal owner
                && owner.businessId().toString().equals(businessIdInUrl);
    }
}