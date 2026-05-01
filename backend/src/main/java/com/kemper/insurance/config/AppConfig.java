package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RestController;

import java.util.Properties;

/**
 * Root application context configuration.
 *
 * LEGACY: In Spring MVC the application context is split into two:
 *   - Root context (this class):  services, repositories, security, data
 *   - Servlet context (WebMvcConfig): controllers, view resolvers, MVC config
 *
 * Migration: Spring Boot has a single unified ApplicationContext — no split needed.
 * The @SpringBootApplication annotation replaces all of this.
 *
 * LEGACY NOTE: Manual @Bean definitions for things Spring Boot would auto-configure.
 * LEGACY NOTE: @Import to wire together multiple @Configuration classes explicitly.
 */
@Configuration
@ComponentScan(
    basePackages = "com.kemper.insurance",
    excludeFilters = {
        // LEGACY: Exclude web-tier components from root context to avoid double registration.
        // Spring Boot's unified context makes this unnecessary.
        @ComponentScan.Filter(type = FilterType.ANNOTATION, value = Controller.class),
        @ComponentScan.Filter(type = FilterType.ANNOTATION, value = RestController.class),
        @ComponentScan.Filter(type = FilterType.ANNOTATION, value = ControllerAdvice.class)
    }
)
@PropertySource("classpath:application.properties")
@Import({DatabaseConfig.class})
public class AppConfig {

    /**
     * LEGACY: PropertySourcesPlaceholderConfigurer must be declared as a static bean
     * to ensure @Value annotations are resolved before other beans are created.
     *
     * Migration: Spring Boot auto-registers this — no explicit bean required.
     */
    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    /**
     * LEGACY: ObjectMapper configured manually.
     * Migration: Spring Boot's JacksonAutoConfiguration configures this automatically
     * from spring.jackson.* properties. Jackson2ObjectMapperBuilderCustomizer is the
     * recommended Boot 3.x extension point.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        // Register Java 8+ date/time module — required for LocalDate/LocalDateTime serialization
        mapper.registerModule(new JavaTimeModule());
        // LEGACY: Disabling feature explicitly — Boot sets this via spring.jackson.serialization.*
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        return mapper;
    }

    /**
     * LEGACY: BCryptPasswordEncoder bean declared manually.
     * Migration: Still needed in Spring Boot 3.x, but SecurityAutoConfiguration
     * can provide one when using the default UserDetailsService.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // LEGACY: Strength 10 hardcoded. Migration: Externalise to @ConfigurationProperties.
        return new BCryptPasswordEncoder(10);
    }

    /**
     * LEGACY: JavaMailSender configured manually with hardcoded/property values.
     * Migration: Spring Boot's MailSenderAutoConfiguration handles this via
     * spring.mail.* properties.
     *
     * NOTE: This is a stub/placeholder — actual SMTP not used in demo.
     */
    @Bean
    public JavaMailSenderImpl mailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        // LEGACY: Hardcoded defaults — should use @Value
        mailSender.setHost("smtp.kemper-insurance.internal");
        mailSender.setPort(587);
        mailSender.setUsername("noreply@kemper-insurance.com");
        mailSender.setPassword("placeholder-password");

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "false");

        return mailSender;
    }
}
