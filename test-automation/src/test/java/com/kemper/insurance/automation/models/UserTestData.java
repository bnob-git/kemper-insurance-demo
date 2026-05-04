package com.kemper.insurance.automation.models;

/**
 * UserTestData - Test data model representing a portal user account.
 * Used across login, authentication, and permission tests.
 */
public class UserTestData {

    private String email;
    private String password;
    private String role;         // "AGENT", "CUSTOMER", "ADMIN", "ADJUSTER"
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String agentId;
    private boolean active;

    // ---------------------------------------------------------------
    // Pre-defined test users
    // ---------------------------------------------------------------

    public static final UserTestData VALID_AGENT = new UserTestData(
        "sarah.johnson@kemper-agent.com",
        "Agent@Secure2024!",
        "AGENT",
        "Sarah",
        "Johnson",
        "312-555-0101",
        "AGT-10042",
        true
    );

    public static final UserTestData VALID_CUSTOMER = new UserTestData(
        "michael.chen@gmail.com",
        "Customer@Pass2024#",
        "CUSTOMER",
        "Michael",
        "Chen",
        "773-555-0202",
        null,
        true
    );

    public static final UserTestData VALID_ADMIN = new UserTestData(
        "admin@kemper.com",
        "Admin@KemperIT2024$",
        "ADMIN",
        "System",
        "Administrator",
        "800-555-0001",
        null,
        true
    );

    public static final UserTestData VALID_ADJUSTER = new UserTestData(
        "james.adjuster@kemper.com",
        "Adjuster@Secure2024!",
        "ADJUSTER",
        "James",
        "Williams",
        "312-555-0404",
        null,
        true
    );

    public static final UserTestData LOCKED_ACCOUNT = new UserTestData(
        "locked.user@kemper.com",
        "AnyPassword123",
        "CUSTOMER",
        "Locked",
        "User",
        "555-555-5555",
        null,
        false
    );

    public static final UserTestData INVALID_EMAIL = new UserTestData(
        "nonexistent@nowhere.com",
        "WrongPass123",
        null, null, null, null, null,
        false
    );

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    public UserTestData() {}

    public UserTestData(String email, String password, String role,
                        String firstName, String lastName, String phoneNumber,
                        String agentId, boolean active) {
        this.email       = email;
        this.password    = password;
        this.role        = role;
        this.firstName   = firstName;
        this.lastName    = lastName;
        this.phoneNumber = phoneNumber;
        this.agentId     = agentId;
        this.active      = active;
    }

    // ---------------------------------------------------------------
    // Getters / Setters
    // ---------------------------------------------------------------

    public String getEmail()           { return email; }
    public void setEmail(String v)     { this.email = v; }

    public String getPassword()        { return password; }
    public void setPassword(String v)  { this.password = v; }

    public String getRole()            { return role; }
    public void setRole(String v)      { this.role = v; }

    public String getFirstName()       { return firstName; }
    public void setFirstName(String v) { this.firstName = v; }

    public String getLastName()        { return lastName; }
    public void setLastName(String v)  { this.lastName = v; }

    public String getFullName() {
        return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
    }

    public String getPhoneNumber()        { return phoneNumber; }
    public void setPhoneNumber(String v)  { this.phoneNumber = v; }

    public String getAgentId()        { return agentId; }
    public void setAgentId(String v)  { this.agentId = v; }

    public boolean isActive()         { return active; }
    public void setActive(boolean v)  { this.active = v; }

    @Override
    public String toString() {
        return "UserTestData{email='" + email + "', role='" + role + "', active=" + active + "}";
    }
}
