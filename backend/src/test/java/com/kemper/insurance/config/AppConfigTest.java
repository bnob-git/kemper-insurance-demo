package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Properties;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for the AppConfig bean definitions.
 *
 * The @Bean factory methods are invoked directly instead of bootstrapping the
 * annotation context, so no component scan, property source or database is required.
 *
 * LEGACY: manual @Bean definitions for things Spring Boot would auto-configure.
 */
public class AppConfigTest {

    private AppConfig appConfig;

    @Before
    public void setUp() {
        appConfig = new AppConfig();
    }

    // --------------------------------------------------------
    // objectMapper
    // --------------------------------------------------------

    @Test
    public void objectMapper_SerializesJavaTimeTypesAsIsoStrings() throws Exception {
        ObjectMapper mapper = appConfig.objectMapper();

        assertEquals("\"2024-03-09\"", mapper.writeValueAsString(LocalDate.of(2024, 3, 9)));
        assertEquals("\"2024-03-09T08:30:00\"",
            mapper.writeValueAsString(LocalDateTime.of(2024, 3, 9, 8, 30)));
    }

    @Test
    public void objectMapper_DisablesTimestampAndEmptyBeanFailures() {
        ObjectMapper mapper = appConfig.objectMapper();

        assertFalse(mapper.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS));
        assertFalse(mapper.isEnabled(SerializationFeature.FAIL_ON_EMPTY_BEANS));
    }

    @Test
    public void objectMapper_ReturnsIndependentInstancePerCall() {
        assertFalse(appConfig.objectMapper() == appConfig.objectMapper());
    }

    // --------------------------------------------------------
    // passwordEncoder
    // --------------------------------------------------------

    @Test
    public void passwordEncoder_IsBCryptAndVerifiesItsOwnHashes() {
        PasswordEncoder encoder = appConfig.passwordEncoder();

        assertTrue(encoder instanceof BCryptPasswordEncoder);

        String hash = encoder.encode("Password1");
        assertTrue(encoder.matches("Password1", hash));
        assertFalse(encoder.matches("Password2", hash));
    }

    @Test
    public void passwordEncoder_UsesStrength10() {
        String hash = appConfig.passwordEncoder().encode("Password1");

        assertTrue("BCrypt hash encodes the cost factor", hash.startsWith("$2a$10$"));
    }

    @Test
    public void passwordEncoder_ProducesDifferentHashesForSamePassword() {
        PasswordEncoder encoder = appConfig.passwordEncoder();

        assertFalse("BCrypt salts each hash",
            encoder.encode("Password1").equals(encoder.encode("Password1")));
    }

    // --------------------------------------------------------
    // mailSender
    // --------------------------------------------------------

    @Test
    public void mailSender_UsesConfiguredSmtpEndpointAndCredentials() {
        JavaMailSenderImpl mailSender = appConfig.mailSender();

        assertEquals("smtp.kemper-insurance.internal", mailSender.getHost());
        assertEquals(587, mailSender.getPort());
        assertEquals("noreply@kemper-insurance.com", mailSender.getUsername());
    }

    @Test
    public void mailSender_EnablesSmtpAuthAndStartTls() {
        Properties props = appConfig.mailSender().getJavaMailProperties();

        assertEquals("smtp", props.getProperty("mail.transport.protocol"));
        assertEquals("true", props.getProperty("mail.smtp.auth"));
        assertEquals("true", props.getProperty("mail.smtp.starttls.enable"));
        assertEquals("false", props.getProperty("mail.debug"));
    }

    // --------------------------------------------------------
    // propertySourcesPlaceholderConfigurer
    // --------------------------------------------------------

    @Test
    public void propertySourcesPlaceholderConfigurer_IsProvided() {
        assertNotNull(AppConfig.propertySourcesPlaceholderConfigurer());
    }
}
