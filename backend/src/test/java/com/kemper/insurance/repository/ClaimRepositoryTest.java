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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = DatabaseConfig.class)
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
        holder.setEmail("claim-holder@test.com");
        holder.setPasswordHash("hashed-password");
        holder.setFirstName("Claim");
        holder.setLastName("Holder");
        holder.setRole(User.Role.CUSTOMER);
        holder.setActive(true);
        holder = userRepository.save(holder);

        policy = savePolicy("KP-100001", holder);
        otherPolicy = savePolicy("KP-100002", holder);
    }

    @Test
    public void findByClaimNumberAndExists_ReturnMatchingState() {
        saveClaim("CL-000101", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");

        assertTrue(claimRepository.findByClaimNumber("CL-000101").isPresent());
        assertFalse(claimRepository.findByClaimNumber("CL-999999").isPresent());
        assertTrue(claimRepository.existsByClaimNumber("CL-000101"));
        assertFalse(claimRepository.existsByClaimNumber("CL-999999"));
    }

    @Test
    public void policyQueries_ReturnOnlyMatchingClaims() {
        saveClaim("CL-000102", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");
        saveClaim("CL-000103", policy, Claim.ClaimStatus.IN_REVIEW, "Blair", LocalDate.now(), "200.00");
        saveClaim("CL-000104", otherPolicy, Claim.ClaimStatus.OPEN, "Casey", LocalDate.now(), "300.00");

        assertEquals(2, claimRepository.findByPolicy(policy).size());
        assertEquals(2, claimRepository.findByPolicyId(policy.getId()).size());
        assertEquals(1, claimRepository.countByPolicy(otherPolicy));
    }

    @Test
    public void statusQueries_ReturnListAndPage() {
        saveClaim("CL-000105", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");
        saveClaim("CL-000106", policy, Claim.ClaimStatus.OPEN, "Blair", LocalDate.now(), "200.00");
        saveClaim("CL-000107", policy, Claim.ClaimStatus.DENIED, "Casey", LocalDate.now(), "300.00");

        List<Claim> openClaims = claimRepository.findByStatus(Claim.ClaimStatus.OPEN);
        Page<Claim> openPage =
            claimRepository.findByStatus(Claim.ClaimStatus.OPEN, PageRequest.of(0, 1));

        assertEquals(2, openClaims.size());
        assertEquals(2, openPage.getTotalElements());
        assertEquals(1, openPage.getContent().size());
    }

    @Test
    public void adjusterQuery_FiltersByAdjusterAndStatuses() {
        saveClaim("CL-000108", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");
        saveClaim("CL-000109", policy, Claim.ClaimStatus.APPROVED, "Alex", LocalDate.now(), "200.00");
        saveClaim("CL-000110", policy, Claim.ClaimStatus.DENIED, "Alex", LocalDate.now(), "300.00");
        saveClaim("CL-000111", policy, Claim.ClaimStatus.OPEN, "Blair", LocalDate.now(), "400.00");

        List<Claim> claims = claimRepository.findByAssignedAdjusterAndStatusIn(
            "Alex", Arrays.asList(Claim.ClaimStatus.OPEN, Claim.ClaimStatus.APPROVED));

        assertEquals(2, claims.size());
        assertTrue(claims.stream().allMatch(claim -> "Alex".equals(claim.getAssignedAdjuster())));
    }

    @Test
    public void findByReportedDateBetween_ReturnsInclusiveWindow() {
        saveClaim("CL-000112", policy, Claim.ClaimStatus.OPEN, "Alex",
            LocalDate.of(2026, 7, 10), "100.00");
        saveClaim("CL-000113", policy, Claim.ClaimStatus.OPEN, "Alex",
            LocalDate.of(2026, 7, 20), "200.00");

        List<Claim> claims = claimRepository.findByReportedDateBetween(
            LocalDate.of(2026, 7, 9), LocalDate.of(2026, 7, 15));

        assertEquals(1, claims.size());
        assertEquals("CL-000112", claims.get(0).getClaimNumber());
    }

    @Test
    public void aggregateQueries_CountStatusesAndOpenAmounts() {
        saveClaim("CL-000114", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.25");
        saveClaim("CL-000115", policy, Claim.ClaimStatus.APPROVED, "Alex", LocalDate.now(), "200.25");
        saveClaim("CL-000116", policy, Claim.ClaimStatus.DENIED, "Alex", LocalDate.now(), "900.00");

        List<Object[]> counts = claimRepository.countByStatus();
        BigDecimal openTotal = claimRepository.sumOpenEstimatedAmounts();

        assertTrue(counts.stream().anyMatch(row ->
            row[0] == Claim.ClaimStatus.OPEN && ((Long) row[1]) == 1L));
        assertEquals(0, new BigDecimal("300.50").compareTo(openTotal));
    }

    @Test
    public void sumSettledByMonth_GroupsCurrentYearSettlements() {
        Claim julyClaim = saveClaim(
            "CL-000117", policy, Claim.ClaimStatus.SETTLED, "Alex",
            LocalDate.of(2026, 7, 10), "100.00");
        julyClaim.setDateOfLoss(LocalDate.of(2026, 7, 9));
        julyClaim.setSettledAmount(new BigDecimal("75.50"));
        claimRepository.save(julyClaim);

        List<Object[]> totals = claimRepository.sumSettledByMonth(2026);

        assertEquals(1, totals.size());
        assertEquals(7, ((Number) totals.get(0)[0]).intValue());
        assertEquals(0, new BigDecimal("75.50").compareTo(
            new BigDecimal(totals.get(0)[1].toString())));
    }

    @Test
    public void findMaxClaimSequence_ReturnsHighestNumericSuffix() {
        saveClaim("CL-000123", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");
        saveClaim("CL-000450", policy, Claim.ClaimStatus.OPEN, "Alex", LocalDate.now(), "100.00");

        assertEquals(Integer.valueOf(450), claimRepository.findMaxClaimSequence());
    }

    private Policy savePolicy(String policyNumber, User holder) {
        Policy result = new Policy();
        result.setPolicyNumber(policyNumber);
        result.setPolicyHolder(holder);
        result.setCoverageType(Policy.CoverageType.AUTO);
        result.setEffectiveDate(LocalDate.of(2025, 1, 1));
        result.setExpirationDate(LocalDate.of(2027, 1, 1));
        result.setPremium(new BigDecimal("100.00"));
        result.setDeductible(new BigDecimal("500.00"));
        result.setStatus(Policy.PolicyStatus.ACTIVE);
        return policyRepository.save(result);
    }

    private Claim saveClaim(String claimNumber, Policy claimPolicy, Claim.ClaimStatus status,
                            String adjuster, LocalDate reportedDate, String estimatedAmount) {
        Claim claim = new Claim();
        claim.setClaimNumber(claimNumber);
        claim.setPolicy(claimPolicy);
        claim.setClaimantName("Test Claimant");
        claim.setDateOfLoss(reportedDate.minusDays(1));
        claim.setReportedDate(reportedDate);
        claim.setDescription("Test description");
        claim.setIncidentType("Collision");
        claim.setEstimatedAmount(new BigDecimal(estimatedAmount));
        claim.setStatus(status);
        claim.setAssignedAdjuster(adjuster);
        return claimRepository.save(claim);
    }
}
