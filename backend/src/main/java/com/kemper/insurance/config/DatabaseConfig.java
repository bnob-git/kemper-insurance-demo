package com.kemper.insurance.config;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import java.util.Properties;

/**
 * LEGACY: Manual DataSource, EntityManagerFactory, and TransactionManager configuration.
 *
 * This is the single most verbose Spring MVC pain point — all of this is eliminated
 * by Spring Boot's auto-configuration with just a few application.properties entries:
 *
 *   spring.datasource.url=...
 *   spring.datasource.driver-class-name=...
 *   spring.jpa.hibernate.ddl-auto=...
 *
 * Migration checklist:
 *   1. Remove this entire class.
 *   2. Add spring-boot-starter-data-jpa to pom.xml.
 *   3. Move datasource props to application.properties.
 *   4. Spring Boot 3.x auto-configures HikariCP (not Tomcat JDBC pool).
 *   5. Change javax.persistence → jakarta.persistence throughout.
 */
@Configuration
@PropertySource("classpath:application.properties")
@EnableTransactionManagement
@EnableJpaRepositories(
    basePackages = "com.kemper.insurance.repository",
    entityManagerFactoryRef = "entityManagerFactory",
    transactionManagerRef = "transactionManager"
)
public class DatabaseConfig {

    // --------------------------------------------------------
    // LEGACY: @Value field injection — anti-pattern.
    // Properties could also be hardcoded (even worse). Both seen in legacy codebases.
    // Migration: Spring Boot @ConfigurationProperties or auto-wired environment.
    // --------------------------------------------------------

    @Value("${db.url}")
    private String dbUrl;

    @Value("${db.driver}")
    private String dbDriver;

    @Value("${db.username}")
    private String dbUsername;

    @Value("${db.password}")
    private String dbPassword;

    // LEGACY: Hibernate settings read from properties so tests can override them via @TestPropertySource.
    // Still anti-pattern: ideally use @ConfigurationProperties rather than individual @Value fields.
    @Value("${hibernate.dialect:org.hibernate.dialect.H2Dialect}")
    private String hibernateDialect;

    @Value("${hibernate.hbm2ddl.auto:none}")
    private String hibernateHbm2ddlAuto;

    @Value("${hibernate.show_sql:true}")
    private String hibernateShowSql;

    // LEGACY: Hardcoded pool sizing values — not read from properties.
    // Migration: Externalise to application.properties / @ConfigurationProperties.
    private static final int POOL_INITIAL_SIZE     = 5;
    private static final int POOL_MAX_ACTIVE        = 20;
    private static final int POOL_MAX_IDLE           = 10;
    private static final int POOL_MIN_IDLE           = 5;
    private static final int POOL_MAX_WAIT_MILLIS    = 10000;

    /**
     * LEGACY: Manual Tomcat JDBC DataSource configuration.
     * Spring Boot 3.x auto-configures HikariCP — no DataSource bean needed.
     */
    @Bean(name = "dataSource", destroyMethod = "close")
    public DataSource dataSource() {
        DataSource dataSource = new DataSource();
        dataSource.setDriverClassName(dbDriver);
        dataSource.setUrl(dbUrl);
        dataSource.setUsername(dbUsername);
        dataSource.setPassword(dbPassword);

        // Connection pool settings — manually tuned
        dataSource.setInitialSize(POOL_INITIAL_SIZE);
        dataSource.setMaxActive(POOL_MAX_ACTIVE);
        dataSource.setMaxIdle(POOL_MAX_IDLE);
        dataSource.setMinIdle(POOL_MIN_IDLE);
        dataSource.setMaxWait(POOL_MAX_WAIT_MILLIS);

        // LEGACY: Connection validation
        dataSource.setTestWhileIdle(true);
        dataSource.setValidationQuery("SELECT 1");
        dataSource.setValidationInterval(30000);
        dataSource.setTimeBetweenEvictionRunsMillis(30000);
        dataSource.setRemoveAbandoned(true);
        dataSource.setRemoveAbandonedTimeout(60);
        dataSource.setLogAbandoned(true);

        return dataSource;
    }

    /**
     * LEGACY: Manual LocalContainerEntityManagerFactoryBean setup.
     * Spring Boot auto-configures this from spring.jpa.* properties.
     */
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("com.kemper.insurance.model.entity");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        // LEGACY: Verbose vendor adapter setup
        vendorAdapter.setShowSql(true);
        vendorAdapter.setGenerateDdl(false); // DDL managed via schema.sql
        em.setJpaVendorAdapter(vendorAdapter);

        em.setJpaProperties(hibernateProperties());
        return em;
    }

    /**
     * LEGACY: Manual Hibernate properties via java.util.Properties.
     * Spring Boot reads these from spring.jpa.properties.hibernate.* in application.properties.
     */
    private Properties hibernateProperties() {
        Properties props = new Properties();

        // LEGACY: Dialect and DDL mode driven from @Value fields so tests can override via @TestPropertySource.
        props.setProperty("hibernate.dialect", hibernateDialect);
        props.setProperty("hibernate.hbm2ddl.auto", hibernateHbm2ddlAuto);
        props.setProperty("hibernate.show_sql", hibernateShowSql);
        props.setProperty("hibernate.format_sql", "true");
        props.setProperty("hibernate.use_sql_comments", "true");

        // Schema/data init scripts run by Spring JDBC
        props.setProperty("hibernate.temp.use_jdbc_metadata_defaults", "false");

        // Second-level cache disabled — legacy apps often skip this
        props.setProperty("hibernate.cache.use_second_level_cache", "false");
        props.setProperty("hibernate.cache.use_query_cache", "false");

        // LEGACY: These stats are handy during migration profiling
        props.setProperty("hibernate.generate_statistics", "false");

        // Batch size for bulk operations
        props.setProperty("hibernate.jdbc.batch_size", "20");
        props.setProperty("hibernate.order_inserts", "true");
        props.setProperty("hibernate.order_updates", "true");

        return props;
    }

    /**
     * LEGACY: Manual JpaTransactionManager registration.
     * Spring Boot auto-configures this — no bean definition required.
     */
    @Bean(name = "transactionManager")
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        JpaTransactionManager txManager = new JpaTransactionManager();
        txManager.setEntityManagerFactory(entityManagerFactory);
        return txManager;
    }
}
