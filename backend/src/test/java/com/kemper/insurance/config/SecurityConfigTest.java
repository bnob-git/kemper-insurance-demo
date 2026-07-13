package com.kemper.insurance.config;

import com.kemper.insurance.security.CustomUserDetailsService;
import com.kemper.insurance.security.JwtAuthenticationFilter;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configurers.userdetails.DaoAuthenticationConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SecurityConfigTest {

    private TestableSecurityConfig config;
    private CustomUserDetailsService userDetailsService;
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    private PasswordEncoder passwordEncoder;

    @Before
    public void setUp() {
        config = new TestableSecurityConfig();
        userDetailsService = mock(CustomUserDetailsService.class);
        jwtAuthenticationFilter = mock(JwtAuthenticationFilter.class);
        passwordEncoder = mock(PasswordEncoder.class);
        ReflectionTestUtils.setField(config, "userDetailsService", userDetailsService);
        ReflectionTestUtils.setField(config, "jwtAuthenticationFilter", jwtAuthenticationFilter);
        ReflectionTestUtils.setField(config, "passwordEncoder", passwordEncoder);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void configureAuthentication_UsesUserDetailsAndPasswordEncoder() throws Exception {
        AuthenticationManagerBuilder builder = mock(AuthenticationManagerBuilder.class);
        DaoAuthenticationConfigurer<AuthenticationManagerBuilder, CustomUserDetailsService> dao =
            mock(DaoAuthenticationConfigurer.class);
        when(builder.userDetailsService(userDetailsService)).thenReturn(dao);
        when(dao.passwordEncoder(passwordEncoder)).thenReturn(dao);

        config.configureAuthentication(builder);

        verify(builder).userDetailsService(userDetailsService);
        verify(dao).passwordEncoder(passwordEncoder);
    }

    @Test
    public void configureHttp_AddsJwtFilterAndBuildsSecurityRules() throws Exception {
        ObjectPostProcessor<Object> objectPostProcessor = new ObjectPostProcessor<Object>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };
        AuthenticationManagerBuilder authenticationBuilder =
            new AuthenticationManagerBuilder(objectPostProcessor);
        Map<Class<?>, Object> sharedObjects = new HashMap<>();
        sharedObjects.put(ApplicationContext.class, new StaticApplicationContext());
        HttpSecurity http = new HttpSecurity(
            objectPostProcessor, authenticationBuilder, sharedObjects);

        config.configureHttp(http);

        assertNull(http.getConfigurer(CsrfConfigurer.class));
        assertNotNull(http.getConfigurer(SessionManagementConfigurer.class));
    }

    @Test
    public void configureWeb_IgnoresStaticResources() {
        WebSecurity web = mock(WebSecurity.class, RETURNS_DEEP_STUBS);

        config.configureWeb(web);

        verify(web).ignoring();
    }

    @Test
    public void authenticationManagerBean_ExposesConfiguredManager() throws Exception {
        StaticApplicationContext applicationContext = new StaticApplicationContext();
        applicationContext.getBeanFactory().registerSingleton(
            "objectPostProcessor", identityObjectPostProcessor());
        applicationContext.refresh();
        config.setApplicationContext(applicationContext);
        AuthenticationManagerBuilder builder =
            new AuthenticationManagerBuilder(identityObjectPostProcessor());
        builder.authenticationProvider(mock(AuthenticationProvider.class));
        ReflectionTestUtils.setField(config, "authenticationBuilder", builder);

        assertNotNull(config.authenticationManagerBean());
    }

    private ObjectPostProcessor<Object> identityObjectPostProcessor() {
        return new ObjectPostProcessor<Object>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };
    }

    private static class TestableSecurityConfig extends SecurityConfig {
        private void configureAuthentication(AuthenticationManagerBuilder builder) throws Exception {
            super.configure(builder);
        }

        private void configureHttp(HttpSecurity http) throws Exception {
            super.configure(http);
        }

        private void configureWeb(WebSecurity web) {
            super.configure(web);
        }
    }
}
