package com.kemper.insurance.config;

import org.apache.tomcat.jdbc.pool.DataSource;
import org.junit.Before;
import org.junit.Test;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;

import javax.persistence.EntityManagerFactory;
import java.util.Map;
import java.util.Properties;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class DatabaseConfigTest {

    private DatabaseConfig config;

    @Before
    public void setUp() {
        config = new DatabaseConfig();
        ReflectionTestUtils.setField(config, "dbUrl", "jdbc:h2:mem:config-test");
        ReflectionTestUtils.setField(config, "dbDriver", "org.h2.Driver");
        ReflectionTestUtils.setField(config, "dbUsername", "sa");
        ReflectionTestUtils.setField(config, "dbPassword", "");
        ReflectionTestUtils.setField(config, "hibernateDialect", "org.hibernate.dialect.H2Dialect");
        ReflectionTestUtils.setField(config, "hibernateHbm2ddlAuto", "create-drop");
        ReflectionTestUtils.setField(config, "hibernateShowSql", "false");
    }

    @Test
    public void dataSource_AppliesConnectionAndPoolSettings() {
        DataSource dataSource = config.dataSource();

        assertEquals("org.h2.Driver", dataSource.getDriverClassName());
        assertEquals("jdbc:h2:mem:config-test", dataSource.getUrl());
        assertEquals("sa", dataSource.getUsername());
        assertEquals(5, dataSource.getInitialSize());
        assertEquals(20, dataSource.getMaxActive());
        assertEquals(10, dataSource.getMaxIdle());
        assertEquals(5, dataSource.getMinIdle());
        assertEquals(10000, dataSource.getMaxWait());
        assertTrue(dataSource.isTestWhileIdle());
        assertTrue(dataSource.isRemoveAbandoned());
    }

    @Test
    public void entityManagerFactory_AppliesHibernateProperties() {
        LocalContainerEntityManagerFactoryBean factory = config.entityManagerFactory();
        @SuppressWarnings("unchecked")
        Map<String, Object> properties =
            (Map<String, Object>) ReflectionTestUtils.getField(factory, "jpaPropertyMap");

        assertNotNull(factory.getDataSource());
        assertNotNull(properties);
        assertEquals("org.hibernate.dialect.H2Dialect", properties.get("hibernate.dialect"));
        assertEquals("create-drop", properties.get("hibernate.hbm2ddl.auto"));
        assertEquals("false", properties.get("hibernate.show_sql"));
        assertEquals("20", properties.get("hibernate.jdbc.batch_size"));
        assertFalse(Boolean.parseBoolean(
            properties.get("hibernate.cache.use_second_level_cache").toString()));
    }

    @Test
    public void transactionManager_UsesProvidedEntityManagerFactory() {
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);

        PlatformTransactionManager transactionManager =
            config.transactionManager(entityManagerFactory);

        assertNotNull(transactionManager);
        assertEquals(entityManagerFactory,
            ReflectionTestUtils.getField(transactionManager, "entityManagerFactory"));
    }
}
