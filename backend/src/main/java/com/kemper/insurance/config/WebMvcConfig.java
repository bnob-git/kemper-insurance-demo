package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

/**
 * Servlet (MVC) context configuration — the web-tier half of the Spring MVC split context.
 *
 * LEGACY: @EnableWebMvc must be declared explicitly and ALL MVC settings configured
 * manually via WebMvcConfigurer callbacks.
 *
 * Migration: Spring Boot + @SpringBootApplication auto-enables Web MVC via
 * WebMvcAutoConfiguration. Only override what you need via a @Configuration class
 * that implements WebMvcConfigurer (WITHOUT @EnableWebMvc, which disables auto-config).
 *
 * LEGACY NOTE: Field @Autowired — anti-pattern.
 * Migration: Use constructor injection.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {
    "com.kemper.insurance.controller",
    "com.kemper.insurance.exception"
})
public class WebMvcConfig implements WebMvcConfigurer {

    // LEGACY: Field injection — not constructor injection.
    // Migration: Use constructor injection with final fields.
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * LEGACY: Jackson message converter must be manually registered and wired
     * with the custom ObjectMapper bean.
     *
     * Migration: Spring Boot auto-configures MappingJackson2HttpMessageConverter
     * using the ObjectMapper bean from context. No manual registration needed.
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(objectMapper);
        converter.setSupportedMediaTypes(Arrays.asList(
            MediaType.APPLICATION_JSON,
            MediaType.APPLICATION_JSON_UTF8 // LEGACY: deprecated in Spring 5.2+
        ));
        converters.add(converter);
    }

    /**
     * LEGACY: CORS manually configured in WebMvcConfigurer.
     *
     * Migration: Spring Boot + Spring Security 6.x configures CORS via:
     *   - application.properties (spring.web.cors.*)
     *   - SecurityFilterChain.cors() with CorsConfigurationSource bean
     *   - Or still WebMvcConfigurer (still valid in Boot 3.x)
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(
                    "http://localhost:3000",   // React dev server
                    "http://localhost:4200",   // Angular dev server
                    "https://kemper-insurance.internal"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * LEGACY: Content negotiation configured manually.
     * Migration: Spring Boot auto-configures this — only override as needed.
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
            .defaultContentType(MediaType.APPLICATION_JSON)
            .ignoreAcceptHeader(false)
            .favorParameter(false);
    }

    /**
     * LEGACY: Static resource handler must be registered explicitly.
     * Migration: Spring Boot's WebMvcAutoConfiguration registers ResourceHandlers
     * automatically for locations in spring.web.resources.static-locations.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("/WEB-INF/static/")
                .setCachePeriod(3600);
    }

    /**
     * LEGACY: Custom request logging interceptor registered here.
     * Migration: Spring Boot provides spring-boot-actuator for HTTP traces and
     * CommonsRequestLoggingFilter via auto-configuration.
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // RequestLoggingInterceptor would be registered here in a full implementation
        // registry.addInterceptor(new RequestLoggingInterceptor()).addPathPatterns("/api/**");
    }
}
