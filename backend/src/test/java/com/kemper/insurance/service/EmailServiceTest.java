package com.kemper.insurance.service;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSenderImpl mailSender;

    @InjectMocks
    private EmailService emailService;

    private ArgumentCaptor<SimpleMailMessage> messageCaptor;

    @Before
    public void setUp() {
        messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
    }

    // --------------------------------------------------------
    // sendPolicyCreatedEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyCreatedEmail_SendsCorrectEmailContent() {
        emailService.sendPolicyCreatedEmail("customer@email.com", "KP-000001", "John Doe");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage sent = messageCaptor.getValue();

        assertEquals("noreply@kemper-insurance.com", sent.getFrom());
        assertEquals("customer@email.com", sent.getTo()[0]);
        assertTrue(sent.getSubject().contains("KP-000001"));
        assertTrue(sent.getText().contains("John Doe"));
        assertTrue(sent.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsCorrectEmailContent() {
        emailService.sendClaimReceivedEmail("customer@email.com", "CL-000001", "KP-000001");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage sent = messageCaptor.getValue();

        assertEquals("customer@email.com", sent.getTo()[0]);
        assertTrue(sent.getSubject().contains("CL-000001"));
        assertTrue(sent.getText().contains("CL-000001"));
        assertTrue(sent.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsCorrectEmailContent() {
        emailService.sendClaimStatusUpdateEmail("customer@email.com", "CL-000001", "APPROVED");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage sent = messageCaptor.getValue();

        assertTrue(sent.getSubject().contains("CL-000001"));
        assertTrue(sent.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsCorrectEmailContent() {
        emailService.sendPolicyExpiryReminderEmail("customer@email.com", "KP-000001", "2024-12-31");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage sent = messageCaptor.getValue();

        assertTrue(sent.getSubject().contains("KP-000001"));
        assertTrue(sent.getText().contains("2024-12-31"));
    }

    // --------------------------------------------------------
    // Error handling
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenMailSenderThrows_DoesNotPropagateException() {
        doThrow(new RuntimeException("SMTP connection failed"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw — exception is caught and logged
        emailService.sendPolicyCreatedEmail("customer@email.com", "KP-000001", "John Doe");
    }
}
