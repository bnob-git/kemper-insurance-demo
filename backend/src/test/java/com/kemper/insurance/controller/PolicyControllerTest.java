package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kemper.insurance.exception.ResourceNotFoundException;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.model.dto.PolicyDTO;
import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.model.entity.Policy;
import com.kemper.insurance.service.ClaimService;
import com.kemper.insurance.service.PolicyService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for PolicyController.
 *
 * LEGACY: JUnit 4 (@RunWith, @Before, @Test).
 *
 * Migration to JUnit 5 (Spring Boot 3.x):
 *   - @RunWith(MockitoJUnitRunner.class) → @ExtendWith(MockitoExtension.class)
 *   - @Before                            → @BeforeEach
 *   - @Test (org.junit.Test)             → @Test (org.junit.jupiter.api.Test)
 *   - Remove junit 4 from pom.xml; spring-boot-starter-test includes JUnit 5
 *
 * Migration to Spring Boot test style (@SpringBootTest / @WebMvcTest):
 *   - Replace manual MockMvc setup with @WebMvcTest(PolicyController.class)
 *   - Auto-injects MockMvc, auto-registers message converters
 *   - @MockBean instead of @Mock + @InjectMocks
 *
 * LEGACY: Manual MockMvc standalone setup without security filter chain.
 * Migration: @WebMvcTest includes full security context (can be disabled with
 * @AutoConfigureMockMvc(addFilters = false) or configured with @WithMockUser).
 */
@RunWith(MockitoJUnitRunner.class)
public class PolicyControllerTest {

    // LEGACY: @Mock + @InjectMocks pattern (still valid but see Boot migration note above)
    @Mock
    private PolicyService policyService;

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private PolicyController policyController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    // LEGACY: Test data fixtures built manually in setUp
    private PolicyDTO testPolicyDTO;

    // LEGACY: @Before (JUnit 4) → @BeforeEach (JUnit 5)
    @Before
    public void setUp() {
        // LEGACY: Manual MockMvc standalone setup — no Spring context loaded
        mockMvc = MockMvcBuilders.standaloneSetup(policyController).build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Build test fixture
        testPolicyDTO = new PolicyDTO();
        testPolicyDTO.setId(1L);
        testPolicyDTO.setPolicyNumber("KP-000001");
        testPolicyDTO.setPolicyHolderId(3L);
        testPolicyDTO.setPolicyHolderName("Sarah Johnson");
        testPolicyDTO.setCoverageType(Policy.CoverageType.AUTO);
        testPolicyDTO.setEffectiveDate(LocalDate.of(2023, 7, 1));
        testPolicyDTO.setExpirationDate(LocalDate.of(2024, 7, 1));
        testPolicyDTO.setPremium(new BigDecimal("142.50"));
        testPolicyDTO.setDeductible(new BigDecimal("500.00"));
        testPolicyDTO.setStatus(Policy.PolicyStatus.ACTIVE);
    }

    // --------------------------------------------------------
    // GET /api/policies
    // --------------------------------------------------------

    @Test
    public void getAllPolicies_ReturnsListOfPolicies() throws Exception {
        // Arrange
        List<PolicyDTO> policies = Arrays.asList(testPolicyDTO);
        when(policyService.getAllPolicies()).thenReturn(policies);

        // Act & Assert
        mockMvc.perform(get("/api/policies")
                .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].policyNumber", is("KP-000001")))
               .andExpect(jsonPath("$.data[0].coverageType", is("AUTO")));

        verify(policyService, times(1)).getAllPolicies();
    }

    @Test
    public void getAllPolicies_WhenEmpty_ReturnsEmptyList() throws Exception {
        when(policyService.getAllPolicies()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/policies"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    public void getAllPolicies_WithHolderId_CallsGetByHolder() throws Exception {
        List<PolicyDTO> policies = Arrays.asList(testPolicyDTO);
        when(policyService.getPoliciesByHolder(3L)).thenReturn(policies);

        mockMvc.perform(get("/api/policies").param("holderId", "3"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(1)));

        verify(policyService, times(1)).getPoliciesByHolder(3L);
        verify(policyService, times(0)).getAllPolicies();
    }

    // --------------------------------------------------------
    // GET /api/policies/{id}
    // --------------------------------------------------------

    @Test
    public void getPolicyById_WhenExists_ReturnsPolicyDTO() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(testPolicyDTO);

        mockMvc.perform(get("/api/policies/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.id", is(1)))
               .andExpect(jsonPath("$.data.policyNumber", is("KP-000001")))
               .andExpect(jsonPath("$.data.status", is("ACTIVE")));
    }

