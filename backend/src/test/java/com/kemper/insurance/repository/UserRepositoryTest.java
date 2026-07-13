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
import java.time.LocalDateTime;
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
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User agent;

    @Before
    public void setUp() {
        agent = saveUser(
            "Agent@Test.com", "AG-1001", "Amy", "Agent", User.Role.AGENT, true);
        saveUser(
            "customer@test.com", null, "Cara", "Customer", User.Role.CUSTOMER, true);
        saveUser(
            "admin@test.com", null, "Zed", "Admin", User.Role.ADMIN, true);
        saveUser(
            "disabled@test.com", "AG-1002", "Dan", "Disabled", User.Role.AGENT, false);
    }

    @Test
    public void findByEmailIgnoreCase_IsCaseInsensitive() {
        assertEquals(agent.getId(),
            userRepository.findByEmailIgnoreCase("agent@test.com").get().getId());
        assertFalse(userRepository.findByEmailIgnoreCase("missing@test.com").isPresent());
    }

    @Test
    public void findByAgentCode_ReturnsMatchingUser() {
        assertEquals(agent.getId(), userRepository.findByAgentCode("AG-1001").get().getId());
        assertFalse(userRepository.findByAgentCode("AG-9999").isPresent());
    }

    @Test
    public void roleQueries_FilterActiveState() {
        assertEquals(2, userRepository.findByRole(User.Role.AGENT).size());

        List<User> activeAgents = userRepository.findByRoleAndActiveTrue(User.Role.AGENT);
        assertEquals(1, activeAgents.size());
        assertEquals(agent.getId(), activeAgents.get(0).getId());
    }

    @Test
    public void existsQueries_ReportDuplicates() {
        assertTrue(userRepository.existsByEmailIgnoreCase("AGENT@TEST.COM"));
        assertFalse(userRepository.existsByEmailIgnoreCase("new@test.com"));
        assertTrue(userRepository.existsByAgentCode("AG-1001"));
        assertFalse(userRepository.existsByAgentCode("AG-9999"));
    }

    @Test
    public void findByActiveTrue_ExcludesDisabledUsers() {
        List<User> activeUsers = userRepository.findByActiveTrue();

        assertEquals(3, activeUsers.size());
        assertTrue(activeUsers.stream().allMatch(User::isActive));
    }

    @Test
    public void findAllNonAdminActiveUsers_ExcludesAdminsAndSortsByName() {
        List<User> users = userRepository.findAllNonAdminActiveUsers();

        assertEquals(2, users.size());
        assertEquals("Agent", users.get(0).getLastName());
        assertEquals("Customer", users.get(1).getLastName());
        assertTrue(users.stream().noneMatch(user -> user.getRole() == User.Role.ADMIN));
    }

    @Test
    public void updateLastLogin_UpdatesOnlyRequestedUser() {
        LocalDateTime loginTime = LocalDateTime.of(2026, 7, 13, 12, 30);

        userRepository.updateLastLogin(agent.getId(), loginTime);
        entityManager.flush();
        entityManager.clear();

        assertEquals(loginTime, userRepository.findById(agent.getId()).get().getLastLogin());
    }

    private User saveUser(String email, String agentCode, String firstName, String lastName,
                          User.Role role, boolean active) {
        User user = new User();
        user.setEmail(email);
        user.setAgentCode(agentCode);
        user.setPasswordHash("hashed-password");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setActive(active);
        return userRepository.save(user);
    }
}
