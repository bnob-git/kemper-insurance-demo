package com.kemper.insurance.config;

import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import javax.servlet.Filter;
import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletRegistration;

/**
 * Programmatic replacement for web.xml — registers the Spring DispatcherServlet
 * and the Spring Security DelegatingFilterProxy without requiring a web.xml file.
 *
 * LEGACY: This class (along with web.xml) is the entry point for WAR deployment.
 * Servlet containers (Tomcat, JBoss, WildFly) detect AbstractAnnotationConfigDispatcherServletInitializer
 * via the Servlet 3.0 ServletContainerInitializer SPI.
 *
 * Migration: Remove this class entirely when migrating to Spring Boot.
 * Spring Boot's SpringApplication.run() bootstraps an embedded Tomcat container —
 * no DispatcherServlet registration, no web.xml, no WebAppInitializer needed.
 *
 * LEGACY NOTE: web.xml is ALSO present in this project (in WEB-INF/) as a demonstration
 * of the common legacy pattern where teams started with web.xml and later added
 * WebAppInitializer without removing web.xml.
 */
public class WebAppInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {

    /**
     * LEGACY: Root application context classes — services, repositories, security.
     * Migration: Spring Boot's @SpringBootApplication replaces this split.
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] {
            AppConfig.class,
            SecurityConfig.class
        };
    }

    /**
     * LEGACY: Servlet (MVC) context classes — controllers, view resolvers.
     * Migration: Eliminated by Spring Boot unified context.
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] {
            WebMvcConfig.class
        };
    }

    /**
     * LEGACY: DispatcherServlet URL mapping.
     * Migration: Spring Boot maps DispatcherServlet to "/" by default
     * (server.servlet.context-path in application.properties).
     */
    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }

    /**
     * LEGACY: Filters registered programmatically.
     * Migration: Spring Boot auto-configures CharacterEncodingFilter and
     * DelegatingFilterProxy for Spring Security. Custom filters use
     * FilterRegistrationBean.
     */
    @Override
    protected Filter[] getServletFilters() {
        // Character encoding filter — must be first
        CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);

        // Spring Security filter chain — delegates to the "springSecurityFilterChain" bean
        DelegatingFilterProxy securityFilter = new DelegatingFilterProxy("springSecurityFilterChain");

        return new Filter[] { encodingFilter, securityFilter };
    }

    /**
     * LEGACY: Multipart configuration set programmatically.
     * Migration: Spring Boot configures multipart via spring.servlet.multipart.* properties.
     */
    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        // Max file size: 10MB, max request size: 20MB
        registration.setMultipartConfig(
            new MultipartConfigElement(
                System.getProperty("java.io.tmpdir"),
                10 * 1024 * 1024,   // 10 MB max file size
                20 * 1024 * 1024,   // 20 MB max request size
                5 * 1024 * 1024     // 5 MB file size threshold before disk write
            )
        );
        registration.setAsyncSupported(true);
        registration.setLoadOnStartup(1);
    }
}
