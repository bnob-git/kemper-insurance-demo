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
import static org.mockito.Mockito.times;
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
    public void sendPolicyCreatedEmail_SendsCorrectMessage() {
        emailService.sendPolicyCreatedEmail("cust@email.com", "KP-000001", "John Doe");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage msg = messageCaptor.getValue();
        assertEquals("noreply@kemper-insurance.com", msg.getFrom());
        assertEquals("cust@email.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("KP-000001"));
        assertTrue(msg.getText().contains("John Doe"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimReceivedEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimReceivedEmail_SendsCorrectMessage() {
        emailService.sendClaimReceivedEmail("cust@email.com", "CL-000001", "KP-000001");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage msg = messageCaptor.getValue();
        assertTrue(msg.getSubject().contains("CL-000001"));
        assertTrue(msg.getText().contains("CL-000001"));
        assertTrue(msg.getText().contains("KP-000001"));
    }

    // --------------------------------------------------------
    // sendClaimStatusUpdateEmail
    // --------------------------------------------------------

    @Test
    public void sendClaimStatusUpdateEmail_SendsCorrectMessage() {
        emailService.sendClaimStatusUpdateEmail("cust@email.com", "CL-000002", "APPROVED");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage msg = messageCaptor.getValue();
        assertTrue(msg.getSubject().contains("CL-000002"));
        assertTrue(msg.getText().contains("APPROVED"));
    }

    // --------------------------------------------------------
    // sendPolicyExpiryReminderEmail
    // --------------------------------------------------------

    @Test
    public void sendPolicyExpiryReminderEmail_SendsCorrectMessage() {
        emailService.sendPolicyExpiryReminderEmail("cust@email.com", "KP-000010", "2024-12-31");

        verify(mailSender).send(messageCaptor.capture());
        SimpleMailMessage msg = messageCaptor.getValue();
        assertTrue(msg.getSubject().contains("KP-000010"));
        assertTrue(msg.getText().contains("2024-12-31"));
    }

    // --------------------------------------------------------
    // Error handling
    // --------------------------------------------------------

    @Test
    public void sendEmail_WhenMailSenderThrows_DoesNotPropagate() {
        doThrow(new RuntimeException("SMTP unavailable"))
            .when(mailSender).send(any(SimpleMailMessage.class));

        // Should not throw — exception is caught and logged
        emailService.sendPolicyCreatedEmail("cust@email.com", "KP-000001", "John Doe");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
