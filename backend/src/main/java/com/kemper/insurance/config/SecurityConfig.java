package com.kemper.insurance.config;

import com.kemper.insurance.security.JwtAuthenticationFilter;
import com.kemper.insurance.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 5.x configuration.
 *
 * LEGACY: Extends WebSecurityConfigurerAdapter — the standard approach in Spring Security 5.x.
 *
 * Migration: WebSecurityConfigurerAdapter is REMOVED in Spring Security 6.x (Spring Boot 3.x).
 * Replace with component-based security using SecurityFilterChain @Bean and
 * WebSecurityCustomizer @Bean instead of override methods.
 *
 * Example migration:
 * <pre>
 *   // Spring Boot 3.x / Spring Security 6.x pattern:
 *   @Bean
 *   public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
 *       http.authorizeHttpRequests(auth -> auth
 *               .requestMatchers("/api/auth/**").permitAll()
 *               .anyRequest().authenticated())
 *           .sessionManagement(s -> s.sessionCreationPolicy(STATELESS))
 *           .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
 *       return http.build();
 *   }
 * </pre>
 *
 * LEGACY NOTE: @EnableGlobalMethodSecurity — replaced by @EnableMethodSecurity in Security 6.x.
 * LEGACY NOTE: Field @Autowired — should be constructor injection.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    // LEGACY: Field injection — anti-pattern for Spring Security configs.
    // Migration: Constructor injection.
    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * LEGACY: configure(AuthenticationManagerBuilder) override.
     * Migration: Declare an AuthenticationProvider or AuthenticationManager @Bean directly.
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder);
    }

    /**
     * LEGACY: configure(HttpSecurity) override.
     * Migration: SecurityFilterChain @Bean.
     *
     * Note the CSRF configuration — LEGACY apps sometimes disable CSRF entirely for REST APIs.
     * Spring Boot 3.x / Security 6.x defaults CSRF protection to cookie-based CSRF tokens
     * (CookieCsrfTokenRepository) for SPA compatibility.
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // LEGACY: Chained method style — Boot 3.x uses lambda DSL
            .csrf().disable()

            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()

            .authorizeRequests()
                // Public endpoints
                .antMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // H2 console access (dev only — never in production)
                .antMatchers("/h2-console/**").permitAll()
                // Actuator health (if added)
                .antMatchers("/actuator/health").permitAll()
                // All other API calls require authentication
                .antMatchers("/api/**").authenticated()
                // Admin-only endpoints
                .antMatchers("/api/users/**").hasAnyRole("ADMIN", "AGENT")
                .anyRequest().authenticated()
            .and()

            // Disable HTTP Basic — we use JWT
            .httpBasic().disable()

            // Disable form login — stateless REST API
            .formLogin().disable()

            // Add our JWT filter before the standard username/password filter
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)

            // Allow H2 console frames (dev only)
            .headers().frameOptions().sameOrigin();
    }

    /**
     * LEGACY: configure(WebSecurity) — ignore static resources.
     * Migration: Use WebSecurityCustomizer @Bean in Spring Boot 3.x.
     */
    @Override
    public void configure(WebSecurity web) {
        web.ignoring()
           .antMatchers("/static/**", "/favicon.ico", "/error");
    }

    /**
     * LEGACY: AuthenticationManager must be explicitly exposed as a @Bean
     * when you need to @Autowire it (e.g., in AuthService).
     *
     * Migration: In Spring Security 6.x, AuthenticationManager is available
     * as a bean when using SecurityFilterChain — no override needed.
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }
}
