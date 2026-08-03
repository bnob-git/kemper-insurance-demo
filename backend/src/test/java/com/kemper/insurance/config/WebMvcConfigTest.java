package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.support.StaticWebApplicationContext;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.accept.ContentNegotiationManager;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Unit tests for WebMvcConfig.
 *
 * The WebMvcConfigurer callbacks are invoked directly against real registry objects,
 * so no servlet container or Spring context is started.
 *
 * LEGACY: manual message converter / CORS / resource handler registration.
 */
public class WebMvcConfigTest {

    private WebMvcConfig webMvcConfig;
    private ObjectMapper objectMapper;

    @Before
    public void setUp() {
        webMvcConfig = new WebMvcConfig();
        objectMapper = new ObjectMapper();
        // LEGACY: field injection — set via reflection instead of a constructor.
        ReflectionTestUtils.setField(webMvcConfig, "objectMapper", objectMapper);
    }

    // --------------------------------------------------------
    // configureMessageConverters
    // --------------------------------------------------------

    @Test
    public void configureMessageConverters_RegistersJacksonConverterWithConfiguredMapper() {
        List<HttpMessageConverter<?>> converters = new ArrayList<>();

        webMvcConfig.configureMessageConverters(converters);

        assertEquals(1, converters.size());
        assertTrue(converters.get(0) instanceof MappingJackson2HttpMessageConverter);
        assertSame(objectMapper,
            ((MappingJackson2HttpMessageConverter) converters.get(0)).getObjectMapper());
    }

    @Test
    public void configureMessageConverters_SupportsJsonMediaTypes() {
        List<HttpMessageConverter<?>> converters = new ArrayList<>();

        webMvcConfig.configureMessageConverters(converters);

        List<MediaType> supported =
            ((MappingJackson2HttpMessageConverter) converters.get(0)).getSupportedMediaTypes();
        assertTrue(supported.contains(MediaType.APPLICATION_JSON));
        assertEquals(2, supported.size());
    }

    @Test
    public void configureMessageConverters_AppendsToExistingConverters() {
        List<HttpMessageConverter<?>> converters = new ArrayList<>();
        HttpMessageConverter<?> preexisting = mock(HttpMessageConverter.class);
        converters.add(preexisting);

        webMvcConfig.configureMessageConverters(converters);

        assertEquals(2, converters.size());
        assertSame(preexisting, converters.get(0));
    }

    // --------------------------------------------------------
    // addCorsMappings
    // --------------------------------------------------------

    @Test
    @SuppressWarnings("unchecked")
    public void addCorsMappings_AllowsApiPathForKnownOriginsAndMethods() {
        CorsRegistry registry = new CorsRegistry();

        webMvcConfig.addCorsMappings(registry);

        Map<String, CorsConfiguration> configs = (Map<String, CorsConfiguration>)
            ReflectionTestUtils.invokeMethod(registry, "getCorsConfigurations");

        assertNotNull(configs);
        CorsConfiguration config = configs.get("/api/**");
        assertNotNull("CORS must be registered for the API path", config);
        assertTrue(config.getAllowedOrigins().contains("http://localhost:3000"));
        assertTrue(config.getAllowedOrigins().contains("http://localhost:4200"));
        assertTrue(config.getAllowedOrigins().contains("https://kemper-insurance.internal"));
        assertTrue(config.getAllowedMethods().containsAll(
            Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")));
        assertEquals(Boolean.TRUE, config.getAllowCredentials());
        assertEquals(Long.valueOf(3600L), config.getMaxAge());
    }

    // --------------------------------------------------------
    // configureContentNegotiation
    // --------------------------------------------------------

    @Test
    public void configureContentNegotiation_DefaultsToJson() throws Exception {
        ContentNegotiationConfigurer configurer =
            new ContentNegotiationConfigurer(new MockServletContext());

        webMvcConfig.configureContentNegotiation(configurer);

        // buildContentNegotiationManager() is protected in Spring 5.x.
        ContentNegotiationManager manager = (ContentNegotiationManager)
            ReflectionTestUtils.invokeMethod(configurer, "buildContentNegotiationManager");
        HttpServletRequest request = new MockHttpServletRequest("GET", "/api/policies");
        List<MediaType> resolved = manager.resolveMediaTypes(new ServletWebRequest(request));

        assertEquals(MediaType.APPLICATION_JSON, resolved.get(0));
    }

    // --------------------------------------------------------
    // addResourceHandlers / addInterceptors
    // --------------------------------------------------------

    @Test
    public void addResourceHandlers_RegistersStaticLocation() {
        MockServletContext servletContext = new MockServletContext();
        StaticWebApplicationContext applicationContext = new StaticWebApplicationContext();
        applicationContext.setServletContext(servletContext);
        ResourceHandlerRegistry registry =
            new ResourceHandlerRegistry(applicationContext, servletContext);

        webMvcConfig.addResourceHandlers(registry);

        assertTrue(registry.hasMappingForPattern("/static/**"));
        assertFalse(registry.hasMappingForPattern("/assets/**"));
    }

    @Test
    public void addInterceptors_RegistersNoInterceptors() {
        InterceptorRegistry registry = new InterceptorRegistry();

        webMvcConfig.addInterceptors(registry);

        Collection<?> interceptors =
            (Collection<?>) ReflectionTestUtils.invokeMethod(registry, "getInterceptors");
        assertNotNull(interceptors);
        assertTrue("interceptor registration is currently a no-op", interceptors.isEmpty());
    }
}
