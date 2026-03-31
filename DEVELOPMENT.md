# Development Guide

## Project Architecture Overview

```
JWT Auth Portal
├── Authentication Layer
│   ├── JWT Token Provider (Token generation & validation)
│   ├── Custom User Details Service (User loading)
│   ├── JWT Authentication Filter (Request validation)
│   └── Spring Security Configuration
│
├── Controller Layer
│   ├── AuthController (/auth/*)
│   │   └── login, register, validate
│   ├── AdminController (/admin/*)
│   │   └── add, delete, update, get employees
│   └── EmployeeController (/employee/*)
│       └── profile, view-all, by department, by id
│
├── Service Layer (Optional - could be extended)
│   ├── UserService
│   └── EmployeeService
│
├── Data Access Layer
│   ├── UserRepository
│   ├── EmployeeRepository
│   └── JPA/Hibernate
│
├── Domain Model
│   ├── User (Entity)
│   ├── Role (Enum)
│   ├── Employee (Entity)
│   └── DTOs
│
└── Configuration
    ├── SecurityConfig
    ├── application.properties
    └── pom.xml (Maven)
```

---

## Key Components

### 1. **JwtTokenProvider** 
**Location**: `security/JwtTokenProvider.java`

```java
// Main operations
public String generateToken(Authentication authentication) 
public String getUsernameFromToken(String token)
public String getRoleFromToken(String token)
public boolean validateToken(String token)
```

**Key Points**:
- Uses JJWT (io.jsonwebtoken) library
- HS512 algorithm for signing
- 24-hour expiration
- Stores username and role in claims

### 2. **JwtAuthenticationFilter**
**Location**: `security/JwtAuthenticationFilter.java`

```java
protected void doFilterInternal(HttpServletRequest request, 
                               HttpServletResponse response, 
                               FilterChain filterChain)
```

**Key Points**:
- Extends OncePerRequestFilter
- Extracts token from Authorization header
- Sets SecurityContext with authenticated user
- Runs before UsernamePasswordAuthenticationFilter

### 3. **SecurityConfig**
**Location**: `config/SecurityConfig.java`

**Key Points**:
- Disables CSRF (for REST API)
- Stateless session management
- Role-based endpoint authorization
- Uses AntPathRequestMatcher for URL patterns

### 4. **Controllers**
**Locations**:
- `controller/AuthController.java` - Public authentication endpoints
- `controller/AdminController.java` - Admin-only management endpoints
- `controller/EmployeeController.java` - Employee data access endpoints

---

## Adding New Features

### Add New Endpoint

#### Step 1: Create DTO (if needed)
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewFeatureDTO {
    private String field1;
    private String field2;
}
```

#### Step 2: Create/Update Entity
```java
@Entity
@Table(name = "new_feature")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewFeature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String field1;
    
    private String field2;
}
```

#### Step 3: Create Repository
```java
@Repository
public interface NewFeatureRepository extends JpaRepository<NewFeature, Long> {
    List<NewFeature> findByField1(String field1);
}
```

#### Step 4: Add Controller Method
```java
@PostMapping("/create")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> createFeature(@RequestBody NewFeatureDTO dto) {
    try {
        NewFeature entity = NewFeature.builder()
                .field1(dto.getField1())
                .field2(dto.getField2())
                .build();
        
        NewFeature saved = repository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    } catch (Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Error: " + ex.getMessage());
    }
}
```

### Add New Role

#### Step 1: Update Role Enum
```java
public enum Role {
    ADMIN,
    EMPLOYEE,
    MANAGER  // New role
}
```

#### Step 2: Update Security Config
```java
.requestMatchers(new AntPathRequestMatcher("/manager/**"))
    .hasRole("MANAGER")
```

#### Step 3: Create New Controller
```java
@RestController
@RequestMapping("/manager")
@PreAuthorize("hasRole('MANAGER')")
public class ManagerController {
    // Add methods here
}
```

---

## Testing Strategy

### Unit Testing (To be added)
```java
@SpringBootTest
public class JwtTokenProviderTest {
    @Test
    public void testTokenGeneration() { }
    
    @Test
    public void testTokenValidation() { }
    
    @Test
    public void testTokenExpiration() { }
}
```

### Integration Testing (To be added)
```java
@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {
    @Autowired
    private MockMvc mvc;
    
    @Test
    public void testLoginSuccess() throws Exception {
        mvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());
    }
}
```

### Manual Testing
- Use Postman collection: `JWT_Auth_Portal.postman_collection.json`
- See detailed test cases in `TESTING.md`

---

## Configuration Management

### Environment Variables

For production, externalize configuration:

**application-prod.properties**:
```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}
```

**Start Application**:
```bash
java -jar app.jar --spring.profiles.active=prod \
  --JWT_SECRET=your_secret \
  --DB_URL=jdbc:mysql://host:3306/db
