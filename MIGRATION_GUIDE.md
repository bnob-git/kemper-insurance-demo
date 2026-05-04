# Kemper Insurance Portal - Migration Guide

> This guide provides a detailed, step-by-step roadmap for migrating the Kemper Insurance Portal from its legacy stack to the modern target architecture. Each part can be tackled independently or handed to **Devin AI** with the prompts provided.

---

## Table of Contents

- [Part 1: Frontend Migration - AngularJS 1.x to Angular 17+](#part-1-frontend-migration)
- [Part 2: Backend Migration - Spring MVC to Spring Boot 3.x](#part-2-backend-migration)
- [Part 3: Test Automation Migration - Selenium to Playwright](#part-3-test-automation-migration)
- [Appendix: Effort Estimation](#appendix-effort-estimation)

---

# Part 1: Frontend Migration - AngularJS 1.x to Angular 17+

## Migration Strategy Overview

There are two viable approaches for migrating an AngularJS application to Angular 17+:

### Option A: Hybrid Upgrade with ngUpgrade (Incremental)
Run AngularJS and Angular **side-by-side** in the same application. Migrate components one at a time while the app remains functional. Best for very large applications where a big-bang rewrite is too risky.

**Pros:** Low risk, incremental delivery, users see no disruption
**Cons:** Temporary complexity of running two frameworks, longer overall timeline

### Option B: Full Rewrite (Recommended for this codebase)
Build the Angular 17+ application fresh, reusing business logic patterns but not the AngularJS code directly. The Kemper Portal is a good candidate because:
- AngularJS codebase is relatively modular (~8 functional areas)
- Templates are straightforward (no complex custom directives)
- Services are thin wrappers around $http with no complex $q chains
- A full rewrite allows adopting Signals, standalone components, and modern patterns from day one

**Recommended approach for Kemper: Full Rewrite, module by module.**

---

## Step-by-Step Frontend Migration

### Step 1: Audit Current AngularJS Patterns

Before writing a single line of Angular code, catalog what exists:

#### 1.1 - Scope-based Controllers (Most Common Anti-Pattern)

```javascript
// LEGACY - frontend/app/components/policy/policy-list.controller.js
angular.module("kemperApp")
  .controller("PolicyListController", function($scope, $http, $rootScope) {
    $scope.policies = [];
    $scope.loading = false;
    $scope.errorMessage = "";

    $scope.loadPolicies = function() {
      $scope.loading = true;
      $http.get("/api/policies")
        .then(function(response) {
          $scope.policies = response.data;
          $scope.loading = false;
        })
        .catch(function(error) {
          $scope.errorMessage = "Failed to load policies";
          $scope.loading = false;
          $rootScope.$broadcast("globalError", error);  // ANTI-PATTERN
        });
    };

    $scope.loadPolicies();
  });
```

**Problems:**
- `$scope` creates hidden two-way data binding chains
- `$rootScope.$broadcast` creates invisible pub/sub dependencies across the app
- No type safety
- Nearly impossible to unit test without AngularJS test bed

#### 1.2 - jQuery DOM Manipulation Inside Controllers

```javascript
// ANTI-PATTERN - jQuery inside an AngularJS controller
$scope.highlightRow = function(policyId) {
  // Direct DOM manipulation bypasses Angular model
  $("#policy-row-" + policyId).addClass("highlighted");
  setTimeout(function() {
    $("#policy-row-" + policyId).removeClass("highlighted");
    $scope.$apply(); // Manual digest cycle trigger - fragile
  }, 2000);
};
```

#### 1.3 - UI-Router State Configuration

```javascript
// LEGACY - frontend/app/app.config.js
angular.module("kemperApp")
  .config(function($stateProvider, $urlRouterProvider) {
    $urlRouterProvider.otherwise("/dashboard");

    $stateProvider
      .state("dashboard", {
        url: "/dashboard",
        templateUrl: "app/components/dashboard/dashboard.html",
        controller: "DashboardController"
      })
      .state("policies", {
        url: "/policies",
        templateUrl: "app/components/policy/policy-list.html",
        controller: "PolicyListController"
      })
      .state("policy-detail", {
        url: "/policies/:id",
        templateUrl: "app/components/policy/policy-detail.html",
        controller: "PolicyDetailController",
        resolve: {
          policy: function($stateParams, PolicyService) {
            return PolicyService.getById($stateParams.id);
          }
        }
      });
  });
```

**Audit Checklist:**
- [ ] Count number of controllers using scope
- [ ] Count number of rootScope broadcast / on event pairs
- [ ] Identify all jQuery usages inside controllers/directives
- [ ] List all custom directives and their complexity
- [ ] Map all UI-Router states to understand navigation graph
- [ ] Identify all http calls and their corresponding REST endpoints

---

### Step 2: Set Up Angular 17+ Workspace

```bash
# Install Angular CLI
npm install -g @angular/cli@17

# Create new Angular workspace alongside existing app
cd kemper-insurance-demo
ng new frontend-angular --standalone --routing --style=scss --skip-git

cd frontend-angular
ng add @angular/material
```

**app.config.ts:**
```typescript
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';
import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideAnimations(),
  ],
};
```

---

### Step 3: Component Migration Strategy

Migrate one functional module at a time. Recommended order (lowest to highest risk):

```
1. Login / Auth pages          (isolated, no cross-module dependencies)
2. Dashboard                   (read-only display data)
3. Policy List                 (read list, filter, sort)
4. Policy Detail               (read single record + forms)
5. Claims List and Detail      (similar pattern to policies)
6. Quote Generation Form       (complex multi-step form)
7. Admin / User Management     (privileged, needs careful auth)
```

#### Migrating PolicyListController to PolicyListComponent

```typescript
// MODERN - policy-list.component.ts
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { PolicyService } from '../../../core/services/policy.service';
import { Policy } from '../../../core/models/policy.model';

@Component({
  selector: 'app-policy-list',
  standalone: true,
  imports: [CommonModule, RouterModule, MatTableModule, MatProgressSpinnerModule],
  templateUrl: './policy-list.component.html',
})
export class PolicyListComponent implements OnInit {
  // Signals replace $scope properties
  policies = signal<Policy[]>([]);
  loading = signal(false);
  errorMessage = signal('');

  displayedColumns = ['policyNumber', 'holderName', 'premium', 'status', 'actions'];

  // Computed signal replaces $scope.$watch
  activePoliciesCount = computed(() =>
    this.policies().filter(p => p.status === 'ACTIVE').length
  );

  constructor(private policyService: PolicyService) {}

  ngOnInit(): void {
    this.loadPolicies();
  }

  loadPolicies(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.policyService.getPolicies().subscribe({
      next: (policies) => {
        this.policies.set(policies);
        this.loading.set(false);
      },
      error: (err) => {
        this.errorMessage.set('Failed to load policies. Please try again.');
        this.loading.set(false);
        console.error('Policy load error:', err);
      },
    });
  }
}
```


---

### Step 4: Service Migration - $http to HttpClient

```javascript
// LEGACY - policy.service.js (AngularJS)
angular.module("kemperApp")
  .service("PolicyService", function($http, $q) {
    this.getPolicies = function() {
      return $http.get("/api/policies").then(function(response) {
        return response.data;
      });
    };
    this.getById = function(id) {
      return $http.get("/api/policies/" + id).then(function(r) { return r.data; });
    };
    this.createPolicy = function(data) {
      return $http.post("/api/policies", data).then(function(r) { return r.data; });
    };
  });
```

```typescript
// MODERN - policy.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Policy, CreatePolicyRequest } from '../models/policy.model';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/policies`;

  constructor(private http: HttpClient) {}

  getPolicies(): Observable<Policy[]> {
    return this.http.get<Policy[]>(this.apiUrl);
  }

  getPolicyById(id: number): Observable<Policy> {
    return this.http.get<Policy>(`${this.apiUrl}/${id}`);
  }

  createPolicy(request: CreatePolicyRequest): Observable<Policy> {
    return this.http.post<Policy>(this.apiUrl, request);
  }

  updatePolicy(id: number, request: Partial<Policy>): Observable<Policy> {
    return this.http.put<Policy>(`${this.apiUrl}/${id}`, request);
  }

  deletePolicy(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
```

---

### Step 5: Routing Migration - UI-Router to Angular Router

```typescript
// MODERN - app.routes.ts
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { policyResolver } from './features/policy/resolvers/policy.resolver';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component').then(m => m.LoginComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent),
  },
  {
    path: 'policies',
    canActivate: [authGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./features/policy/policy-list/policy-list.component')
            .then(m => m.PolicyListComponent),
      },
      {
        path: ':id',
        loadComponent: () =>
          import('./features/policy/policy-detail/policy-detail.component')
            .then(m => m.PolicyDetailComponent),
        resolve: { policy: policyResolver },
      },
    ],
  },
  {
    path: 'claims',
    canActivate: [authGuard],
    loadChildren: () =>
      import('./features/claims/claims.routes').then(m => m.claimsRoutes),
  },
  { path: '**', redirectTo: 'dashboard' },
];
```

**UI-Router State to Angular Route Mapping:**

| UI-Router State | Angular Route | Notes |
|---|---|---|
| `dashboard` | `/dashboard` | Direct equivalent |
| `policies` | `/policies` | Direct equivalent |
| `policy-detail` | `/policies/:id` | `$stateParams.id` becomes `ActivatedRoute.params` |
| `claims` | `/claims` | Direct equivalent |
| `quote` | `/quotes/new` | Add "new" sub-path for clarity |

---

### Step 6: Template Directive Migration

| AngularJS | Angular 17+ | Notes |
|---|---|---|
| `ng-if="condition"` | `@if (condition) {}` | New control flow syntax |
| `ng-repeat="item in items"` | `@for (item of items; track item.id) {}` | Must provide `track` |
| `ng-show="condition"` | `@if` or `[class.hidden]` | Use `@if` for real DOM removal |
| `ng-model="value"` | `[(ngModel)]` or reactive forms | Reactive forms preferred |
| `ng-click="fn()"` | `(click)="fn()"` | Direct event binding |
| `ng-class="{'cls': cond}"` | `[class.cls]="cond"` | Same concept |
| `ng-submit="fn()"` | `(ngSubmit)="fn()"` | On form element |
| `ng-disabled="cond"` | `[disabled]="cond"` | Attribute binding |
| `ui-sref="state.name"` | `[routerLink]="['/path']"` | Use path array |

---

### Step 7: State Management Considerations

For the Kemper Portal scale, **component-level Signals** are sufficient for most modules.

```typescript
// Signal-based state service (replaces $rootScope events)
@Injectable({ providedIn: 'root' })
export class AppStateService {
  private readonly _currentUser = signal<User | null>(null);
  readonly currentUser = this._currentUser.asReadonly();

  private readonly _globalNotification = signal<Notification | null>(null);
  readonly globalNotification = this._globalNotification.asReadonly();

  setUser(user: User): void {
    this._currentUser.set(user);
  }

  notify(message: string, type: 'success' | 'error' | 'info'): void {
    this._globalNotification.set({ message, type, id: Date.now() });
  }
}
```

---

### Step 8: Testing Strategy for Migrated Components

```typescript
// MODERN - policy-list.component.spec.ts
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { PolicyListComponent } from './policy-list.component';
import { PolicyService } from '../../../core/services/policy.service';

const mockPolicies = [
  { id: 1, policyNumber: 'KEM-001', holderName: 'Alice Smith', premium: 1200, status: 'ACTIVE' },
  { id: 2, policyNumber: 'KEM-002', holderName: 'Bob Jones', premium: 850, status: 'PENDING' },
];

describe('PolicyListComponent', () => {
  let component: PolicyListComponent;
  let fixture: ComponentFixture<PolicyListComponent>;
  let policyServiceSpy: jasmine.SpyObj<PolicyService>;

  beforeEach(async () => {
    policyServiceSpy = jasmine.createSpyObj('PolicyService', ['getPolicies']);

    await TestBed.configureTestingModule({
      imports: [PolicyListComponent],
      providers: [
        { provide: PolicyService, useValue: policyServiceSpy },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PolicyListComponent);
    component = fixture.componentInstance;
  });

  it('should load policies on init', () => {
    policyServiceSpy.getPolicies.and.returnValue(of(mockPolicies));
    fixture.detectChanges();

    expect(component.policies()).toHaveSize(mockPolicies.length);
    expect(component.loading()).toBeFalse();
    expect(component.activePoliciesCount()).toBe(1);
  });

  it('should show error message on load failure', () => {
    policyServiceSpy.getPolicies.and.returnValue(
      throwError(() => new Error('Network error'))
    );
    fixture.detectChanges();

    expect(component.errorMessage()).toContain('Failed to load');
    expect(component.loading()).toBeFalse();
  });
});
```

---

### Key Breaking Changes and Common Pitfalls

| Pitfall | Description | Resolution |
|---|---|---|
| **Scope mental model** | Devs treat class properties like `$scope` | Use `signal()` for reactive state |
| **rootScope events** | Global event bus does not exist in Angular | Use shared Injectable services with Signals |
| **watch equivalents** | `$scope.$watch` used for side effects | Use `effect()` for Signals or `ngOnChanges` |
| **Digest cycle** | Code called `$scope.$apply()` manually | Not needed - Angular CD is automatic |
| **jQuery mixing** | jQuery DOM manipulation breaks Angular rendering | Remove all jQuery; use Angular bindings |
| **track in @for** | Forgetting `track` causes full re-renders | Always provide `track item.id` |
| **Module imports** | Standalone components need explicit imports array | Every dependency must be in imports[] |
| **Subscription leaks** | Forgetting to unsubscribe from Observables | Use async pipe or takeUntilDestroyed() |

---

### Estimated Effort by Module (Frontend)

| Module | Complexity | AngularJS LOC | Manual Effort | With Devin |
|---|---|---|---|---|
| Login / Auth | Low | ~300 | 1 day | 2 hours |
| Dashboard | Low | ~450 | 1 day | 2 hours |
| Policy List | Medium | ~800 | 2 days | 4 hours |
| Policy Detail | High | ~1,200 | 3 days | 6 hours |
| Claims List | Medium | ~700 | 2 days | 3 hours |
| Claims Detail | High | ~1,100 | 3 days | 5 hours |
| Quote Generator | High | ~1,500 | 4 days | 8 hours |
| Admin/Users | Medium | ~600 | 2 days | 3 hours |
| **Total** | - | **~6,650** | **~18 days** | **~3 days** |



---

# Part 2: Backend Migration - Spring MVC to Spring Boot 3.x

## Migration Strategy Overview

The backend migration is primarily a **configuration modernization** effort. Business logic in `@Service` classes, JPA entities, and REST API contracts remain largely unchanged. What changes:

1. **How the app starts** - web.xml + WebAppInitializer becomes executable JAR with embedded Tomcat
2. **How infrastructure is configured** - XML/@Configuration @Bean methods become application.yml
3. **The Java namespace** - javax.* becomes jakarta.* (Spring Boot 3 requires Jakarta EE 9+)
4. **Logging** - Log4j 1.x becomes SLF4J + Logback
5. **Tests** - JUnit 4 becomes JUnit 5

---

## Step-by-Step Backend Migration

### Step 1: Replace web.xml + WebAppInitializer with Spring Boot Starter

```java
// LEGACY - WebAppInitializer.java
public class WebAppInitializer implements WebApplicationInitializer {
    @Override
    public void onStartup(ServletContext servletContext) {
        AnnotationConfigWebApplicationContext context =
            new AnnotationConfigWebApplicationContext();
        context.register(AppConfig.class, SecurityConfig.class, DatabaseConfig.class);
        servletContext.addListener(new ContextLoaderListener(context));
        DispatcherServlet servlet = new DispatcherServlet(context);
        ServletRegistration.Dynamic registration =
            servletContext.addServlet("dispatcher", servlet);
        registration.setLoadOnStartup(1);
        registration.addMapping("/");
    }
}
```

```xml
<!-- MODERN - pom.xml (Spring Boot 3 executable JAR) -->
<packaging>jar</packaging>
<parent>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-parent</artifactId>
  <version>3.2.3</version>
</parent>

<dependencies>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
  </dependency>
  <dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
  </dependency>
  <dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
  </dependency>
</dependencies>
```

```java
// MODERN - KemperInsuranceApplication.java (entire bootstrap in 6 lines)
@SpringBootApplication
public class KemperInsuranceApplication {
    public static void main(String[] args) {
        SpringApplication.run(KemperInsuranceApplication.class, args);
    }
}
```

**What was eliminated:** web.xml, WebAppInitializer.java, AppConfig.java, explicit DispatcherServlet registration

---

### Step 2: Replace Manual DataSource Config with spring.datasource.*

```java
// LEGACY - DatabaseConfig.java (30+ lines of boilerplate)
@Configuration
@EnableTransactionManagement
public class DatabaseConfig {

    @Bean
    public DataSource dataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl("jdbc:h2:mem:kemperdb;DB_CLOSE_DELAY=-1");
        ds.setUsername("sa");
        ds.setPassword("");
        ds.setMaximumPoolSize(10);
        ds.setConnectionTimeout(30000);
        return ds;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
```

```yaml
# MODERN - application.yml (replaces DatabaseConfig.java entirely)
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/kemper_insurance
    username: ${DB_USERNAME:kemper_user}
    password: ${DB_PASSWORD:kemper_pass}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 10
      connection-timeout: 30000
      pool-name: KemperHikariPool
```

---

### Step 3: Replace Manual EntityManagerFactory with spring.jpa.*

```java
// LEGACY - in DatabaseConfig.java (another 25 lines)
@Bean
public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
    LocalContainerEntityManagerFactoryBean em =
        new LocalContainerEntityManagerFactoryBean();
    em.setDataSource(dataSource);
    em.setPackagesToScan("com.kemper.insurance.model");
    HibernateJpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
    em.setJpaVendorAdapter(adapter);
    Properties props = new Properties();
    props.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
    props.setProperty("hibernate.hbm2ddl.auto", "create-drop");
    props.setProperty("hibernate.show_sql", "true");
    em.setJpaProperties(props);
    return em;
}
```

```yaml
# MODERN - application.yml (JPA auto-configured)
spring:
  jpa:
    hibernate:
      ddl-auto: validate     # Flyway handles schema migrations
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
    open-in-view: false      # Disable OSIV anti-pattern
  flyway:
    enabled: true
    locations: classpath:db/migration
```

---

### Step 4: Replace Log4j 1.x with SLF4J + Logback

```properties
# LEGACY - log4j.properties (CVE-affected)
log4j.rootLogger=INFO, stdout, file
log4j.appender.stdout=org.apache.log4j.ConsoleAppender
log4j.appender.stdout.layout=org.apache.log4j.PatternLayout
log4j.appender.stdout.layout.ConversionPattern=%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n
log4j.appender.file=org.apache.log4j.RollingFileAppender
log4j.appender.file.File=logs/kemper-insurance.log
log4j.appender.file.MaxFileSize=10MB
```

```java
// LEGACY - Log4j 1.x usage (CVE + string concat anti-pattern)
import org.apache.log4j.Logger;
public class PolicyService {
    private static final Logger logger = Logger.getLogger(PolicyService.class);
    // String concat evaluated even when logging is OFF
    logger.info("Creating policy for customer: " + customerId);
}

// MODERN - SLF4J with parameterized logging
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PolicyService {
    private static final Logger log = LoggerFactory.getLogger(PolicyService.class);
    // Parameterized - lazy evaluation, zero overhead when INFO is off
    log.info("Creating policy for customerId={}", request.getCustomerId());
}
```

```yaml
# MODERN - logging config in application.yml (replaces log4j.properties)
logging:
  level:
    root: INFO
    com.kemper.insurance: DEBUG
    org.hibernate.SQL: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/kemper-insurance.log
```

Remove from pom.xml: the log4j:log4j:1.2.17 dependency

---

### Step 5: Upgrade JUnit 4 to JUnit 5

```java
// LEGACY - JUnit 4
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class PolicyServiceTest {
    @Before
    public void setUp() { }

    @Test
    public void testCreatePolicy_Success() {
        assertEquals("ACTIVE", result.getStatus());
        assertNotNull(result.getId());
    }
}

// MODERN - JUnit 5 (Jupiter)
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PolicyService Unit Tests")
class PolicyServiceTest {
    @BeforeEach
    void setUp() { }

    @Test
    @DisplayName("Should create policy with ACTIVE status")
    void createPolicy_Success() {
        assertThat(result.getStatus()).isEqualTo(PolicyStatus.ACTIVE);
        assertThat(result.getId()).isNotNull();
    }
}
```

**JUnit 4 to JUnit 5 Quick Reference:**

| JUnit 4 | JUnit 5 | Notes |
|---|---|---|
| @RunWith(MockitoJUnitRunner.class) | @ExtendWith(MockitoExtension.class) | - |
| @Before | @BeforeEach | - |
| @After | @AfterEach | - |
| @BeforeClass | @BeforeAll | Method must be static |
| @AfterClass | @AfterAll | Method must be static |
| @Ignore | @Disabled | - |
| @Test(expected=Ex.class) | assertThrows(Ex.class, () -> ...) | - |
| Assert.assertEquals | AssertJ assertThat().isEqualTo() | Prefer AssertJ |
| @RunWith(SpringJUnit4ClassRunner.class) | @SpringBootTest | - |

---

### Step 6: Migrate Spring Security 5 to Spring Security 6

```java
// LEGACY - Spring Security 5 (WebSecurityConfigurerAdapter REMOVED in Security 6)
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            .and()
            .formLogin()
                .loginPage("/login").permitAll()
            .and()
            .logout().permitAll();
    }
}

// MODERN - Spring Security 6 (SecurityFilterChain bean, lambda DSL, JWT stateless)
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/policies/**")
                    .hasAnyRole("AGENT", "UNDERWRITER", "ADMIN")
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Key Spring Security 5 to 6 Breaking Changes:**
- WebSecurityConfigurerAdapter - **removed** (deprecated in 5.7). Must use SecurityFilterChain bean.
- antMatchers() - **removed**. Use requestMatchers().
- authorizeRequests() - **deprecated**. Use authorizeHttpRequests().
- All DSL methods now require lambda configuration style.

---

### Step 7: Replace applicationContext.xml with application.yml

```xml
<!-- LEGACY - applicationContext.xml (representative excerpt) -->
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans" ...>
    <context:component-scan base-package="com.kemper.insurance"/>
    <context:property-placeholder location="classpath:application.properties"/>

    <bean id="dataSource" class="com.zaxxer.hikari.HikariDataSource">
        <property name="jdbcUrl" value="${db.url}"/>
        <property name="username" value="${db.username}"/>
        <property name="password" value="${db.password}"/>
    </bean>

    <bean id="entityManagerFactory" class="...LocalContainerEntityManagerFactoryBean">
        <!-- 20+ property lines -->
    </bean>

    <bean id="transactionManager" class="...JpaTransactionManager">
        <property name="entityManagerFactory" ref="entityManagerFactory"/>
    </bean>

    <tx:annotation-driven transaction-manager="transactionManager"/>
</beans>
```

```yaml
# MODERN - application.yml (complete replacement for applicationContext.xml)
spring:
  application:
    name: kemper-insurance-portal

  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:kemper_insurance}
    username: ${DB_USERNAME:kemper_user}
    password: ${DB_PASSWORD:kemper_pass}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5

  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    open-in-view: false

  flyway:
    enabled: true
    locations: classpath:db/migration

server:
  port: ${SERVER_PORT:8080}

logging:
  level:
    root: INFO
    com.kemper.insurance: DEBUG

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

---

### Step 8: Update to Java 17+ Features

```java
// LEGACY - Java 11 verbose DTO (40+ lines)
public class PolicyDto {
    private final String policyNumber;
    private final String holderName;
    private final BigDecimal premium;
    private final String status;
    // constructor + 4 getters + equals + hashCode + toString
}

// MODERN - Java 17+ Records (1 line replaces 40 lines)
public record PolicyDto(
    String policyNumber,
    String holderName,
    BigDecimal premium,
    PolicyStatus status
) {}

// Pattern matching instanceof (Java 16+)
if (entity instanceof PolicyEntity policy) {
    return new PolicyDto(policy.getPolicyNumber(), policy.getHolderName(),
                         policy.getPremium(), policy.getStatus());
}

// Text blocks for multi-line JPQL (Java 15+)
String jpql = """
    SELECT p FROM Policy p
    WHERE p.status = :status
    AND p.effectiveDate <= :date
    ORDER BY p.policyNumber
    """;

// Switch expressions - exhaustive, no fall-through (Java 14+)
String statusLabel = switch (policy.getStatus()) {
    case ACTIVE    -> "Active Policy";
    case PENDING   -> "Awaiting Approval";
    case EXPIRED   -> "Policy Expired";
    case CANCELLED -> "Policy Cancelled";
};
```

---

### Breaking Change: javax.* to jakarta.* Namespace

This is the **most pervasive breaking change** in Spring Boot 3. Spring Boot 3 requires Jakarta EE 9+, which renamed all javax.* packages to jakarta.*.

**Find all affected files:**
```bash
grep -r "import javax\." backend/src/main/java --include="*.java" | grep -v "javax.sql"
```

**Key replacements:**

| Old Import (javax.*) | New Import (jakarta.*) |
|---|---|
| javax.persistence.* | jakarta.persistence.* |
| javax.validation.* | jakarta.validation.* |
| javax.servlet.* | jakarta.servlet.* |
| javax.annotation.* | jakarta.annotation.* |
| javax.transaction.* | jakarta.transaction.* |

**Automated migration:**
```bash
find backend/src -name "*.java" -exec sed -i \
  -e 's/import javax\.persistence\./import jakarta.persistence./g' \
  -e 's/import javax\.validation\./import jakarta.validation./g' \
  -e 's/import javax\.servlet\./import jakarta.servlet./g' \
  -e 's/import javax\.annotation\./import jakarta.annotation./g' {} \;

# Verify - should compile cleanly
mvn compile -f backend/pom.xml
```

> **Devin Prompt:** "Scan the entire backend/src directory for all javax.* imports and replace them with the correct jakarta.* equivalents required by Spring Boot 3. After replacement, run mvn compile to verify all replacements are correct and fix any compilation errors."

---

### Database Migration Considerations

| Consideration | H2 Behavior | PostgreSQL Behavior | Action |
|---|---|---|---|
| Case sensitivity | Case-insensitive | Case-sensitive unless quoted | Use lowercase column names |
| Auto-increment | IDENTITY or AUTO_INCREMENT | SERIAL or GENERATED ALWAYS AS IDENTITY | Update @GeneratedValue strategy |
| String length | VARCHAR flexible | Enforce VARCHAR(n) limits | Define explicit lengths |
| Schema init | hbm2ddl.auto=create-drop | Use Flyway migrations | Create V1__initial_schema.sql |
| Date/Time types | Flexible | TIMESTAMP WITH TIME ZONE recommended | Use java.time.Instant |

---

### Backend Migration Effort Estimate

| Task | Manual Effort | With Devin |
|---|---|---|
| pom.xml to Spring Boot 3 parent | 0.5 days | 30 min |
| Remove web.xml / WebAppInitializer | 0.5 days | 30 min |
| application.yml (replace all XML config) | 1 day | 2 hours |
| javax to jakarta namespace migration | 1 day | 1 hour (automated) |
| Log4j to SLF4J/Logback replacement | 1 day | 2 hours |
| Spring Security 5 to 6 migration | 1.5 days | 3 hours |
| JUnit 4 to JUnit 5 migration | 1.5 days | 3 hours |
| Java 17 modernization (records, text blocks) | 2 days | 4 hours |
| Integration testing and validation | 1 day | 3 hours |
| **Total** | **~10 days** | **~1.5 days** |



---

# Part 3: Test Automation Migration - Selenium to Playwright

## Why Migrate from Selenium to Playwright?

| Capability | Selenium 4 (Java) | Playwright (TypeScript) |
|---|---|---|
| **Auto-wait** | Manual WebDriverWait everywhere | Built-in smart auto-waiting |
| **Network interception** | Complex proxy setup | Native page.route() |
| **Multiple browsers** | Separate drivers per browser | Single API: Chrome/Firefox/Safari/Edge |
| **Parallel execution** | TestNG + manual thread management | Native parallel workers |
| **Debugging** | External tools needed | Built-in trace viewer, screenshots on failure |
| **Flakiness** | High (timing issues, stale elements) | Low (retry-on-failure built in) |
| **Setup complexity** | WebDriverManager + driver binaries | npx playwright install - one command |
| **TypeScript support** | N/A (Java framework) | First-class TypeScript |
| **API testing** | Separate REST Assured library | request context built-in |
| **Reporting** | ExtentReports (manual 60+ LOC setup) | Built-in HTML + Allure integration |
| **CI sharding** | Complex TestNG XML config | playwright test --shard=1/4 |

---

## Step-by-Step Test Migration

### Step 1: Audit Existing Selenium Framework

```
test-automation/src/main/java/com/kemper/qa/
├── pages/
│   ├── BasePage.java              <- Driver init, common actions, wait utilities
│   ├── LoginPage.java             <- Login form interactions
│   ├── PolicyListPage.java        <- Policy table, search, pagination
│   ├── PolicyDetailPage.java      <- Policy form, tabs, save/submit actions
│   └── ClaimsPage.java            <- Claims table, status updates
├── utils/
│   ├── DriverManager.java         <- WebDriver lifecycle management
│   ├── DBUtil.java                <- JDBC validation against database
│   ├── ReportUtil.java            <- ExtentReports HTML generation
│   └── ALMClient.java             <- HP ALM REST integration
└── config/
    └── TestConfig.java            <- Properties file reader
```

**Audit Questions:**
- [ ] What utilities does BasePage.java provide? (scroll, wait, screenshot, etc.)
- [ ] How is DBUtil.java connected? (connection string format, query patterns)
- [ ] What does ALMClient.java use? (API endpoint, auth method, test result payload)
- [ ] Are there custom WebDriverWait wrappers to replicate?
- [ ] How many Page Object classes exist? How many step definition files?

---

### Step 2: Set Up Playwright Project (TypeScript)

```bash
mkdir test-automation-playwright && cd test-automation-playwright

npm init -y
npm install -D @playwright/test typescript ts-node @types/node
npx playwright install chromium firefox webkit
npm install -D allure-playwright pg dotenv @cucumber/cucumber @cucumber/html-formatter
```

**playwright.config.ts:**
```typescript
import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './src/tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 2 : 0,
  workers: process.env.CI ? 4 : 2,

  reporter: [
    ['html', { outputFolder: 'reports/playwright-html' }],
    ['allure-playwright', { outputFolder: 'reports/allure-results' }],
    ['list'],
  ],

  use: {
    baseURL: process.env.BASE_URL || 'http://localhost:9000',
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    video: 'on-first-retry',
  },

  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox',  use: { ...devices['Desktop Firefox'] } },
    { name: 'webkit',   use: { ...devices['Desktop Safari'] } },
  ],
});
```

---

### Step 3: Map Selenium Patterns to Playwright Equivalents

| Selenium (Java) | Playwright (TypeScript) | Notes |
|---|---|---|
| driver.findElement(By.id("x")) | page.locator('#x') | Lazy, composable |
| driver.findElement(By.xpath("//...")) | page.locator('xpath=//...') | Prefer CSS/role |
| element.click() | await locator.click() | Auto-waits for actionable |
| element.sendKeys("text") | await locator.fill('text') | Clears first by default |
| element.getText() | await locator.textContent() | - |
| element.isDisplayed() | await locator.isVisible() | - |
| WebDriverWait(driver, 10).until(...) | Built-in auto-wait | No manual waits needed |
| driver.navigate().to(url) | await page.goto(url) | - |
| driver.switchTo().frame(...) | frameLocator('iframe').locator(...) | - |
| new Select(el).selectByText(t) | await locator.selectOption({ label: t }) | - |
| driver.executeScript(...) | await page.evaluate(...) | - |
| driver.getScreenshotAs(FILE) | await page.screenshot({ path: '...' }) | Auto on failure |
| By.cssSelector(".class") | page.locator('.class') | - |
| By.role(...) | page.getByRole(...) | Preferred for accessibility |
| By.text("...") | page.getByText("...") | - |

---

### Step 4: Migrate Page Objects - Java POM to TypeScript Page Objects

```java
// LEGACY - PolicyListPage.java (Selenium Java, PageFactory pattern)
public class PolicyListPage extends BasePage {

    @FindBy(css = "table.policies-table tbody tr")
    private List<WebElement> policyRows;

    @FindBy(id = "policy-search-input")
    private WebElement searchInput;

    public PolicyListPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);  // Eagerly evaluates all @FindBy
    }

    public int getPolicyCount() {
        waitForElementVisible(policyRows.get(0));  // Custom wait from BasePage
        return policyRows.size();
    }

    public void searchForPolicy(String policyNumber) {
        searchInput.clear();
        searchInput.sendKeys(policyNumber);
        searchInput.sendKeys(Keys.ENTER);
        waitForAjax();  // Thread.sleep or FluentWait anti-pattern
    }

    public boolean isPolicyVisible(String policyNumber) {
        return policyRows.stream()
            .anyMatch(row ->
                row.findElement(By.cssSelector("td:first-child"))
                   .getText().equals(policyNumber));
    }
}
```

```typescript
// MODERN - PolicyListPage.ts (Playwright TypeScript)
import { Page, Locator, expect } from '@playwright/test';

export class PolicyListPage {
  readonly page: Page;

  // Locators are lazy - not evaluated until an action is called
  readonly policyRows: Locator;
  readonly searchInput: Locator;
  readonly nextPageButton: Locator;
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;
    this.policyRows = page.locator('table.policies-table tbody tr');
    this.searchInput = page.locator('#policy-search-input');
    this.nextPageButton = page.locator('.pagination .next');
    this.loadingSpinner = page.locator('[data-testid="loading-spinner"]');
  }

  async goto(): Promise<void> {
    await this.page.goto('/policies');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    // No Thread.sleep - Playwright waits for actual DOM state change
    await this.loadingSpinner.waitFor({ state: 'hidden' });
    await this.policyRows.first().waitFor({ state: 'visible' });
  }

  async getPolicyCount(): Promise<number> {
    await this.waitForPageLoad();
    return this.policyRows.count();
  }

  async searchForPolicy(policyNumber: string): Promise<void> {
    await this.searchInput.fill(policyNumber);  // fill() clears then types
    await this.searchInput.press('Enter');
    await this.waitForPageLoad();
  }

  async openPolicy(policyNumber: string): Promise<void> {
    const targetRow = this.policyRows.filter({
      has: this.page.locator('td:first-child', { hasText: policyNumber }),
    });
    await expect(targetRow).toBeVisible();
    await targetRow.click();
  }

  async isPolicyVisible(policyNumber: string): Promise<boolean> {
    const targetRow = this.policyRows.filter({
      has: this.page.locator('td:first-child', { hasText: policyNumber }),
    });
    return targetRow.isVisible();
  }

  async assertPolicyCount(expected: number): Promise<void> {
    await expect(this.policyRows).toHaveCount(expected);
  }

  async assertPolicyVisible(policyNumber: string): Promise<void> {
    const targetRow = this.policyRows.filter({
      has: this.page.locator('td:first-child', { hasText: policyNumber }),
    });
    await expect(targetRow).toBeVisible();
  }
}
```

---

### Step 5: Migrate Cucumber Step Definitions

```java
// LEGACY - PolicyStepDefs.java (Cucumber-Java + Selenium)
public class PolicyStepDefs {
    private WebDriver driver;
    private PolicyListPage policyListPage;

    @Before
    public void setUp() {
        driver = DriverManager.getDriver();
        policyListPage = new PolicyListPage(driver);
    }

    @Given("the agent is on the policy list page")
    public void theAgentIsOnPolicyListPage() {
        policyListPage.navigate();
        Assert.assertTrue(policyListPage.isLoaded());
    }

    @When("the agent searches for policy {string}")
    public void theAgentSearchesForPolicy(String policyNumber) {
        policyListPage.searchForPolicy(policyNumber);
    }

    @Then("policy {string} should be visible in the results")
    public void policyIsVisible(String policyNumber) {
        Assert.assertTrue(policyListPage.isPolicyVisible(policyNumber));
    }

    @After
    public void tearDown() {
        DriverManager.quitDriver();
    }
}
```

```typescript
// MODERN - policy.steps.ts (Cucumber.js + Playwright TypeScript)
import { Given, When, Then, Before, After } from '@cucumber/cucumber';
import { Browser, Page, chromium } from '@playwright/test';
import { PolicyListPage } from '../../pages/PolicyListPage';

let browser: Browser;
let page: Page;
let policyListPage: PolicyListPage;

Before(async function () {
  browser = await chromium.launch({ headless: !process.env.HEADED });
  const context = await browser.newContext({
    baseURL: process.env.BASE_URL || 'http://localhost:9000',
  });
  page = await context.newPage();
  policyListPage = new PolicyListPage(page);
});

Given('the agent is on the policy list page', async function () {
  await policyListPage.goto();
});

When('the agent searches for policy {string}', async function (policyNumber: string) {
  await policyListPage.searchForPolicy(policyNumber);
});

Then('policy {string} should be visible in the results', async function (policyNumber: string) {
  await policyListPage.assertPolicyVisible(policyNumber);
});

After(async function () {
  await browser.close();
});
```

---

### Step 6: Replace ExtentReports with Allure + Playwright HTML

```java
// LEGACY - ReportUtil.java (ExtentReports - 60+ line manual setup with ThreadLocal)
public class ReportUtil {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public static void initReport() {
        ExtentSparkReporter reporter =
            new ExtentSparkReporter("target/extent-reports/report.html");
        reporter.config().setTheme(Theme.DARK);
        reporter.config().setDocumentTitle("Kemper Insurance Test Report");
        extent = new ExtentReports();
        extent.attachReporter(reporter);
    }

    public static void createTest(String testName) {
        test.set(extent.createTest(testName));
    }

    public static void logPass(String message) {
        test.get().log(Status.PASS, message);
    }

    public static void logFail(String message, Throwable t) {
        test.get().log(Status.FAIL, message);
        test.get().fail(t);
    }

    public static void flushReport() { extent.flush(); }
}
```

```typescript
// MODERN - No manual report utility needed!
// Allure is configured once in playwright.config.ts.
// Screenshots, traces, and videos captured automatically on failure.

import { allure } from 'allure-playwright';
import { test } from '@playwright/test';
import { PolicyListPage } from '../pages/PolicyListPage';

test('Policy search returns correct results', async ({ page }) => {
  await allure.description('Verify searching by policy number returns the correct policy');
  await allure.tag('smoke', 'policy', 'search');
  await allure.severity('critical');
  await allure.owner('qa-team@kemper.com');

  const policyListPage = new PolicyListPage(page);

  await allure.step('Navigate to policy list', async () => {
    await policyListPage.goto();
  });

  await allure.step('Search for policy KEM-2024-001', async () => {
    await policyListPage.searchForPolicy('KEM-2024-001');
  });

  await allure.step('Verify exactly one result is displayed', async () => {
    await policyListPage.assertPolicyCount(1);
    await policyListPage.assertPolicyVisible('KEM-2024-001');
  });
});

// Generate and open Allure report:
// npx allure generate reports/allure-results -o reports/allure-report --clean
// npx allure open reports/allure-report
```

---

### Step 7: Replace DB Validation Patterns

```java
// LEGACY - DBUtil.java (JDBC in Java - manual connection management)
public class DBUtil {
    private static Connection connection;

    public static void initConnection() throws SQLException {
        connection = DriverManager.getConnection(
            System.getProperty("db.url"),
            System.getProperty("db.username"),
            System.getProperty("db.password")
        );
    }

    public static String getPolicyStatus(String policyNumber) throws SQLException {
        PreparedStatement stmt = connection.prepareStatement(
            "SELECT status FROM policies WHERE policy_number = ?"
        );
        stmt.setString(1, policyNumber);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) return rs.getString("status");
        throw new RuntimeException("Policy not found: " + policyNumber);
    }
}
```

```typescript
// MODERN - src/utils/db.util.ts (node-postgres with async/await)
import { Pool } from 'pg';

const pool = new Pool({
  host:     process.env.DB_HOST     || 'localhost',
  port:     parseInt(process.env.DB_PORT || '5432'),
  database: process.env.DB_NAME     || 'kemper_insurance',
  user:     process.env.DB_USERNAME || 'kemper_user',
  password: process.env.DB_PASSWORD || 'kemper_pass',
  max: 5,
  idleTimeoutMillis: 30000,
  connectionTimeoutMillis: 2000,
});

export async function getPolicyStatus(policyNumber: string): Promise<string> {
  const result = await pool.query<{ status: string }>(
    'SELECT status FROM policies WHERE policy_number = $1',
    [policyNumber]
  );
  if (result.rows.length === 0) {
    throw new Error(`Policy not found in DB: ${policyNumber}`);
  }
  return result.rows[0].status;
}

export async function cleanupTestPolicy(policyNumber: string): Promise<void> {
  await pool.query('DELETE FROM policies WHERE policy_number = $1', [policyNumber]);
}

export async function closeDatabasePool(): Promise<void> {
  await pool.end();
}
```

---

### Step 8: ALM Integration Replacement

```typescript
// MODERN - alm.reporter.ts (Custom Playwright reporter for HP ALM / Jira)
import type { Reporter, TestCase, TestResult } from '@playwright/test/reporter';
import axios from 'axios';

export class ALMReporter implements Reporter {
  private readonly almBaseUrl = process.env.ALM_BASE_URL;
  private readonly almToken   = process.env.ALM_API_TOKEN;

  async onTestEnd(test: TestCase, result: TestResult): Promise<void> {
    if (!this.almBaseUrl || !this.almToken) return;

    // Tag tests with @alm-id annotation to enable ALM sync
    const almTestId = test.annotations.find(a => a.type === 'alm-id')?.description;
    if (!almTestId) return;

    await axios.post(
      `${this.almBaseUrl}/rest/domains/DEFAULT/projects/KEMPER/test-instances`,
      {
        testId:   almTestId,
        status:   result.status === 'passed' ? 'Passed' : 'Failed',
        duration: result.duration,
        runDate:  new Date().toISOString(),
      },
      { headers: { Authorization: `Bearer ${this.almToken}` } }
    );
  }
}
```

---

### Test Automation Migration Effort Estimate

| Task | Manual Effort | With Devin |
|---|---|---|
| Framework setup (Playwright + Cucumber.js) | 1 day | 2 hours |
| Migrate page objects (5 classes) | 2 days | 4 hours |
| Migrate step definitions (3 files) | 1.5 days | 3 hours |
| Migrate DB validation utility | 0.5 days | 1 hour |
| Replace ExtentReports with Allure | 1 day | 1 hour |
| ALM reporter migration | 0.5 days | 1 hour |
| CI/CD configuration (GitHub Actions) | 1 day | 2 hours |
| Validation and parallel run tuning | 1.5 days | 2 hours |
| **Total** | **~9 days** | **~16 hours** |

---

### Migration Tracker

The Selenium → Playwright migration has landed in `test-automation-playwright/`.
The legacy Java suite at `test-automation/` is preserved for reference;
new test development should happen in the Playwright project.

| Component | Source (Java) | Target (TypeScript) | Status |
|---|---|---|---|
| Project scaffolding | `test-automation/pom.xml`, `testng.xml` | `test-automation-playwright/package.json`, `playwright.config.ts`, `tsconfig.json` | Complete |
| Environment config | `src/test/resources/config/*.properties` | `.env`, `.env.staging`, `.env.prod`, `.env.example` | Complete |
| Base page | `BasePage.java` | `src/pages/base.page.ts` | Complete |
| LoginPage | `LoginPage.java` | `src/pages/login.page.ts` | Complete |
| DashboardPage | `DashboardPage.java` | `src/pages/dashboard.page.ts` | Complete |
| PolicyListPage | `PolicyListPage.java` | `src/pages/policy-list.page.ts` | Complete |
| PolicyDetailPage | `PolicyDetailPage.java` | `src/pages/policy-detail.page.ts` | Complete |
| ClaimSubmitPage | `ClaimSubmitPage.java` | `src/pages/claim-submit.page.ts` | Complete |
| ClaimListPage | `ClaimListPage.java` | `src/pages/claim-list.page.ts` | Complete |
| ClaimDetailPage | `ClaimDetailPage.java` | `src/pages/claim-detail.page.ts` | Complete |
| NavigationBar | `NavigationBar.java` | `src/components/navigation-bar.ts` | Complete |
| CommonElements | `CommonElements.java` | `src/components/common-elements.ts` | Complete |
| Database util | `DatabaseUtils.java` | `src/utils/db.util.ts` | Complete |
| ALM reporter | `ALMIntegrationUtils.java` | `src/utils/alm.reporter.ts` | Complete |
| Date util | `DateUtils.java` | `src/utils/date.util.ts` | Complete |
| Test data factories | `PolicyTestData.java`, `ClaimTestData.java`, `UserTestData.java` | `src/utils/data.util.ts` + `src/models/*.model.ts` | Complete |
| Auth fixtures | `BaseTest.java` setUp | `src/fixtures/auth.fixture.ts` | Complete |
| Data fixtures | (new) | `src/fixtures/data.fixture.ts` | Complete |
| Login smoke tests | `LoginSmokeTest.java` | `src/tests/smoke/login.smoke.spec.ts` | Complete |
| Dashboard smoke tests | `DashboardSmokeTest.java` | `src/tests/smoke/dashboard.smoke.spec.ts` | Complete |
| Auth regression tests | `AuthRegressionTest.java` | `src/tests/regression/auth.regression.spec.ts` | Complete |
| Policy regression tests | `PolicyRegressionTest.java` | `src/tests/regression/policy.regression.spec.ts` | Complete |
| Claim regression tests | `ClaimRegressionTest.java` | `src/tests/regression/claim.regression.spec.ts` | Complete |
| Integration tests | `PolicyClaimIntegrationTest.java` | `src/tests/integration/policy-claim.integration.spec.ts` | Complete |
| Gherkin feature files | `src/test/resources/features/**` (7 files) | `src/features/**` (reused verbatim) | Complete |
| Login step definitions | `LoginSteps.java` | `src/step-definitions/login.steps.ts` | Complete |
| Policy step definitions | `PolicySteps.java` | `src/step-definitions/policy.steps.ts` | Complete |
| Claim step definitions | `ClaimSteps.java` | `src/step-definitions/claim.steps.ts` | Complete |
| Common step definitions | `CommonSteps.java` | `src/step-definitions/common.steps.ts` | Complete |
| Cucumber.js config | `cucumber.properties` | `cucumber.config.ts` + Cucumber `World` in `src/step-definitions/world.ts` | Complete |
| Reports | ExtentReports | Playwright HTML + Allure (configured in `playwright.config.ts`) | Complete |
| CI/CD | `Jenkinsfile` (Maven) | `.github/workflows/playwright.yml` (sharded) | Complete |
| npm scripts | n/a | `test`, `test:smoke`, `test:regression`, `test:integration`, `test:db`, `test:bdd`, `test:parallel`, `report`, `typecheck` | Complete |

#### Post-migration validation (per QA_STRATEGY.md §8.3)

| Step | Command | Status |
|---|---|---|
| 1. Smoke test | `npm run test:smoke` | Wired (runs in `smoke` GitHub Actions job) |
| 2. Full regression | `npm run test:regression` | Wired (sharded `regression` matrix job) |
| 3. DB validation | `npm run test:db` | Wired (`@db-validation` Playwright tag) |
| 4. ALM sync | `ALMReporter` POSTs runs to `/qcbin/rest/domains/${ALM_DOMAIN}/projects/${ALM_PROJECT}/test-runs` | Wired (dry-run when `ALM_API_TOKEN` is unset) |
| 5. Allure report | `npm run report` (generates from `reports/allure-results`) | Wired |
| 6. Parallel execution | `npm run test:parallel` (forces 4 workers) | Wired |
| 7. CI pipeline validation | GitHub Actions workflow `playwright.yml` | Wired |

The legacy Java framework is **frozen** — only the Playwright suite is the
source of truth for new tests.

---

# Appendix: Effort Estimation

### Full Migration Summary

| Workstream | Manual Effort | With Devin AI | Time Savings |
|---|---|---|---|
| Frontend (AngularJS to Angular 17+) | 18 dev-days | 3 dev-days | **83%** |
| Backend (Spring MVC to Spring Boot 3) | 10 dev-days | 1.5 dev-days | **85%** |
| Test Automation (Selenium to Playwright) | 9 dev-days | 2 dev-days | **78%** |
| **Total** | **37 dev-days** | **~6.5 dev-days** | **82%** |

> Estimates assume a 2-developer team for manual migration. Devin estimates assume 1 engineer reviewing and approving Devin's output. Actual savings may vary based on codebase complexity.

### Risk Matrix

| Risk | Likelihood | Impact | Mitigation |
|---|---|---|---|
| Business logic bugs during frontend rewrite | Medium | High | Feature-by-feature comparison testing with Devin |
| javax to jakarta missed imports | High | Medium | Automated find/replace + mvn compile verification |
| DB schema incompatibility (H2 to PostgreSQL) | Low | High | Run integration tests against PostgreSQL in CI |
| Test coverage gaps during Playwright migration | Medium | Medium | Maintain Selenium suite until Playwright reaches parity |
| Security misconfiguration in Security 6 migration | Low | High | Security-focused code review + penetration testing |

### Recommended Migration Sequence

```
Week 1-2:  Backend Phase 1 (Spring Boot conversion, javax->jakarta, Log4j removal)
Week 3-4:  Backend Phase 2 (Security 6, JUnit 5, Java 17 modernization)
Week 5-6:  Frontend Phase 1 (Auth, Dashboard, Policy List)
Week 7-9:  Frontend Phase 2 (Policy Detail, Claims, Quote Generator)
Week 10:   Frontend Phase 3 (Admin, final polish)
Week 11:   Test Migration Phase 1 (Framework setup, page objects)
Week 12:   Test Migration Phase 2 (Step defs, DB/ALM integration, CI setup)
```

With Devin AI, each 2-week human sprint above can be compressed to roughly 2-3 days of
Devin execution plus human review time, enabling a 12-week manual migration to complete
in approximately 3 weeks.
