package com.kemper.insurance.repository;

import com.kemper.insurance.config.DatabaseConfig;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Integration tests for PolicyRepository using an in-memory H2 database.
 *
 * LEGACY: JUnit 4 Spring integration test setup.
 *
 * Key LEGACY patterns:
 *   - @RunWith(SpringJUnit4ClassRunner.class) — the JUnit 4 Spring runner
 *   - @ContextConfiguration pointing to explicit @Configuration classes
 *   - @TestPropertySource to override application.properties for tests
 *   - Manual test data setup in @Before
 *
 * Migration to JUnit 5 / Spring Boot 3.x:
 *   - @RunWith(SpringJUnit4ClassRunner.class) → @ExtendWith(SpringExtension.class)
 *     OR simply use @SpringBootTest which automatically registers the extension
 *   - @ContextConfiguration({...}) → @SpringBootTest (loads full app context)
 *     OR @DataJpaTest (loads only JPA slice — faster, uses H2 by default)
 *   - @Before                        → @BeforeEach
 *   - org.junit.Assert.*             → org.junit.jupiter.api.Assertions.*
 *
 * Spring Boot 3.x @DataJpaTest example:
 * <pre>
 *   {@code @DataJpaTest}
 *   class PolicyRepositoryTest {
 *       {@code @Autowired}
 *       private PolicyRepository policyRepository;
 *       // Spring Boot auto-configures H2, EntityManagerFactory, etc.
 *   }
 * </pre>
 *
 * NOTE: This test requires the full Spring context including DatabaseConfig.
 * It will connect to H2 with the properties from test-application.properties.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {DatabaseConfig.class})
