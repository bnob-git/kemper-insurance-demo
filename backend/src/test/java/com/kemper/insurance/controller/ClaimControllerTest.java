package com.kemper.insurance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kemper.insurance.model.dto.ClaimDTO;
import com.kemper.insurance.model.entity.Claim;
import com.kemper.insurance.service.ClaimService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for ClaimController.
 *
 * LEGACY: JUnit 4 patterns.
 * Migration: JUnit 5 — see PolicyControllerTest for full migration notes.
 */
@RunWith(MockitoJUnitRunner.class)
public class ClaimControllerTest {

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private ClaimController claimController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private ClaimDTO testClaimDTO;

    // LEGACY: @Before → @BeforeEach (JUnit 5)
    @Before
    public void setUp() {
        // Register bean validator so @Valid on @RequestBody triggers validation in standalone MockMvc.
        // LEGACY: In a full @SpringBootTest or @WebMvcTest this is automatic.
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = MockMvcBuilders.standaloneSetup(claimController)
                                 .setValidator(validator)
                                 .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        testClaimDTO = new ClaimDTO();
        testClaimDTO.setId(1L);
        testClaimDTO.setClaimNumber("CL-000001");
        testClaimDTO.setPolicyId(1L);
        testClaimDTO.setPolicyNumber("KP-000001");
        testClaimDTO.setClaimantName("Sarah Johnson");
        testClaimDTO.setDateOfLoss(LocalDate.of(2023, 9, 14));
        testClaimDTO.setReportedDate(LocalDate.of(2023, 9, 15));
        testClaimDTO.setDescription("Rear-end collision on Oak St.");
        testClaimDTO.setIncidentType("Collision - Rear End");
        testClaimDTO.setEstimatedAmount(new BigDecimal("4800.00"));
        testClaimDTO.setSettledAmount(new BigDecimal("4250.00"));
        testClaimDTO.setStatus(Claim.ClaimStatus.SETTLED);
        testClaimDTO.setAssignedAdjuster("Mike Chen");
    }

    // --------------------------------------------------------
    // GET /api/claims
    // --------------------------------------------------------

    @Test
    public void getAllClaims_ReturnsList() throws Exception {
        List<ClaimDTO> claims = Arrays.asList(testClaimDTO);
        when(claimService.getAllClaims()).thenReturn(claims);

        mockMvc.perform(get("/api/claims"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data", hasSize(1)))
               .andExpect(jsonPath("$.data[0].claimNumber", is("CL-000001")))
               .andExpect(jsonPath("$.data[0].status", is("SETTLED")));

        verify(claimService, times(1)).getAllClaims();
    }

    @Test
    public void getAllClaims_WithAdjusterParam_DelegatesToAdjusterQuery() throws Exception {
        when(claimService.getOpenClaimsForAdjuster("Mike Chen"))
            .thenReturn(Arrays.asList(testClaimDTO));

        mockMvc.perform(get("/api/claims").param("adjuster", "Mike Chen"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(1)));

        verify(claimService, times(1)).getOpenClaimsForAdjuster("Mike Chen");
        verify(claimService, times(0)).getAllClaims();
    }

    @Test
    public void getAllClaims_WithBlankAdjuster_DelegatesToAllClaims() throws Exception {
        when(claimService.getAllClaims()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/claims").param("adjuster", "   "))
               .andExpect(status().isOk());

        verify(claimService).getAllClaims();
    }

    @Test
    public void getAllClaims_WhenEmpty_ReturnsEmptyList() throws Exception {
        when(claimService.getAllClaims()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/claims"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data", hasSize(0)));
    }

    // --------------------------------------------------------
    // GET /api/claims/{id}
    // --------------------------------------------------------

    @Test
    public void getClaimById_WhenExists_ReturnsClaim() throws Exception {
        when(claimService.getClaimById(1L)).thenReturn(testClaimDTO);

        mockMvc.perform(get("/api/claims/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.claimNumber", is("CL-000001")))
               .andExpect(jsonPath("$.data.claimantName", is("Sarah Johnson")))
               .andExpect(jsonPath("$.data.assignedAdjuster", is("Mike Chen")));
    }

    // --------------------------------------------------------
    // POST /api/claims
    // --------------------------------------------------------

    @Test
    public void createClaim_WithValidInput_Returns201() throws Exception {
        ClaimDTO createRequest = new ClaimDTO();
        createRequest.setPolicyId(1L);
        createRequest.setClaimantName("Sarah Johnson");
        createRequest.setDateOfLoss(LocalDate.of(2024, 1, 20));
        createRequest.setDescription("Hail damage to vehicle roof and hood.");
        createRequest.setIncidentType("Weather - Hail");
        createRequest.setEstimatedAmount(new BigDecimal("3200.00"));

        ClaimDTO createdClaim = new ClaimDTO();
        createdClaim.setId(6L);
        createdClaim.setClaimNumber("CL-000006");
        createdClaim.setStatus(Claim.ClaimStatus.OPEN);

        when(claimService.createClaim(any(ClaimDTO.class))).thenReturn(createdClaim);

        mockMvc.perform(post("/api/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.success", is(true)))
               .andExpect(jsonPath("$.data.claimNumber", is("CL-000006")))
               .andExpect(jsonPath("$.data.status", is("OPEN")));

        verify(claimService, times(1)).createClaim(any(ClaimDTO.class));
    }

    @Test
    public void createClaim_WithMissingRequiredField_Returns400() throws Exception {
        // Missing claimantName and description — required fields
        ClaimDTO incompleteRequest = new ClaimDTO();
        incompleteRequest.setPolicyId(1L);
        incompleteRequest.setDateOfLoss(LocalDate.of(2024, 1, 20));
        // claimantName and description intentionally omitted

        mockMvc.perform(post("/api/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incompleteRequest)))
               .andExpect(status().isBadRequest());
    }

    // --------------------------------------------------------
    // PUT /api/claims/{id}
    // --------------------------------------------------------

    @Test
    public void updateClaim_StatusTransitionToInReview_Returns200() throws Exception {
        ClaimDTO updateRequest = new ClaimDTO();
        updateRequest.setStatus(Claim.ClaimStatus.IN_REVIEW);
        updateRequest.setAssignedAdjuster("Patricia Williams");

        ClaimDTO updatedClaim = new ClaimDTO();
        updatedClaim.setId(5L);
        updatedClaim.setClaimNumber("CL-000005");
        updatedClaim.setStatus(Claim.ClaimStatus.IN_REVIEW);
        updatedClaim.setAssignedAdjuster("Patricia Williams");

        when(claimService.updateClaim(eq(5L), any(ClaimDTO.class))).thenReturn(updatedClaim);

        mockMvc.perform(put("/api/claims/5")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.status", is("IN_REVIEW")))
               .andExpect(jsonPath("$.data.assignedAdjuster", is("Patricia Williams")));
    }
}
