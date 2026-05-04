package com.kemper.insurance.repository;

import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for PolicyRepository using Spring Boot's @DataJpaTest slice
 * with the auto-configured embedded H2 database.
 */
@DataJpaTest
@AutoConfigureTestDatabase
public class PolicyRepositoryTest {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private UserRepository userRepository;

    private User savedUser;

    @BeforeEach
    public void setUp() {
        User user = new User();
        user.setEmail("test.holder@test.com");
        user.setPasswordHash("$2a$10$hashedpassword");
        user.setFirstName("Test");
        user.setLastName("Holder");
        user.setRole(User.Role.CUSTOMER);
        user.setActive(true);
        savedUser = userRepository.save(user);
    }

    @Test
    public void save_NewPolicy_AssignsIdAndCanBeFound() {
        Policy policy = buildTestPolicy("KP-TEST01", Policy.PolicyStatus.ACTIVE);

        Policy saved = policyRepository.save(policy);

        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);

        Optional<Policy> found = policyRepository.findById(saved.getId());
        assertTrue(found.isPresent());
        assertEquals("KP-TEST01", found.get().getPolicyNumber());
    }

    @Test
    public void findByPolicyNumber_WhenExists_ReturnsPolicy() {
        policyRepository.save(buildTestPolicy("KP-TEST02", Policy.PolicyStatus.ACTIVE));

        Optional<Policy> result = policyRepository.findByPolicyNumber("KP-TEST02");

        assertTrue(result.isPresent());
        assertEquals("KP-TEST02", result.get().getPolicyNumber());
    }

    @Test
    public void findByPolicyNumber_WhenNotExists_ReturnsEmpty() {
        Optional<Policy> result = policyRepository.findByPolicyNumber("KP-NONEXISTENT");
        assertFalse(result.isPresent());
    }

    @Test
    public void findByPolicyHolderId_ReturnsOnlyHolderPolicies() {
        policyRepository.save(buildTestPolicy("KP-TEST03", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST04", Policy.PolicyStatus.PENDING));

        User otherUser = new User();
        otherUser.setEmail("other@test.com");
        otherUser.setPasswordHash("$2a$10$hashedpassword");
        otherUser.setFirstName("Other");
        otherUser.setLastName("User");
        otherUser.setRole(User.Role.CUSTOMER);
        otherUser.setActive(true);
        User savedOther = userRepository.save(otherUser);

        Policy otherPolicy = buildTestPolicy("KP-TEST05", Policy.PolicyStatus.ACTIVE);
        otherPolicy.setPolicyHolder(savedOther);
        policyRepository.save(otherPolicy);

        List<Policy> result = policyRepository.findByPolicyHolderId(savedUser.getId());

        assertEquals(2, result.size());
        result.forEach(p -> assertEquals(savedUser.getId(), p.getPolicyHolder().getId()));
    }

    @Test
    public void findByStatus_ReturnsOnlyMatchingPolicies() {
        policyRepository.save(buildTestPolicy("KP-TEST06", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST07", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST08", Policy.PolicyStatus.PENDING));

        List<Policy> active = policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE);
        List<Policy> pending = policyRepository.findByStatus(Policy.PolicyStatus.PENDING);

        assertTrue(active.size() >= 2);
        assertTrue(pending.size() >= 1);
        active.forEach(p -> assertEquals(Policy.PolicyStatus.ACTIVE, p.getStatus()));
    }

    @Test
    public void existsByPolicyNumber_WhenExists_ReturnsTrue() {
        policyRepository.save(buildTestPolicy("KP-UNIQUE01", Policy.PolicyStatus.ACTIVE));
        assertTrue(policyRepository.existsByPolicyNumber("KP-UNIQUE01"));
    }

    @Test
    public void existsByPolicyNumber_WhenNotExists_ReturnsFalse() {
        assertFalse(policyRepository.existsByPolicyNumber("KP-DOESNOTEXIST"));
    }

    @Test
    public void findExpiringBetween_ReturnsExpiringActivePolicies() {
        Policy expiringPolicy = buildTestPolicy("KP-EXPIRING", Policy.PolicyStatus.ACTIVE);
        expiringPolicy.setExpirationDate(LocalDate.now().plusDays(10));
        policyRepository.save(expiringPolicy);

        Policy farPolicy = buildTestPolicy("KP-FAR", Policy.PolicyStatus.ACTIVE);
        farPolicy.setExpirationDate(LocalDate.now().plusDays(60));
        policyRepository.save(farPolicy);

        List<Policy> expiring = policyRepository.findExpiringBetween(
            LocalDate.now(), LocalDate.now().plusDays(30));

        assertTrue(expiring.stream().anyMatch(p -> "KP-EXPIRING".equals(p.getPolicyNumber())));
        assertFalse(expiring.stream().anyMatch(p -> "KP-FAR".equals(p.getPolicyNumber())));
    }

    private Policy buildTestPolicy(String policyNumber, Policy.PolicyStatus status) {
        Policy policy = new Policy();
        policy.setPolicyNumber(policyNumber);
        policy.setPolicyHolder(savedUser);
        policy.setCoverageType(Policy.CoverageType.AUTO);
        policy.setEffectiveDate(LocalDate.of(2023, 1, 1));
        policy.setExpirationDate(LocalDate.of(2024, 12, 31));
        policy.setPremium(new BigDecimal("100.00"));
        policy.setDeductible(new BigDecimal("500.00"));
        policy.setStatus(status);
        return policy;
    }
}
