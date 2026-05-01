package com.kemper.insurance.automation.models;

/**
 * ClaimTestData - Test data model for insurance claim records in the
 * Kemper Insurance portal automation suite.
 */
public class ClaimTestData {

    private String claimNumber;
    private String policyNumber;
    private String claimType;       // "Auto", "Home"
    private String claimSubType;    // "Collision", "Comprehensive", "Fire", "Water Damage", etc.
    private String status;          // "Open", "Pending Review", "Approved", "Denied", "Closed"
    private String claimantName;
    private String claimantPhone;
    private String claimantEmail;
    private String dateOfLoss;
    private String timeOfLoss;
    private String lossLocationAddress;
    private String lossDescription;
    private String estimatedDamageAmount;
    private String approvedAmount;
    private String policeReportFiled;
    private String policeReportNumber;
    private String thirdPartyInvolved;
    private String thirdPartyName;
    private String thirdPartyInsurer;
    private String denialReasonCode;
    private String denialReasonDescription;
    private String adjusterName;
    private String dateSubmitted;

    // ---------------------------------------------------------------
    // Pre-defined test claims
    // ---------------------------------------------------------------

    public static final ClaimTestData OPEN_AUTO_CLAIM = new ClaimTestData(
        "CLM-2024-AUTO-00441",
        "POL-AUTO-20240115-001",
        "Auto",
        "Collision",
        "Open",
        "Michael Chen",
        "773-555-0202",
        "michael.chen@gmail.com",
        "01/28/2024",
        "14:35",
        "Michigan Ave & E Wacker Dr, Chicago, IL 60601",
        "Vehicle was rear-ended at a stoplight. Significant damage to rear bumper and trunk. " +
        "No injuries reported. Other driver was at fault.",
        "4500",
        null,
        "Yes",
        "CHI-2024-004421",
        "Yes",
        "David Rodriguez",
        "State Farm Insurance",
        null,
        null,
        "Mark Thompson",
        "01/29/2024"
    );

    public static final ClaimTestData APPROVED_HOME_CLAIM = new ClaimTestData(
        "CLM-2024-HOME-00187",
        "POL-HOME-20231001-042",
        "Home",
        "Water Damage",
        "Approved",
        "Patricia Nguyen",
        "312-555-0303",
        "patricia.nguyen@email.com",
        "12/15/2023",
        "02:00",
        "1822 W Belmont Ave, Chicago, IL 60657",
        "Burst pipe in the second floor bathroom caused water damage to ceiling, walls, " +
        "and flooring in the master bedroom and hallway. Emergency plumber was called at 2am.",
        "18500",
        "16200",
        "No",
        null,
        "No",
        null,
        null,
        null,
        null,
        "Lisa Park",
        "12/16/2023"
    );

    public static final ClaimTestData DENIED_AUTO_CLAIM = new ClaimTestData(
        "CLM-2023-AUTO-00892",
        "POL-AUTO-20220601-088",
        "Auto",
        "Comprehensive",
        "Denied",
        "Robert Williams",
        "312-555-0404",
        "r.williams@email.com",
        "11/05/2023",
        "08:20",
        "Parking Lot - 350 N Orleans St, Chicago, IL 60654",
        "Vehicle hood and roof were dented by large hailstorm during weekend event.",
        "3200",
        null,
        "No",
        null,
        "No",
        null,
        null,
        "DNL-004",
        "Policy expired prior to date of loss. Policy expired on 06/01/2023. " +
        "Claimed date of loss is 11/05/2023.",
        "Jennifer Walsh",
        "11/07/2023"
    );

    public static final ClaimTestData NEW_AUTO_CLAIM = new ClaimTestData(
        null,   // Assigned by system after submission
        "POL-AUTO-20240115-001",
        "Auto",
        "Collision",
        null,
        "Michael Chen",
        "773-555-0202",
        "michael.chen@gmail.com",
        "02/14/2024",
        "09:15",
        "2400 W Lawrence Ave, Chicago, IL 60625",
        "Minor fender bender in grocery store parking lot. Backed into another vehicle. " +
        "Both vehicles sustained minor scratches and dents.",
        "1200",
        null,
        "No",
        null,
        "Yes",
        "Unknown Driver - Left Scene",
        "Unknown",
        null,
        null,
        null,
        null
    );

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    public ClaimTestData() {}

