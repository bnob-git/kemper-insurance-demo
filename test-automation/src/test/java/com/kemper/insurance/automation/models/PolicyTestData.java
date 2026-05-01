package com.kemper.insurance.automation.models;

/**
 * PolicyTestData - Test data model for insurance policy records in the
 * Kemper Insurance portal automation suite.
 */
public class PolicyTestData {

    private String policyNumber;
    private String coverageType;      // "Auto", "Home", "Life", "Commercial"
    private String status;            // "Active", "Pending", "Cancelled", "Expired"
    private String policyholderName;
    private String policyholderDob;
    private String effectiveDate;
    private String expirationDate;
    private String coverageLimit;
    private String deductibleAmount;
    private String annualPremium;
    private String insuredPropertyAddress;

    // Auto-specific fields
    private String vehicleVin;
    private String vehicleMake;
    private String vehicleModel;
    private String vehicleYear;
    private String vehicleLicensePlate;

    // Home-specific fields
    private String propertyType;      // "Single Family", "Condo", "Townhouse", "Mobile Home"
    private String yearBuilt;
    private String squareFootage;
    private String constructionType;

    // ---------------------------------------------------------------
    // Pre-defined test policies
    // ---------------------------------------------------------------

    public static final PolicyTestData ACTIVE_AUTO_POLICY = new PolicyTestData(
        "POL-AUTO-20240115-001",
        "Auto",
        "Active",
        "Michael Chen",
        "03/14/1985",
        "01/15/2024",
        "01/15/2025",
        "100000",
        "500",
        "1248.00",
        "4521 N Lincoln Ave, Chicago, IL 60625",
        "1HGBH41JXMN109186",
        "Honda",
        "Accord",
        "2021",
        "IL 8FX 2341",
        null, null, null, null
    );

    public static final PolicyTestData ACTIVE_HOME_POLICY = new PolicyTestData(
        "POL-HOME-20231001-042",
        "Home",
        "Active",
        "Patricia Nguyen",
        "07/22/1978",
        "10/01/2023",
        "10/01/2024",
        "350000",
        "2500",
        "2184.00",
        "1822 W Belmont Ave, Chicago, IL 60657",
        null, null, null, null, null,
        "Single Family", "1998", "1850", "Brick"
    );

    public static final PolicyTestData EXPIRED_POLICY = new PolicyTestData(
        "POL-AUTO-20220601-088",
        "Auto",
        "Expired",
        "Robert Williams",
        "11/30/1970",
        "06/01/2022",
        "06/01/2023",
        "50000",
        "1000",
        "876.00",
        "2200 S Michigan Ave, Chicago, IL 60616",
        "2T1BURHE0JC026285",
        "Toyota",
        "Corolla",
        "2018",
        "IL 4MZ 9870",
        null, null, null, null
    );

    public static final PolicyTestData PENDING_NEW_AUTO_POLICY = new PolicyTestData(
        null,    // policy number assigned by system
        "Auto",
        "Pending",
        "James Anderson",
        "05/08/1990",
        "02/01/2024",
        "02/01/2025",
        "150000",
        "750",
        "1560.00",
        "333 W Wacker Dr, Chicago, IL 60606",
        "WBAEW53464B330547",
        "BMW",
        "3 Series",
        "2020",
        "IL 6TK 4521",
        null, null, null, null
    );

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    public PolicyTestData() {}

    public PolicyTestData(String policyNumber, String coverageType, String status,
                           String policyholderName, String policyholderDob,
                           String effectiveDate, String expirationDate,
                           String coverageLimit, String deductibleAmount, String annualPremium,
                           String insuredPropertyAddress,
                           String vehicleVin, String vehicleMake, String vehicleModel,
                           String vehicleYear, String vehicleLicensePlate,
                           String propertyType, String yearBuilt, String squareFootage,
                           String constructionType) {
        this.policyNumber            = policyNumber;
        this.coverageType            = coverageType;
        this.status                  = status;
        this.policyholderName        = policyholderName;
        this.policyholderDob         = policyholderDob;
        this.effectiveDate           = effectiveDate;
        this.expirationDate          = expirationDate;
        this.coverageLimit           = coverageLimit;
        this.deductibleAmount        = deductibleAmount;
        this.annualPremium           = annualPremium;
        this.insuredPropertyAddress  = insuredPropertyAddress;
        this.vehicleVin              = vehicleVin;
        this.vehicleMake             = vehicleMake;
        this.vehicleModel            = vehicleModel;
        this.vehicleYear             = vehicleYear;
        this.vehicleLicensePlate     = vehicleLicensePlate;
        this.propertyType            = propertyType;
        this.yearBuilt               = yearBuilt;
        this.squareFootage           = squareFootage;
        this.constructionType        = constructionType;
    }

    // ---------------------------------------------------------------
    // Getters / Setters
    // ---------------------------------------------------------------

    public String getPolicyNumber()               { return policyNumber; }
    public void setPolicyNumber(String v)         { this.policyNumber = v; }

    public String getCoverageType()               { return coverageType; }
    public void setCoverageType(String v)         { this.coverageType = v; }

    public String getStatus()                     { return status; }
    public void setStatus(String v)               { this.status = v; }

    public String getPolicyholderName()           { return policyholderName; }
    public void setPolicyholderName(String v)     { this.policyholderName = v; }

    public String getPolicyholderDob()            { return policyholderDob; }
    public void setPolicyholderDob(String v)      { this.policyholderDob = v; }

    public String getEffectiveDate()              { return effectiveDate; }
    public void setEffectiveDate(String v)        { this.effectiveDate = v; }

    public String getExpirationDate()             { return expirationDate; }
    public void setExpirationDate(String v)       { this.expirationDate = v; }

    public String getCoverageLimit()              { return coverageLimit; }
    public void setCoverageLimit(String v)        { this.coverageLimit = v; }

    public String getDeductibleAmount()           { return deductibleAmount; }
    public void setDeductibleAmount(String v)     { this.deductibleAmount = v; }

    public String getAnnualPremium()              { return annualPremium; }
    public void setAnnualPremium(String v)        { this.annualPremium = v; }

    public String getInsuredPropertyAddress()     { return insuredPropertyAddress; }
    public void setInsuredPropertyAddress(String v){ this.insuredPropertyAddress = v; }

    public String getVehicleVin()                 { return vehicleVin; }
    public void setVehicleVin(String v)           { this.vehicleVin = v; }

    public String getVehicleMake()                { return vehicleMake; }
    public void setVehicleMake(String v)          { this.vehicleMake = v; }

    public String getVehicleModel()               { return vehicleModel; }
    public void setVehicleModel(String v)         { this.vehicleModel = v; }

    public String getVehicleYear()                { return vehicleYear; }
    public void setVehicleYear(String v)          { this.vehicleYear = v; }

    public String getVehicleLicensePlate()        { return vehicleLicensePlate; }
    public void setVehicleLicensePlate(String v)  { this.vehicleLicensePlate = v; }

    public String getPropertyType()               { return propertyType; }
    public void setPropertyType(String v)         { this.propertyType = v; }

    public String getYearBuilt()                  { return yearBuilt; }
    public void setYearBuilt(String v)            { this.yearBuilt = v; }

    public String getSquareFootage()              { return squareFootage; }
    public void setSquareFootage(String v)        { this.squareFootage = v; }

    public String getConstructionType()           { return constructionType; }
    public void setConstructionType(String v)     { this.constructionType = v; }

    @Override
    public String toString() {
        return "PolicyTestData{policyNumber='" + policyNumber +
               "', coverageType='" + coverageType +
               "', status='" + status + "'}";
    }
}