@TestPropertySource(properties = {
    // Override DB URL for tests — no INIT scripts (we set up data manually).
    // LEGACY NOTE: H2 2.x changed AUTO_INCREMENT behavior; adding NON_KEYWORDS=VALUE
    // and using MODE=LEGACY restores Hibernate 5.x-compatible identity column behavior
    // so that Hibernate's generated-key retrieval ("select id from final table (insert...)")
    // works without errors. Migration: Hibernate 6.x (Spring Boot 3.x) is H2 2.x-compatible.
    "db.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "db.driver=org.h2.Driver",
    "db.username=sa",
    "db.password=",
    "hibernate.hbm2ddl.auto=create-drop",
    "hibernate.show_sql=false",
    "hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@Transactional
public class PolicyRepositoryTest {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private UserRepository userRepository;

    private User savedUser;

    // LEGACY: @Before (JUnit 4) → @BeforeEach (JUnit 5)
    @Before
    public void setUp() {
        // Create a user to use as policy holder
        User user = new User();
        user.setEmail("test.holder@test.com");
        user.setPasswordHash("$2a$10$hashedpassword");
        user.setFirstName("Test");
        user.setLastName("Holder");
        user.setRole(User.Role.CUSTOMER);
        user.setActive(true);
        savedUser = userRepository.save(user);
    }

    // --------------------------------------------------------
    // Save and findById
    // --------------------------------------------------------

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

    // --------------------------------------------------------
    // findByPolicyHolder
    // --------------------------------------------------------

    @Test
    public void findByPolicyHolderId_ReturnsOnlyHolderPolicies() {
        policyRepository.save(buildTestPolicy("KP-TEST03", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST04", Policy.PolicyStatus.PENDING));

        // Create a second user who should not appear in results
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
    public void findByPolicyHolder_ReturnsOnlyHolderPolicies() {
        policyRepository.save(buildTestPolicy("KP-HOLDER1", Policy.PolicyStatus.ACTIVE));

        List<Policy> result = policyRepository.findByPolicyHolder(savedUser);

        assertEquals(1, result.size());
        assertEquals("KP-HOLDER1", result.get(0).getPolicyNumber());
    }

    // --------------------------------------------------------
    // findByStatus
    // --------------------------------------------------------

    @Test
    public void findByStatus_ReturnsOnlyMatchingPolicies() {
        policyRepository.save(buildTestPolicy("KP-TEST06", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST07", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-TEST08", Policy.PolicyStatus.PENDING));

        List<Policy> active = policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE);
        List<Policy> pending = policyRepository.findByStatus(Policy.PolicyStatus.PENDING);

        // LEGACY: No AssertJ — using JUnit 4 assertTrue/assertEquals
        assertTrue(active.size() >= 2);
        assertTrue(pending.size() >= 1);
        active.forEach(p -> assertEquals(Policy.PolicyStatus.ACTIVE, p.getStatus()));
    }

    @Test
    public void findByCoverageType_ReturnsMatchingPolicies() {
        policyRepository.save(buildTestPolicy("KP-AUTO1", Policy.PolicyStatus.ACTIVE));
        Policy home = buildTestPolicy("KP-HOME1", Policy.PolicyStatus.ACTIVE);
        home.setCoverageType(Policy.CoverageType.HOME);
        policyRepository.save(home);

        List<Policy> result = policyRepository.findByCoverageType(Policy.CoverageType.HOME);

        assertEquals(1, result.size());
        assertEquals("KP-HOME1", result.get(0).getPolicyNumber());
    }

    @Test
    public void findByStatus_WithPageable_ReturnsRequestedPage() {
        policyRepository.save(buildTestPolicy("KP-PAGE1", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-PAGE2", Policy.PolicyStatus.ACTIVE));

        Page<Policy> result =
            policyRepository.findByStatus(Policy.PolicyStatus.ACTIVE, PageRequest.of(0, 1));

        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void aggregateQueries_CountByStatusAndCoverageType() {
        policyRepository.save(buildTestPolicy("KP-AGG1", Policy.PolicyStatus.ACTIVE));
        Policy home = buildTestPolicy("KP-AGG2", Policy.PolicyStatus.PENDING);
        home.setCoverageType(Policy.CoverageType.HOME);
        policyRepository.save(home);

        List<Object[]> statusCounts = policyRepository.countByStatus();
        List<Object[]> coverageCounts = policyRepository.countByCoverageType();

        assertTrue(statusCounts.stream().anyMatch(row ->
            row[0] == Policy.PolicyStatus.ACTIVE && ((Long) row[1]) == 1L));
        assertTrue(coverageCounts.stream().anyMatch(row ->
            row[0] == Policy.CoverageType.HOME && ((Long) row[1]) == 1L));
    }

    @Test
    public void findMaxPolicySequence_ReturnsHighestNumericSuffix() {
        policyRepository.save(buildTestPolicy("KP-000123", Policy.PolicyStatus.ACTIVE));
        policyRepository.save(buildTestPolicy("KP-000450", Policy.PolicyStatus.ACTIVE));

        assertEquals(Integer.valueOf(450), policyRepository.findMaxPolicySequence());
    }

    // --------------------------------------------------------
    // existsByPolicyNumber
    // --------------------------------------------------------

    @Test
    public void existsByPolicyNumber_WhenExists_ReturnsTrue() {
        policyRepository.save(buildTestPolicy("KP-UNIQUE01", Policy.PolicyStatus.ACTIVE));
        assertTrue(policyRepository.existsByPolicyNumber("KP-UNIQUE01"));
    }

    @Test
    public void existsByPolicyNumber_WhenNotExists_ReturnsFalse() {
        assertFalse(policyRepository.existsByPolicyNumber("KP-DOESNOTEXIST"));
    }

    // --------------------------------------------------------
    // findExpiringBetween
    // --------------------------------------------------------

    @Test
    public void findExpiringBetween_ReturnsExpiringActivePolicies() {
        // Policy expiring in 10 days
        Policy expiringPolicy = buildTestPolicy("KP-EXPIRING", Policy.PolicyStatus.ACTIVE);
        expiringPolicy.setExpirationDate(LocalDate.now().plusDays(10));
        policyRepository.save(expiringPolicy);

        // Policy expiring in 60 days (outside the 30-day window)
        Policy farPolicy = buildTestPolicy("KP-FAR", Policy.PolicyStatus.ACTIVE);
        farPolicy.setExpirationDate(LocalDate.now().plusDays(60));
        policyRepository.save(farPolicy);

        List<Policy> expiring = policyRepository.findExpiringBetween(
            LocalDate.now(), LocalDate.now().plusDays(30));

        assertTrue(expiring.stream().anyMatch(p -> "KP-EXPIRING".equals(p.getPolicyNumber())));
        assertFalse(expiring.stream().anyMatch(p -> "KP-FAR".equals(p.getPolicyNumber())));
    }

    // --------------------------------------------------------
    // Helper
    // --------------------------------------------------------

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
