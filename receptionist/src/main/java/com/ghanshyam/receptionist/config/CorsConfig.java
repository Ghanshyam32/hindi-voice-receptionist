package com.ghanshyam.receptionist.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                       // only the dashboard API, not /agent/**
                .allowedOrigins("http://localhost:3000")     // the dashboard's address
                .allowedMethods("GET", "POST", "PUT", "DELETE");
        registry.addMapping("/auth/**")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("POST");
    }
}