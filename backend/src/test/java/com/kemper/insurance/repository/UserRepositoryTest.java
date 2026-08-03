package com.kemper.insurance.repository;

import com.kemper.insurance.config.DatabaseConfig;
import com.kemper.insurance.model.entity.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Integration tests for UserRepository using an in-memory H2 database.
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
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private User agent;

    @Before
    public void setUp() {
        agent = userRepository.save(buildUser("agent.one@kemper.com", User.Role.AGENT, "AG-9001", true));
        userRepository.save(buildUser("agent.two@kemper.com", User.Role.AGENT, "AG-9002", false));
        userRepository.save(buildUser("customer.one@kemper.com", User.Role.CUSTOMER, null, true));
        userRepository.save(buildUser("admin.one@kemper.com", User.Role.ADMIN, null, true));
    }

    // --------------------------------------------------------
    // Save / findById
    // --------------------------------------------------------

    @Test
    public void save_NewUser_AssignsIdAndTimestamps() {
        User saved = userRepository.save(buildUser("fresh@kemper.com", User.Role.CUSTOMER, null, true));

        assertNotNull(saved.getId());
        assertNotNull("@PrePersist populates createdAt", saved.getCreatedAt());
        assertTrue(userRepository.findById(saved.getId()).isPresent());
    }

    // --------------------------------------------------------
    // findByEmailIgnoreCase
    // --------------------------------------------------------

    @Test
    public void findByEmailIgnoreCase_MatchesRegardlessOfCase() {
        Optional<User> result = userRepository.findByEmailIgnoreCase("AGENT.ONE@KEMPER.COM");

        assertTrue(result.isPresent());
        assertEquals("agent.one@kemper.com", result.get().getEmail());
    }

    @Test
    public void findByEmailIgnoreCase_WhenMissing_ReturnsEmpty() {
        assertFalse(userRepository.findByEmailIgnoreCase("nobody@kemper.com").isPresent());
    }

    // --------------------------------------------------------
    // findByAgentCode
    // --------------------------------------------------------

    @Test
    public void findByAgentCode_WhenExists_ReturnsUser() {
        Optional<User> result = userRepository.findByAgentCode("AG-9001");

        assertTrue(result.isPresent());
        assertEquals("agent.one@kemper.com", result.get().getEmail());
    }

    @Test
    public void findByAgentCode_WhenMissing_ReturnsEmpty() {
        assertFalse(userRepository.findByAgentCode("AG-0000").isPresent());
    }

    // --------------------------------------------------------
    // Role / active filters
    // --------------------------------------------------------

    @Test
    public void findByRole_ReturnsActiveAndInactiveUsersOfThatRole() {
        List<User> agents = userRepository.findByRole(User.Role.AGENT);

        assertEquals(2, agents.size());
        agents.forEach(u -> assertEquals(User.Role.AGENT, u.getRole()));
    }

    @Test
    public void findByRoleAndActiveTrue_ExcludesDeactivatedUsers() {
        List<User> activeAgents = userRepository.findByRoleAndActiveTrue(User.Role.AGENT);

        assertEquals(1, activeAgents.size());
        assertEquals("agent.one@kemper.com", activeAgents.get(0).getEmail());
    }

    @Test
    public void findByActiveTrue_ReturnsOnlyActiveUsers() {
        List<User> active = userRepository.findByActiveTrue();

        assertEquals(3, active.size());
        active.forEach(u -> assertTrue(u.isActive()));
    }

    @Test
    public void findAllNonAdminActiveUsers_ExcludesAdminsAndInactiveUsers() {
        List<User> result = userRepository.findAllNonAdminActiveUsers();

        assertEquals(2, result.size());
        result.forEach(u -> {
            assertTrue(u.isActive());
            assertFalse(User.Role.ADMIN.equals(u.getRole()));
        });
    }

    // --------------------------------------------------------
    // Existence checks
    // --------------------------------------------------------

    @Test
    public void existsByEmailIgnoreCase_IsCaseInsensitive() {
        assertTrue(userRepository.existsByEmailIgnoreCase("Agent.One@Kemper.com"));
        assertFalse(userRepository.existsByEmailIgnoreCase("nobody@kemper.com"));
    }

    @Test
    public void existsByAgentCode_ReflectsStoredCodes() {
        assertTrue(userRepository.existsByAgentCode("AG-9001"));
        assertFalse(userRepository.existsByAgentCode("AG-0000"));
    }

    // --------------------------------------------------------
    // updateLastLogin
    // --------------------------------------------------------

    @Test
    public void updateLastLogin_PersistsTimestampForTargetUserOnly() {
        LocalDateTime loginTime = LocalDateTime.of(2024, 3, 9, 8, 30);

        userRepository.updateLastLogin(agent.getId(), loginTime);
        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findById(agent.getId()).orElseThrow(AssertionError::new);
        assertEquals(loginTime, reloaded.getLastLogin());

        User untouched = userRepository.findByEmailIgnoreCase("agent.two@kemper.com")
            .orElseThrow(AssertionError::new);
        assertEquals(null, untouched.getLastLogin());
    }

    @Test
    public void updateLastLogin_WithUnknownId_UpdatesNothing() {
        userRepository.updateLastLogin(-1L, LocalDateTime.of(2024, 3, 9, 8, 30));
        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findById(agent.getId()).orElseThrow(AssertionError::new);
        assertEquals(null, reloaded.getLastLogin());
    }

    private User buildUser(String email, User.Role role, String agentCode, boolean active) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash("$2a$10$hashedpassword");
        user.setFirstName("Test");
        user.setLastName(email.substring(0, email.indexOf('@')));
        user.setRole(role);
        user.setAgentCode(agentCode);
        user.setActive(active);
        return user;
    }
}
