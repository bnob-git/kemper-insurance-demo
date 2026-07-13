package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class WebMvcConfigTest {

    private WebMvcConfig config;
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        config = new WebMvcConfig();
        objectMapper = new ObjectMapper();
        ReflectionTestUtils.setField(config, "objectMapper", objectMapper);
    }

    @Test
    public void configureMessageConverters_AddsJacksonConverter() {
        List<HttpMessageConverter<?>> converters = new ArrayList<>();

        config.configureMessageConverters(converters);

        assertEquals(1, converters.size());
        MappingJackson2HttpMessageConverter converter =
            (MappingJackson2HttpMessageConverter) converters.get(0);
        assertSame(objectMapper, converter.getObjectMapper());
        assertTrue(converter.getSupportedMediaTypes().contains(MediaType.APPLICATION_JSON));
        assertTrue(converter.getSupportedMediaTypes().contains(MediaType.APPLICATION_JSON_UTF8));
    }

    @Test
    public void addCorsMappings_ConfiguresApiPolicy() {
        CorsRegistry registry = mock(CorsRegistry.class);
        CorsRegistration registration = mock(CorsRegistration.class, RETURNS_SELF);
        when(registry.addMapping("/api/**")).thenReturn(registration);

        config.addCorsMappings(registry);

        verify(registration).allowedOrigins(
            "http://localhost:3000",
            "http://localhost:4200",
            "https://kemper-insurance.internal");
        verify(registration).allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS");
        verify(registration).allowedHeaders("*");
        verify(registration).allowCredentials(true);
        verify(registration).maxAge(3600);
    }

    @Test
    public void configureContentNegotiation_PrefersJsonWithoutParameter() {
        ContentNegotiationConfigurer configurer =
            mock(ContentNegotiationConfigurer.class, RETURNS_SELF);

        config.configureContentNegotiation(configurer);

        verify(configurer).defaultContentType(MediaType.APPLICATION_JSON);
        verify(configurer).ignoreAcceptHeader(false);
        verify(configurer).favorParameter(false);
    }

    @Test
    public void addResourceHandlers_ConfiguresStaticResources() {
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registration =
            mock(ResourceHandlerRegistration.class, RETURNS_SELF);
        when(registry.addResourceHandler("/static/**")).thenReturn(registration);

        config.addResourceHandlers(registry);

        verify(registration).addResourceLocations("/WEB-INF/static/");
        verify(registration).setCachePeriod(3600);
    }

    @Test
    public void addInterceptors_AcceptsRegistryWithoutAddingInterceptors() {
        InterceptorRegistry registry = mock(InterceptorRegistry.class);

        config.addInterceptors(registry);
    }
}
