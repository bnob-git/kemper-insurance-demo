package com.kemper.insurance.service;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Unit tests for {@link EmailService}.
 *
 * The mail sender is mocked, so no real SMTP server is contacted.
 *
 * LEGACY: JUnit 4 + Mockito.
 */
@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    private SimpleMailMessage capture() {
        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender, times(1)).send(captor.capture());
        return captor.getValue();
    }

    @Test
    public void sendPolicyCreatedEmail_SendsWithExpectedFields() {
        emailService.sendPolicyCreatedEmail("sarah@email.com", "KP-000001", "Sarah Johnson");

        SimpleMailMessage msg = capture();
        assertEquals("noreply@kemper-insurance.com", msg.getFrom());
        assertNotNull(msg.getTo());
        assertEquals("sarah@email.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("Sarah Johnson"));
    }

    @Test
    public void sendClaimReceivedEmail_SendsWithClaimAndPolicy() {
        emailService.sendClaimReceivedEmail("sarah@email.com", "CL-000005", "KP-000001");

        SimpleMailMessage msg = capture();
        assertTrue(msg.getSubject().contains("CL-000005"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    @Test
    public void sendClaimStatusUpdateEmail_IncludesNewStatus() {
        emailService.sendClaimStatusUpdateEmail("sarah@email.com", "CL-000005", "APPROVED");

        SimpleMailMessage msg = capture();
        assertTrue(msg.getSubject().contains("CL-000005"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    @Test
    public void sendPolicyExpiryReminderEmail_IncludesExpiryDate() {
        emailService.sendPolicyExpiryReminderEmail("sarah@email.com", "KP-000001", "2024-12-31");

        SimpleMailMessage msg = capture();
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("2024-12-31"));
    }

    @Test
    public void sendEmail_WhenSenderThrows_ExceptionIsSwallowed() {
        doThrow(new org.springframework.mail.MailSendException("smtp down"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not propagate — the legacy service logs and swallows the failure.
        emailService.sendPolicyCreatedEmail("sarah@email.com", "KP-000001", "Sarah Johnson");

        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}
