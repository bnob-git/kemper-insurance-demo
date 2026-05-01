package com.kemper.insurance;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

/**
 * Legacy application entry point.
 *
 * NOTE: This class is NOT the application bootstrap for WAR deployment.
 * The real entry point for a WAR is:
 *   - {@link com.kemper.insurance.config.WebAppInitializer} (programmatic Servlet 3.0 initializer)
 *   - OR src/main/webapp/WEB-INF/web.xml (legacy XML descriptor)
 *
 * This main() method exists only for documentation and local integration test runs
 * (e.g., with a programmatically-started embedded Tomcat during testing).
 *
 * LEGACY: Compare to Spring Boot where a single class does everything:
 * <pre>
 *   {@code @SpringBootApplication}
 *   public class KemperInsuranceApplication {
 *       public static void main(String[] args) {
 *           SpringApplication.run(KemperInsuranceApplication.class, args);
 *       }
 *   }
 * </pre>
 *
 * That's it. No WebAppInitializer. No web.xml. No DispatcherServlet registration.
 * No DataSource bean. No EntityManagerFactory bean. No TransactionManager bean.
 * No message converter setup. No CORS config boilerplate. No SecurityConfig extends
 * WebSecurityConfigurerAdapter. All of those are replaced by auto-configuration.
 *
 * Migration checklist summary:
 * 1. Replace pom.xml dependencies with Spring Boot starters.
 * 2. Add @SpringBootApplication, replace this file with a one-liner main class.
 * 3. Delete WebAppInitializer.java and web.xml.
 * 4. Delete DatabaseConfig.java — move settings to application.properties.
 * 5. Delete AppConfig.java ObjectMapper bean (auto-configured).
 * 6. Delete AppConfig.java mailSender bean — use spring.mail.* properties.
 * 7. Rewrite SecurityConfig to use SecurityFilterChain @Bean (remove extends WebSecurityConfigurerAdapter).
 * 8. Replace @EnableGlobalMethodSecurity with @EnableMethodSecurity.
 * 9. Update all javax.* imports → jakarta.* (entities, validation, servlet).
 * 10. Update Log4j 1.x → SLF4J/Logback (remove log4j.properties, add logback-spring.xml).
 * 11. Update jjwt 0.9.x → 0.11+ (API changed).
 * 12. Switch JUnit 4 → JUnit 5 (Jupiter) in tests.
 * 13. Change <packaging>war</packaging> → jar.
 * 14. Add spring-boot-maven-plugin; remove tomcat7-maven-plugin, maven-war-plugin.
 */
public class KemperInsuranceApp {

    private static final Logger logger = Logger.getLogger(KemperInsuranceApp.class);

    public static void main(String[] args) {
        // Initialise Log4j from classpath
        PropertyConfigurator.configure(
            KemperInsuranceApp.class.getClassLoader().getResource("log4j.properties")
        );

        logger.info("=============================================================");
        logger.info("  Kemper Insurance Legacy Spring MVC Application");
        logger.info("  Spring Framework 5.3.x | Java 11 | Log4j 1.x");
        logger.info("=============================================================");
        logger.info("  This is a WAR application. Deploy to an external Tomcat.");
        logger.info("  Or run: mvn tomcat7:run");
        logger.info("=============================================================");

        // For WAR deployment: nothing to do here.
        // The Servlet container calls WebAppInitializer automatically.
        logger.warn("Standalone main() invoked — application must be deployed as WAR to Tomcat.");
    }
}
