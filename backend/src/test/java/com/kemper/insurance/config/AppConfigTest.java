package com.kemper.insurance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.Assert.*;

public class AppConfigTest {

    private final AppConfig config = new AppConfig();

    @Test
    public void objectMapper_bean() {
        ObjectMapper mapper = config.objectMapper();
        assertNotNull(mapper);
    }

    @Test
    public void passwordEncoder_bean() {
        PasswordEncoder encoder = config.passwordEncoder();
        assertNotNull(encoder);
        String hash = encoder.encode("Test123");
        assertTrue(encoder.matches("Test123", hash));
    }

    @Test
    public void mailSender_bean() {
        JavaMailSenderImpl sender = config.mailSender();
        assertNotNull(sender);
        assertEquals("smtp.kemper-insurance.internal", sender.getHost());
        assertEquals(587, sender.getPort());
    }

    @Test
    public void propertySourcesPlaceholderConfigurer_bean() {
        PropertySourcesPlaceholderConfigurer configurer =
                AppConfig.propertySourcesPlaceholderConfigurer();
        assertNotNull(configurer);
    }
}