```

### Property Priority
1. Command line arguments
2. Environment variables
3. application-{profile}.properties
4. application.properties

---

## Database Management

### H2 Console (Development)
- **URL**: http://localhost:8080/api/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: (empty)

### Switching to Production Database

**For MySQL**:
```xml
<!-- Update pom.xml -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>
```

**Update application.properties**:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/jwt_portal
spring.datasource.username=root
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

### Database Schema

**Users Table**:
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE
);
CREATE INDEX idx_username ON users(username);
```

**Employees Table**:
```sql
CREATE TABLE employees (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  department VARCHAR(255) NOT NULL,
  position VARCHAR(255) NOT NULL
);
CREATE INDEX idx_department ON employees(department);
```

---

## Security Implementation Details

### Password Encoding
```java
PasswordEncoder encoder = new BCryptPasswordEncoder();
String encrypted = encoder.encode("password");
boolean matches = encoder.matches("password", encrypted); // true
```

### JWT Claims Structure
```json
{
  "sub": "username",
  "role": "ADMIN",
  "iat": 1234567890,
  "exp": 1234567890
}
```

### Token Refresh (Future Enhancement)
```java
public String refreshToken(String token) {
    String username = getUsernameFromToken(token);
    User user = userRepository.findByUsername(username).get();
    Authentication auth = new UsernamePasswordAuthenticationToken(
        user.getUsername(), null, getAuthorities(user));
    return generateToken(auth);
}
```

---

## Performance Optimization

### Caching (Future)
```java
@Cacheable(value = "users", key = "#username")
public User findByUsername(String username) {
    return userRepository.findByUsername(username).get();
}
```

### Connection Pooling
```properties
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.idle-timeout=300000
```

### Pagination (For large datasets)
```java
@GetMapping("/employees")
public Page<Employee> getAllEmployees(Pageable pageable) {
    return employeeRepository.findAll(pageable);
}
```

---

## Logging Configuration

**Logback Configuration** (optional):
Create `src/main/resources/logback-spring.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <springProfile name="prod">
        <appender name="FILE" class="ch.qos.logback.core.FileAppender">
            <file>logs/app.log</file>
            <encoder>
                <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
            </encoder>
        </appender>
        <root level="INFO">
            <appender-ref ref="FILE" />
        </root>
    </springProfile>
</configuration>
```

---

## Deployment

### Build JAR
```bash
mvn clean package -DskipTests
```

### Run JAR
```bash
java -jar target/jwt-auth-portal-1.0.0.jar
```

### Docker Deployment
```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/jwt-auth-portal-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

```bash
# Build image
docker build -t jwt-auth-portal:1.0 .

# Run container
docker run -p 8080:8080 jwt-auth-portal:1.0
```

---

## Troubleshooting Development Issues

| Issue | Cause | Solution |
|-------|-------|----------|
| **Token always invalid** | Secret key mismatch | Ensure same secret in JWT provider and config |
| **403 Forbidden on valid endpoints** | Missing @PreAuthorize | Add @PreAuthorize("hasRole('ROLE_NAME')") |
| **CORS errors in frontend** | Cross-origin request blocked | Configure CORS in SecurityConfig |
| **Token not in response** | Exception in generateToken | Check JWT secret length (minimum 32 chars) |
| **H2 console access denied** | Security blocking H2 | Add H2 console to permitAll in antMatcher |

---

## Code Quality

### Code Formatting
```bash
# Format code using Maven
mvn com.spotify.fmt:fmt-maven-plugin:format
```

### SonarQube Analysis (Optional)
```bash
mvn sonar:sonar \
  -Dsonar.projectKey=jwt-auth-portal \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=your-token
```

---

## Release Checklist

- [ ] Run all tests
- [ ] Update version in pom.xml
- [ ] Update CHANGELOG
- [ ] Build JAR successfullyverify Database migrations
- [ ] Run Postman tests
- [ ] Update documentation
- [ ] Create git tag
- [ ] Push to GitHub
- [ ] Create GitHub release

---

## Future Enhancements

1. **Refresh Token Implementation**
   - Add separate refresh token endpoint
   - Store refresh tokens in database
   - Implement token rotation

2. **Database Migration**
   - Replace H2 with PostgreSQL/MySQL
   - Add Flyway/Liquibase for schema management

3. **API Documentation**
   - Integrate Swagger/OpenAPI
   - Auto-generate API docs

4. **Unit & Integration Tests**
   - Add comprehensive test coverage
   - Integration tests with TestContainers

5. **Caching Layer**
   - Redis for token caching
   - User data caching

6. **Audit Logging**
   - Log all admin operations
   - User activity tracking

7. **Two-Factor Authentication**
   - Email-based OTP
   - Authenticator app support

8. **Rate Limiting**
   - Bucket4j for rate limiting
   - Protect login endpoint

---

**Last Updated**: 2026-03-19
