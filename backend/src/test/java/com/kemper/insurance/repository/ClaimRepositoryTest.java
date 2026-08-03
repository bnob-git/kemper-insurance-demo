package com.kemper.insurance.repository;

import com.kemper.insurance.config.DatabaseConfig;
import com.kemper.insurance.model.entity.Claim;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Integration tests for ClaimRepository using an in-memory H2 database.
 *
 * LEGACY: JUnit 4 Spring runner + explicit @ContextConfiguration, mirroring
 * PolicyRepositoryTest. Migration: @DataJpaTest on JUnit 5.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = {DatabaseConfig.class})
@TestPropertySource(properties = {
    "db.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
    "db.driver=org.h2.Driver",
    "db.username=sa",
    "db.password=",
    "hibernate.hbm2ddl.auto=create-drop",
    "hibernate.show_sql=false",
    "hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@Transactional
public class ClaimRepositoryTest {

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private UserRepository userRepository;

    private Policy policy;
    private Policy otherPolicy;

    @Before
    public void setUp() {
        User holder = new User();
        holder.setEmail("claim.holder@test.com");
        holder.setPasswordHash("$2a$10$hashedpassword");
        holder.setFirstName("Claim");
        holder.setLastName("Holder");
        holder.setRole(User.Role.CUSTOMER);
        holder.setActive(true);
        User savedHolder = userRepository.save(holder);

        policy = policyRepository.save(buildPolicy("KP-CLM001", savedHolder));
        otherPolicy = policyRepository.save(buildPolicy("KP-CLM002", savedHolder));
    }

    // --------------------------------------------------------
    // Save / lookup by claim number
    // --------------------------------------------------------

    @Test
    public void save_NewClaim_AssignsIdAndIsRetrievable() {
        Claim saved = claimRepository.save(buildClaim("CL-900001", policy, Claim.ClaimStatus.OPEN));

        assertNotNull(saved.getId());
        assertTrue(claimRepository.findById(saved.getId()).isPresent());
    }

    @Test
    public void findByClaimNumber_WhenExists_ReturnsClaim() {
        claimRepository.save(buildClaim("CL-900002", policy, Claim.ClaimStatus.OPEN));

        Optional<Claim> result = claimRepository.findByClaimNumber("CL-900002");

        assertTrue(result.isPresent());
        assertEquals("CL-900002", result.get().getClaimNumber());
    }

    @Test
    public void findByClaimNumber_WhenMissing_ReturnsEmpty() {
        assertFalse(claimRepository.findByClaimNumber("CL-000000").isPresent());
    }

    @Test
    public void existsByClaimNumber_ReflectsStoredClaims() {
        claimRepository.save(buildClaim("CL-900003", policy, Claim.ClaimStatus.OPEN));

        assertTrue(claimRepository.existsByClaimNumber("CL-900003"));
        assertFalse(claimRepository.existsByClaimNumber("CL-000000"));
    }

    // --------------------------------------------------------
    // Policy-scoped queries
    // --------------------------------------------------------

    @Test
    public void findByPolicy_ReturnsOnlyClaimsOfThatPolicy() {
        claimRepository.save(buildClaim("CL-900004", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900005", otherPolicy, Claim.ClaimStatus.OPEN));

        List<Claim> result = claimRepository.findByPolicy(policy);

        assertEquals(1, result.size());
        assertEquals("CL-900004", result.get(0).getClaimNumber());
    }

    @Test
    public void findByPolicyId_ReturnsOnlyClaimsOfThatPolicy() {
        claimRepository.save(buildClaim("CL-900006", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900007", policy, Claim.ClaimStatus.SETTLED));
        claimRepository.save(buildClaim("CL-900008", otherPolicy, Claim.ClaimStatus.OPEN));

        List<Claim> result = claimRepository.findByPolicyId(policy.getId());

        assertEquals(2, result.size());
        result.forEach(c -> assertEquals(policy.getId(), c.getPolicy().getId()));
    }

    @Test
    public void countByPolicy_CountsOnlyThatPolicysClaims() {
        claimRepository.save(buildClaim("CL-900009", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900010", policy, Claim.ClaimStatus.DENIED));
        claimRepository.save(buildClaim("CL-900011", otherPolicy, Claim.ClaimStatus.OPEN));

        assertEquals(2L, claimRepository.countByPolicy(policy));
        assertEquals(1L, claimRepository.countByPolicy(otherPolicy));
    }

    // --------------------------------------------------------
    // Status queries
    // --------------------------------------------------------

    @Test
    public void findByStatus_ReturnsOnlyMatchingClaims() {
        claimRepository.save(buildClaim("CL-900012", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900013", policy, Claim.ClaimStatus.IN_REVIEW));

        List<Claim> open = claimRepository.findByStatus(Claim.ClaimStatus.OPEN);

        assertEquals(1, open.size());
        assertEquals("CL-900012", open.get(0).getClaimNumber());
    }

    @Test
    public void findByStatus_Paginated_LimitsResults() {
        claimRepository.save(buildClaim("CL-900014", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900015", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900016", policy, Claim.ClaimStatus.OPEN));

        Page<Claim> firstPage = claimRepository.findByStatus(
            Claim.ClaimStatus.OPEN, PageRequest.of(0, 2));

        assertEquals(2, firstPage.getContent().size());
        assertEquals(3L, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
    }

    @Test
    public void countByStatus_GroupsClaimCountsByStatus() {
        claimRepository.save(buildClaim("CL-900017", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900018", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-900019", policy, Claim.ClaimStatus.DENIED));

        Map<Claim.ClaimStatus, Long> counts = new HashMap<>();
        for (Object[] row : claimRepository.countByStatus()) {
            counts.put((Claim.ClaimStatus) row[0], (Long) row[1]);
        }

        assertEquals(Long.valueOf(2L), counts.get(Claim.ClaimStatus.OPEN));
        assertEquals(Long.valueOf(1L), counts.get(Claim.ClaimStatus.DENIED));
        assertFalse(counts.containsKey(Claim.ClaimStatus.SETTLED));
    }

    // --------------------------------------------------------
    // Adjuster and date queries
    // --------------------------------------------------------

    @Test
    public void findByAssignedAdjusterAndStatusIn_FiltersByAdjusterAndStatus() {
        Claim assignedOpen = buildClaim("CL-900020", policy, Claim.ClaimStatus.OPEN);
        assignedOpen.setAssignedAdjuster("adjuster.a@kemper.com");
        claimRepository.save(assignedOpen);

        Claim assignedSettled = buildClaim("CL-900021", policy, Claim.ClaimStatus.SETTLED);
        assignedSettled.setAssignedAdjuster("adjuster.a@kemper.com");
        claimRepository.save(assignedSettled);

        Claim otherAdjuster = buildClaim("CL-900022", policy, Claim.ClaimStatus.OPEN);
        otherAdjuster.setAssignedAdjuster("adjuster.b@kemper.com");
        claimRepository.save(otherAdjuster);

        List<Claim> result = claimRepository.findByAssignedAdjusterAndStatusIn(
            "adjuster.a@kemper.com",
            Arrays.asList(Claim.ClaimStatus.OPEN, Claim.ClaimStatus.IN_REVIEW));

        assertEquals(1, result.size());
        assertEquals("CL-900020", result.get(0).getClaimNumber());
    }

    @Test
    public void findByReportedDateBetween_ReturnsClaimsInsideWindowOnly() {
        Claim inside = buildClaim("CL-900023", policy, Claim.ClaimStatus.OPEN);
        inside.setReportedDate(LocalDate.of(2024, 5, 10));
        claimRepository.save(inside);

        Claim outside = buildClaim("CL-900024", policy, Claim.ClaimStatus.OPEN);
        outside.setReportedDate(LocalDate.of(2024, 8, 10));
        claimRepository.save(outside);

        List<Claim> result = claimRepository.findByReportedDateBetween(
            LocalDate.of(2024, 5, 1), LocalDate.of(2024, 5, 31));

        assertEquals(1, result.size());
        assertEquals("CL-900023", result.get(0).getClaimNumber());
    }

    @Test
    public void findByReportedDateBetween_IsInclusiveOfBoundaries() {
        Claim start = buildClaim("CL-900025", policy, Claim.ClaimStatus.OPEN);
        start.setReportedDate(LocalDate.of(2024, 5, 1));
        claimRepository.save(start);

        Claim end = buildClaim("CL-900026", policy, Claim.ClaimStatus.OPEN);
        end.setReportedDate(LocalDate.of(2024, 5, 31));
        claimRepository.save(end);

        List<Claim> result = claimRepository.findByReportedDateBetween(
            LocalDate.of(2024, 5, 1), LocalDate.of(2024, 5, 31));

        assertEquals(2, result.size());
    }

    // --------------------------------------------------------
    // Aggregates
    // --------------------------------------------------------

    @Test
    public void sumOpenEstimatedAmounts_SumsOpenInReviewAndApprovedOnly() {
        claimRepository.save(withEstimate(
            buildClaim("CL-900027", policy, Claim.ClaimStatus.OPEN), "1000.00"));
        claimRepository.save(withEstimate(
            buildClaim("CL-900028", policy, Claim.ClaimStatus.IN_REVIEW), "250.50"));
        claimRepository.save(withEstimate(
            buildClaim("CL-900029", policy, Claim.ClaimStatus.APPROVED), "749.50"));
        claimRepository.save(withEstimate(
            buildClaim("CL-900030", policy, Claim.ClaimStatus.SETTLED), "5000.00"));
        claimRepository.save(withEstimate(
            buildClaim("CL-900031", policy, Claim.ClaimStatus.DENIED), "9000.00"));

        BigDecimal total = claimRepository.sumOpenEstimatedAmounts();

        assertEquals(0, new BigDecimal("2000.00").compareTo(total));
    }

    @Test
    public void sumOpenEstimatedAmounts_WithNoClaims_ReturnsZero() {
        BigDecimal total = claimRepository.sumOpenEstimatedAmounts();

        assertNotNull("query COALESCEs to 0 rather than null", total);
        assertEquals(0, BigDecimal.ZERO.compareTo(total));
    }

    @Test
    public void findMaxClaimSequence_ReturnsHighestNumericSuffix() {
        claimRepository.save(buildClaim("CL-000042", policy, Claim.ClaimStatus.OPEN));
        claimRepository.save(buildClaim("CL-000007", policy, Claim.ClaimStatus.OPEN));

        assertEquals(Integer.valueOf(42), claimRepository.findMaxClaimSequence());
    }

    @Test
    public void findMaxClaimSequence_WithNoClaims_ReturnsNull() {
        assertEquals(null, claimRepository.findMaxClaimSequence());
    }

    @Test
    public void sumSettledByMonth_GroupsSettledAmountsByLossMonth() {
        Claim januarySettled = buildClaim("CL-900032", policy, Claim.ClaimStatus.SETTLED);
        januarySettled.setDateOfLoss(LocalDate.of(2024, 1, 15));
        januarySettled.setSettledAmount(new BigDecimal("1200.00"));
        claimRepository.save(januarySettled);

        Claim januaryOpen = buildClaim("CL-900033", policy, Claim.ClaimStatus.OPEN);
        januaryOpen.setDateOfLoss(LocalDate.of(2024, 1, 20));
        claimRepository.save(januaryOpen);

        Claim otherYear = buildClaim("CL-900034", policy, Claim.ClaimStatus.SETTLED);
        otherYear.setDateOfLoss(LocalDate.of(2023, 1, 15));
        otherYear.setSettledAmount(new BigDecimal("500.00"));
        claimRepository.save(otherYear);

        List<Object[]> rows = claimRepository.sumSettledByMonth(2024);

        assertEquals(1, rows.size());
        assertEquals(1, ((Number) rows.get(0)[0]).intValue());
        assertEquals(0, new BigDecimal("1200.00").compareTo((BigDecimal) rows.get(0)[1]));
    }

    // --------------------------------------------------------
    // Helpers
    // --------------------------------------------------------

    private Claim withEstimate(Claim claim, String amount) {
        claim.setEstimatedAmount(new BigDecimal(amount));
        return claim;
    }

    private Claim buildClaim(String claimNumber, Policy claimPolicy, Claim.ClaimStatus status) {
        Claim claim = new Claim();
        claim.setClaimNumber(claimNumber);
        claim.setPolicy(claimPolicy);
        claim.setClaimantName("Test Claimant");
        claim.setDateOfLoss(LocalDate.of(2024, 2, 1));
        claim.setReportedDate(LocalDate.of(2024, 2, 3));
        claim.setDescription("Test claim description");
        claim.setEstimatedAmount(new BigDecimal("100.00"));
        claim.setStatus(status);
        return claim;
    }

    private Policy buildPolicy(String policyNumber, User holder) {
        Policy p = new Policy();
        p.setPolicyNumber(policyNumber);
        p.setPolicyHolder(holder);
        p.setCoverageType(Policy.CoverageType.AUTO);
        p.setEffectiveDate(LocalDate.of(2023, 1, 1));
        p.setExpirationDate(LocalDate.of(2025, 12, 31));
        p.setPremium(new BigDecimal("100.00"));
        p.setDeductible(new BigDecimal("500.00"));
        p.setStatus(Policy.PolicyStatus.ACTIVE);
        return p;
    }
}
