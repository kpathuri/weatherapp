package com.weather.weatherapp.config;

import jakarta.servlet.Servlet;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.reflect.Constructor;

@Configuration
@ConditionalOnProperty(name = "spring.h2.console.enabled", havingValue = "true")
public class H2ConsoleConfig {

    @Bean
    public ServletRegistrationBean<Servlet> h2ServletRegistration() {
        try {
            // H2 2.x uses org.h2.server.web.JakartaWebServlet for Jakarta EE
            Class<?> h2ServletClass = Class.forName("org.h2.server.web.JakartaWebServlet");
            Constructor<?> constructor = h2ServletClass.getDeclaredConstructor();
            Servlet h2Servlet = (Servlet) constructor.newInstance();
            
            ServletRegistrationBean<Servlet> registration = new ServletRegistrationBean<>(h2Servlet);
            registration.addUrlMappings("/h2-console/*");
            registration.setLoadOnStartup(1);
            
            return registration;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create H2 console servlet", e);
        }
    }
}
