package com.kemper.insurance.model.entity;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class EntityTest {

    @Test
    public void user_defaultConstructor() {
        User user = new User();
        assertNull(user.getId());
        assertTrue(user.isActive());
    }

    @Test
    public void user_parameterizedConstructor() {
        User user = new User("test@example.com", "hash", "John", "Doe", User.Role.AGENT);
        assertEquals("test@example.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals(User.Role.AGENT, user.getRole());
    }

    @Test
    public void user_getFullName() {
        User user = new User();
        user.setFirstName("John");
        user.setLastName("Doe");
        assertEquals("John Doe", user.getFullName());
    }

    @Test
    public void user_gettersSetters() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPasswordHash("hash");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setAgentCode("AG-1042");
        user.setRole(User.Role.ADMIN);
        user.setActive(false);
        user.setLastLogin(LocalDateTime.now());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setPolicies(new ArrayList<>());

        assertEquals(Long.valueOf(1L), user.getId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("hash", user.getPasswordHash());
        assertEquals("John", user.getFirstName());
        assertEquals("Doe", user.getLastName());
        assertEquals("AG-1042", user.getAgentCode());
        assertEquals(User.Role.ADMIN, user.getRole());
        assertFalse(user.isActive());
        assertNotNull(user.getLastLogin());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertNotNull(user.getPolicies());
    }

    @Test
    public void user_toString() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setRole(User.Role.AGENT);
        String str = user.toString();
        assertTrue(str.contains("1"));
        assertTrue(str.contains("test@example.com"));
        assertTrue(str.contains("AGENT"));
    }

    @Test
    public void user_roleEnum() {
        assertEquals(3, User.Role.values().length);
        assertEquals(User.Role.AGENT, User.Role.valueOf("AGENT"));
        assertEquals(User.Role.CUSTOMER, User.Role.valueOf("CUSTOMER"));
        assertEquals(User.Role.ADMIN, User.Role.valueOf("ADMIN"));
    }

    @Test
    public void user_lifecycle_onCreate() {
        User user = new User();
        user.onCreate();
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void user_lifecycle_onUpdate() {
        User user = new User();
        user.onUpdate();
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    public void auditLog_defaultConstructor() {
        AuditLog log = new AuditLog();
        assertNull(log.getId());
    }

    @Test
    public void auditLog_parameterizedConstructor() {
        AuditLog log = new AuditLog("User", 1L, "CREATE", "admin@example.com", "User created");
        assertEquals("User", log.getEntityType());
        assertEquals(Long.valueOf(1L), log.getEntityId());
        assertEquals("CREATE", log.getAction());
        assertEquals("admin@example.com", log.getPerformedBy());
        assertEquals("User created", log.getDetails());
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void auditLog_gettersSetters() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setEntityType("Policy");
        log.setEntityId(2L);
        log.setAction("UPDATE");
        log.setPerformedBy("agent@kemper.com");
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("Details");
        log.setIpAddress("192.168.1.1");

        assertEquals(Long.valueOf(1L), log.getId());
        assertEquals("Policy", log.getEntityType());
        assertEquals(Long.valueOf(2L), log.getEntityId());
        assertEquals("UPDATE", log.getAction());
        assertEquals("agent@kemper.com", log.getPerformedBy());
        assertNotNull(log.getTimestamp());
        assertEquals("Details", log.getDetails());
        assertEquals("192.168.1.1", log.getIpAddress());
    }

    @Test
    public void auditLog_toString() {
        AuditLog log = new AuditLog("Policy", 1L, "CREATE", "admin", "details");
        String str = log.toString();
        assertTrue(str.contains("Policy"));
        assertTrue(str.contains("CREATE"));
        assertTrue(str.contains("admin"));
    }

    @Test
    public void auditLog_onCreate_setsTimestamp() {
        AuditLog log = new AuditLog();
        log.onCreate();
        assertNotNull(log.getTimestamp());
    }

    @Test
    public void auditLog_onCreate_doesNotOverwrite() {
        AuditLog log = new AuditLog();
        LocalDateTime fixed = LocalDateTime.of(2024, 1, 1, 0, 0);
        log.setTimestamp(fixed);
        log.onCreate();
        assertEquals(fixed, log.getTimestamp());
    }

    @Test
    public void policy_gettersSetters() {
        Policy policy = new Policy();
        policy.setId(1L);
        policy.setPolicyNumber("KP-000001");
        User holder = new User();
        holder.setId(1L);
        policy.setPolicyHolder(holder);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2024, 1, 1));
        policy.setExpirationDate(LocalDate.of(2025, 1, 1));
        policy.setPremium(new BigDecimal("142.50"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(Policy.PolicyStatus.ACTIVE);
        policy.setNotes("Test policy notes");
        policy.setCoverageAmount(new BigDecimal("100000.00"));
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());
        policy.setClaims(new ArrayList<>());

        assertEquals(Long.valueOf(1L), policy.getId());
        assertEquals("KP-000001", policy.getPolicyNumber());
        assertNotNull(policy.getPolicyHolder());
        assertEquals(Policy.CoverageType.AUTO, policy.getCoverageType());
        assertEquals(LocalDate.of(2024, 1, 1), policy.getEffectiveDate());
        assertEquals(LocalDate.of(2025, 1, 1), policy.getExpirationDate());
        assertEquals(new BigDecimal("142.50"), policy.getPremium());
        assertEquals(new BigDecimal("500.00"), policy.getDeductible());
        assertEquals(Policy.PolicyStatus.ACTIVE, policy.getStatus());
        assertEquals("Test policy notes", policy.getNotes());
        assertEquals(new BigDecimal("100000.00"), policy.getCoverageAmount());
        assertNotNull(policy.getClaims());
    }

    @Test
    public void policy_coverageTypeEnum() {
        assertNotNull(Policy.CoverageType.AUTO);
        assertNotNull(Policy.CoverageType.valueOf("AUTO"));
    }

    @Test
    public void policy_statusEnum() {
        assertNotNull(Policy.PolicyStatus.ACTIVE);
        assertNotNull(Policy.PolicyStatus.valueOf("ACTIVE"));
    }

    @Test
    public void claim_gettersSetters() {
        Claim claim = new Claim();
        claim.setId(1L);
        claim.setClaimNumber("CL-000001");
        Policy policy = new Policy();
        claim.setPolicy(policy);
        claim.setClaimantName("Sarah Johnson");
        claim.setDateOfLoss(LocalDate.of(2024, 1, 1));
        claim.setReportedDate(LocalDate.of(2024, 1, 2));
        claim.setDescription("Test claim");
        claim.setIncidentType("Collision");
        claim.setEstimatedAmount(new BigDecimal("5000.00"));
        claim.setStatus(Claim.ClaimStatus.OPEN);
        claim.setAssignedAdjuster("Mike Chen");
        claim.setSettledAmount(new BigDecimal("4500.00"));
        claim.setDenialReason("None");
        claim.setCreatedAt(LocalDateTime.now());
        claim.setUpdatedAt(LocalDateTime.now());

        assertEquals(Long.valueOf(1L), claim.getId());
        assertEquals("CL-000001", claim.getClaimNumber());
        assertNotNull(claim.getPolicy());
        assertEquals("Sarah Johnson", claim.getClaimantName());
        assertEquals(LocalDate.of(2024, 1, 1), claim.getDateOfLoss());
        assertEquals(LocalDate.of(2024, 1, 2), claim.getReportedDate());
        assertEquals("Test claim", claim.getDescription());
        assertEquals("Collision", claim.getIncidentType());
        assertEquals(new BigDecimal("5000.00"), claim.getEstimatedAmount());
        assertEquals(new BigDecimal("4500.00"), claim.getSettledAmount());
        assertEquals(Claim.ClaimStatus.OPEN, claim.getStatus());
        assertEquals("Mike Chen", claim.getAssignedAdjuster());
        assertEquals("None", claim.getDenialReason());
    }

    @Test
    public void claim_claimStatusEnum() {
        assertNotNull(Claim.ClaimStatus.OPEN);
        assertNotNull(Claim.ClaimStatus.IN_REVIEW);
        assertNotNull(Claim.ClaimStatus.SETTLED);
        assertNotNull(Claim.ClaimStatus.DENIED);
    }

    @Test
    public void resourceNotFoundException_threeArgConstructor() {
        com.kemper.insurance.exception.ResourceNotFoundException ex =
                new com.kemper.insurance.exception.ResourceNotFoundException("User", "id", 1L);
        assertEquals("User", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
        assertEquals(1L, ex.getFieldValue());
        assertTrue(ex.getMessage().contains("User"));
    }

    @Test
    public void resourceNotFoundException_singleArgConstructor() {
        com.kemper.insurance.exception.ResourceNotFoundException ex =
                new com.kemper.insurance.exception.ResourceNotFoundException("Not found");
        assertEquals("Resource", ex.getResourceName());
        assertEquals("id", ex.getFieldName());
    }
}