    @Test
    public void getPolicyById_WhenNotExists_Returns404() throws Exception {
        when(policyService.getPolicyById(99L))
            .thenThrow(new ResourceNotFoundException("Policy", "id", 99L));

        // LEGACY: No @ControllerAdvice wired in standalone MockMvc — exception propagates
        // Migration: @WebMvcTest auto-wires @ControllerAdvice (GlobalExceptionHandler)
        // For now we just verify the exception is thrown
        mockMvc.perform(get("/api/policies/99"))
               .andExpect(status().isNotFound());
    }

    // --------------------------------------------------------
    // POST /api/policies
    // --------------------------------------------------------

    @Test
    public void createPolicy_WithValidInput_Returns201() throws Exception {
        PolicyDTO createRequest = new PolicyDTO();
        createRequest.setPolicyHolderId(3L);
        createRequest.setCoverageType(Policy.CoverageType.HOME);
        createRequest.setEffectiveDate(LocalDate.of(2024, 3, 1));
        createRequest.setExpirationDate(LocalDate.of(2025, 3, 1));
        createRequest.setPremium(new BigDecimal("215.00"));
        createRequest.setDeductible(new BigDecimal("1500.00"));

        PolicyDTO createdDTO = new PolicyDTO();
        createdDTO.setId(9L);
        createdDTO.setPolicyNumber("KP-000009");
        createdDTO.setStatus(Policy.PolicyStatus.PENDING);

        when(policyService.createPolicy(any(PolicyDTO.class))).thenReturn(createdDTO);

        mockMvc.perform(post("/api/policies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.policyNumber", is("KP-000009")));

        verify(policyService, times(1)).createPolicy(any(PolicyDTO.class));
    }

    // --------------------------------------------------------
    // PUT /api/policies/{id}
    // --------------------------------------------------------

    @Test
    public void updatePolicy_WithValidInput_Returns200() throws Exception {
        PolicyDTO updateRequest = new PolicyDTO();
        updateRequest.setStatus(Policy.PolicyStatus.ACTIVE);

        PolicyDTO updatedDTO = new PolicyDTO();
        updatedDTO.setId(1L);
        updatedDTO.setPolicyNumber("KP-000001");
        updatedDTO.setStatus(Policy.PolicyStatus.ACTIVE);

        when(policyService.updatePolicy(eq(1L), any(PolicyDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/policies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.status", is("ACTIVE")));
    }

    // --------------------------------------------------------
    // DELETE /api/policies/{id}
    // --------------------------------------------------------

    @Test
    public void deletePolicy_WhenExists_Returns200() throws Exception {
        doNothing().when(policyService).deletePolicy(1L);

        mockMvc.perform(delete("/api/policies/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)));

        verify(policyService, times(1)).deletePolicy(1L);
    }

    // --------------------------------------------------------
    // GET /api/policies/{id}/claims
    // --------------------------------------------------------

    @Test
    public void getClaimsForPolicy_WhenPolicyExists_ReturnsClaims() throws Exception {
        ClaimDTO claimDTO = new ClaimDTO();
        claimDTO.setId(2L);
        claimDTO.setClaimNumber("CL-000001");
        claimDTO.setPolicyId(1L);
        claimDTO.setPolicyNumber("KP-000001");
        claimDTO.setClaimantName("Sarah Johnson");
        claimDTO.setStatus(Claim.ClaimStatus.OPEN);

        when(policyService.getPolicyById(1L)).thenReturn(testPolicyDTO);
        when(claimService.getClaimsByPolicy(1L)).thenReturn(Arrays.asList(claimDTO));

        mockMvc.perform(get("/api/policies/1/claims"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].claimNumber", is("CL-000001")));

        // The policy is looked up first so unknown policies surface as 404
        verify(policyService, times(1)).getPolicyById(1L);
        verify(claimService, times(1)).getClaimsByPolicy(1L);
    }

    @Test
    public void getClaimsForPolicy_WhenPolicyHasNoClaims_ReturnsEmptyList() throws Exception {
        when(policyService.getPolicyById(1L)).thenReturn(testPolicyDTO);
        when(claimService.getClaimsByPolicy(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/policies/1/claims"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    public void getClaimsForPolicy_WhenPolicyMissing_Returns404AndSkipsClaimLookup() throws Exception {
        when(policyService.getPolicyById(99L))
            .thenThrow(new ResourceNotFoundException("Policy", "id", 99L));

        mockMvc.perform(get("/api/policies/99/claims"))
               .andExpect(status().isNotFound());

        verify(claimService, times(0)).getClaimsByPolicy(99L);
    }
}
