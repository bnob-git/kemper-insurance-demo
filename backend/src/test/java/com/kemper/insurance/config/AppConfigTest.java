package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.Test;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class AppConfigTest {

    private final AppConfig config = new AppConfig();

    @Test
    public void propertySourcesPlaceholderConfigurer_ReturnsConfigurer() {
        PropertySourcesPlaceholderConfigurer result =
            AppConfig.propertySourcesPlaceholderConfigurer();

        assertNotNull(result);
    }

    @Test
    public void objectMapper_SerializesJavaTimeAsText() throws Exception {
        ObjectMapper mapper = config.objectMapper();

        assertFalse(mapper.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS));
        assertFalse(mapper.isEnabled(SerializationFeature.FAIL_ON_EMPTY_BEANS));
        assertEquals("\"2026-07-13\"", mapper.writeValueAsString(LocalDate.of(2026, 7, 13)));
    }

    @Test
    public void passwordEncoder_UsesBcrypt() {
        PasswordEncoder encoder = config.passwordEncoder();
        String encoded = encoder.encode("Password1");

        assertTrue(encoder.matches("Password1", encoded));
        assertFalse(encoder.matches("different", encoded));
    }

    @Test
    public void mailSender_HasExpectedSmtpConfiguration() {
        JavaMailSenderImpl sender = config.mailSender();

        assertEquals("smtp.kemper-insurance.internal", sender.getHost());
        assertEquals(587, sender.getPort());
        assertEquals("noreply@kemper-insurance.com", sender.getUsername());
        assertEquals("smtp", sender.getJavaMailProperties().getProperty("mail.transport.protocol"));
        assertEquals("true", sender.getJavaMailProperties().getProperty("mail.smtp.auth"));
        assertEquals("true", sender.getJavaMailProperties().getProperty("mail.smtp.starttls.enable"));
        assertEquals("false", sender.getJavaMailProperties().getProperty("mail.debug"));
    }
}
