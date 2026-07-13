package com.kemper.insurance.config;

import org.junit.Test;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.filter.DelegatingFilterProxy;

import javax.servlet.Filter;
import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletRegistration;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class WebAppInitializerTest {

    private final TestableWebAppInitializer initializer = new TestableWebAppInitializer();

    @Test
    public void configurationClassesAndMappings_AreRegistered() {
        assertArrayEquals(
            new Class<?>[] {AppConfig.class, SecurityConfig.class},
            initializer.rootConfigClasses());
        assertArrayEquals(
            new Class<?>[] {WebMvcConfig.class},
            initializer.servletConfigClasses());
        assertArrayEquals(new String[] {"/"}, initializer.servletMappings());
    }

    @Test
    public void servletFilters_IncludeEncodingAndSecurity() {
        Filter[] filters = initializer.servletFilters();

        assertEquals(2, filters.length);
        assertTrue(filters[0] instanceof CharacterEncodingFilter);
        assertTrue(filters[1] instanceof DelegatingFilterProxy);
        CharacterEncodingFilter encodingFilter = (CharacterEncodingFilter) filters[0];
        assertEquals("UTF-8", encodingFilter.getEncoding());
        assertTrue(encodingFilter.isForceRequestEncoding());
        assertTrue(encodingFilter.isForceResponseEncoding());
    }

    @Test
    public void customizeRegistration_ConfiguresMultipartAndStartup() {
        ServletRegistration.Dynamic registration = mock(ServletRegistration.Dynamic.class);

        initializer.customize(registration);

        verify(registration).setMultipartConfig(any(MultipartConfigElement.class));
        verify(registration).setAsyncSupported(true);
        verify(registration).setLoadOnStartup(1);
    }

    private static class TestableWebAppInitializer extends WebAppInitializer {
        private Class<?>[] rootConfigClasses() {
            return getRootConfigClasses();
        }

        private Class<?>[] servletConfigClasses() {
            return getServletConfigClasses();
        }

        private String[] servletMappings() {
            return getServletMappings();
        }

        private Filter[] servletFilters() {
            return getServletFilters();
        }

        private void customize(ServletRegistration.Dynamic registration) {
            customizeRegistration(registration);
        }
    }
}