    public ClaimTestData(String claimNumber, String policyNumber, String claimType,
                          String claimSubType, String status,
                          String claimantName, String claimantPhone, String claimantEmail,
                          String dateOfLoss, String timeOfLoss,
                          String lossLocationAddress, String lossDescription,
                          String estimatedDamageAmount, String approvedAmount,
                          String policeReportFiled, String policeReportNumber,
                          String thirdPartyInvolved, String thirdPartyName, String thirdPartyInsurer,
                          String denialReasonCode, String denialReasonDescription,
                          String adjusterName, String dateSubmitted) {
        this.claimNumber             = claimNumber;
        this.policyNumber            = policyNumber;
        this.claimType               = claimType;
        this.claimSubType            = claimSubType;
        this.status                  = status;
        this.claimantName            = claimantName;
        this.claimantPhone           = claimantPhone;
        this.claimantEmail           = claimantEmail;
        this.dateOfLoss              = dateOfLoss;
        this.timeOfLoss              = timeOfLoss;
        this.lossLocationAddress     = lossLocationAddress;
        this.lossDescription         = lossDescription;
        this.estimatedDamageAmount   = estimatedDamageAmount;
        this.approvedAmount          = approvedAmount;
        this.policeReportFiled       = policeReportFiled;
        this.policeReportNumber      = policeReportNumber;
        this.thirdPartyInvolved      = thirdPartyInvolved;
        this.thirdPartyName          = thirdPartyName;
        this.thirdPartyInsurer       = thirdPartyInsurer;
        this.denialReasonCode        = denialReasonCode;
        this.denialReasonDescription = denialReasonDescription;
        this.adjusterName            = adjusterName;
        this.dateSubmitted           = dateSubmitted;
    }

    // ---------------------------------------------------------------
    // Getters / Setters
    // ---------------------------------------------------------------

    public String getClaimNumber()                   { return claimNumber; }
    public void setClaimNumber(String v)             { this.claimNumber = v; }

    public String getPolicyNumber()                  { return policyNumber; }
    public void setPolicyNumber(String v)            { this.policyNumber = v; }

    public String getClaimType()                     { return claimType; }
    public void setClaimType(String v)               { this.claimType = v; }

    public String getClaimSubType()                  { return claimSubType; }
    public void setClaimSubType(String v)            { this.claimSubType = v; }

    public String getStatus()                        { return status; }
    public void setStatus(String v)                  { this.status = v; }

    public String getClaimantName()                  { return claimantName; }
    public void setClaimantName(String v)            { this.claimantName = v; }

    public String getClaimantPhone()                 { return claimantPhone; }
    public void setClaimantPhone(String v)           { this.claimantPhone = v; }

    public String getClaimantEmail()                 { return claimantEmail; }
    public void setClaimantEmail(String v)           { this.claimantEmail = v; }

    public String getDateOfLoss()                    { return dateOfLoss; }
    public void setDateOfLoss(String v)              { this.dateOfLoss = v; }

    public String getTimeOfLoss()                    { return timeOfLoss; }
    public void setTimeOfLoss(String v)              { this.timeOfLoss = v; }

    public String getLossLocationAddress()           { return lossLocationAddress; }
    public void setLossLocationAddress(String v)     { this.lossLocationAddress = v; }

    public String getLossDescription()               { return lossDescription; }
    public void setLossDescription(String v)         { this.lossDescription = v; }

    public String getEstimatedDamageAmount()         { return estimatedDamageAmount; }
    public void setEstimatedDamageAmount(String v)   { this.estimatedDamageAmount = v; }

    public String getApprovedAmount()                { return approvedAmount; }
    public void setApprovedAmount(String v)          { this.approvedAmount = v; }

    public String getPoliceReportFiled()             { return policeReportFiled; }
    public void setPoliceReportFiled(String v)       { this.policeReportFiled = v; }

    public String getPoliceReportNumber()            { return policeReportNumber; }
    public void setPoliceReportNumber(String v)      { this.policeReportNumber = v; }

    public String getThirdPartyInvolved()            { return thirdPartyInvolved; }
    public void setThirdPartyInvolved(String v)      { this.thirdPartyInvolved = v; }

    public String getThirdPartyName()                { return thirdPartyName; }
    public void setThirdPartyName(String v)          { this.thirdPartyName = v; }

    public String getThirdPartyInsurer()             { return thirdPartyInsurer; }
    public void setThirdPartyInsurer(String v)       { this.thirdPartyInsurer = v; }

    public String getDenialReasonCode()              { return denialReasonCode; }
    public void setDenialReasonCode(String v)        { this.denialReasonCode = v; }

    public String getDenialReasonDescription()       { return denialReasonDescription; }
    public void setDenialReasonDescription(String v) { this.denialReasonDescription = v; }

    public String getAdjusterName()                  { return adjusterName; }
    public void setAdjusterName(String v)            { this.adjusterName = v; }

    public String getDateSubmitted()                 { return dateSubmitted; }
    public void setDateSubmitted(String v)           { this.dateSubmitted = v; }

    @Override
    public String toString() {
        return "ClaimTestData{claimNumber='" + claimNumber +
               "', policyNumber='" + policyNumber +
               "', claimType='" + claimType +
               "', status='" + status + "'}";
    }
}
