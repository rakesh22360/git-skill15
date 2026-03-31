# JWT-Based Authentication & Role Authorization Portal

A corporate portal application demonstrating JWT-based secure login and role-based access control (RBAC) using Spring Boot and Spring Security.

## 📋 Project Overview

This project implements:
- **JWT Token Generation**: Secure token-based authentication
- **Role-Based Access Control (RBAC)**: Different access levels for ADMIN and EMPLOYEE roles
- **Spring Security Integration**: Configuration with JWT filter for stateless authentication
- **Secured Endpoints**: Admin-only and employee-specific endpoints with authorization checks
- **In-Memory Database**: H2 database for testing and development

## 🏗️ Architecture

### Components:

1. **User Entity**: Stores user credentials and roles
2. **JWT Provider**: Generates, validates, and extracts information from JWT tokens
3. **Security Filter**: Intercepts requests to validate JWT tokens
4. **Spring Security Config**: Configures security rules and authorization
5. **Controllers**: REST endpoints for authentication and data management

### Technology Stack:

- **Framework**: Spring Boot 3.1.5
- **Security**: Spring Security
- **JWT Library**: JJWT (io.jsonwebtoken)
- **Database**: H2 (In-Memory)
- **ORM**: Spring Data JPA (Hibernate)
- **Language**: Java 17
- **Build Tool**: Maven

## 🚀 Getting Started

### Prerequisites:
- Java 17 or higher
- Maven 3.6 or higher
- Postman (for API testing)

### Installation:

1. **Clone/Extract the project**:
   ```bash
   cd skill-15
   ```

2. **Build the project**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Verify the application started**:
   - Server runs on: `http://localhost:8080/api`
   - H2 Console: `http://localhost:8080/api/h2-console`

## 🔐 Authentication & Authorization

### Default Test Users:

| Username | Password | Role     |
|----------|----------|----------|
| admin    | admin123 | ADMIN    |
| employee | emp123   | EMPLOYEE |

### JWT Token Structure:

```
Header: {
  "alg": "HS512",
  "typ": "JWT"
}

Payload: {
  "sub": "username",
  "role": "ADMIN/EMPLOYEE",
  "iat": 1234567890,
  "exp": 1234567890
}

Signature: HMAC_SHA512(secret)
```

### Token Expiration:
- Default: 24 hours (86400000 milliseconds)
- Configured in: `application.properties` → `jwt.expiration`

## 📡 API Endpoints

### Authentication Endpoints

#### 1. Login
```http
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "admin",
  "password": "admin123"
}

Response (200 OK):
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful"
}

Response (401 Unauthorized):
{
  "token": null,
  "username": null,
  "role": null,
  "message": "Invalid username or password"
}
```

#### 2. Register
```http
POST /api/auth/register
Content-Type: application/json

Request:
{
  "username": "newuser",
  "password": "password123"
}

Response (201 Created):
{
  "token": null,
  "username": "newuser",
  "role": "EMPLOYEE",
  "message": "Registration successful"
}

Response (400 Bad Request):
{
  "token": null,
  "username": null,
  "role": null,
  "message": "Username already exists"
}
```

#### 3. Validate Token
```http
GET /api/auth/validate
Authorization: Bearer YOUR_JWT_TOKEN

Response (200 OK):
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Token is valid"
}
```

### Admin Endpoints (ADMIN role required)

#### 1. Add Employee
```http
POST /api/admin/add
Authorization: Bearer ADMIN_JWT_TOKEN
Content-Type: application/json

Request:
{
  "name": "John Doe",
  "email": "john@company.com",
  "department": "IT",
  "position": "Software Engineer"
}

Response (201 Created):
{
  "message": "Employee added successfully",
  "employee": {
    "id": 1,
    "name": "John Doe",
    "email": "john@company.com",
    "department": "IT",
    "position": "Software Engineer"
  }
}
```

#### 2. Delete Employee
```http
DELETE /api/admin/delete/{id}
Authorization: Bearer ADMIN_JWT_TOKEN

Response (200 OK):
{
  "message": "Employee deleted successfully",
  "id": 1
}

Response (404 Not Found):
{
  "error": "Employee not found with id: 999"
}
```

#### 3. Get All Employees
```http
GET /api/admin/employees
Authorization: Bearer ADMIN_JWT_TOKEN

Response (200 OK):
{
  "message": "All employees retrieved successfully",
  "count": 2,
  "employees": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@company.com",
      "department": "IT",
      "position": "Software Engineer"
    }
  ]
}
```

#### 4. Update Employee
```http
PUT /api/admin/update/{id}
Authorization: Bearer ADMIN_JWT_TOKEN
Content-Type: application/json

Request:
{
  "name": "Jane Doe",
  "email": "jane@company.com",
  "department": "HR",
  "position": "HR Manager"
}

Response (200 OK):
{
  "message": "Employee updated successfully",
  "employee": {
    "id": 1,
    "name": "Jane Doe",
    "email": "jane@company.com",
    "department": "HR",
    "position": "HR Manager"
  }
}
```

### Employee Endpoints (EMPLOYEE role required)

#### 1. Get Profile
```http
GET /api/employee/profile
Authorization: Bearer EMPLOYEE_JWT_TOKEN

Response (200 OK):
{
  "message": "Profile retrieved successfully",
  "username": "employee",
  "role": "EMPLOYEE",
  "timestamp": 1234567890
}
```

#### 2. View All Employees
```http
GET /api/employee/view-all
Authorization: Bearer EMPLOYEE_JWT_TOKEN

Response (200 OK):
{
  "message": "All employees retrieved successfully",
  "count": 2,
  "employees": [...]
}
```

#### 3. Get Employees by Department
```http
GET /api/employee/department/{department}
Authorization: Bearer EMPLOYEE_JWT_TOKEN

Response (200 OK):
{
  "message": "Employees in department: IT",
  "count": 1,
  "employees": [...]
}
```

#### 4. Get Employee by ID
```http
GET /api/employee/{id}
Authorization: Bearer EMPLOYEE_JWT_TOKEN

Response (200 OK):
{
  "message": "Employee details retrieved successfully",
  "employee": {
    "id": 1,
    "name": "John Doe",
    "email": "john@company.com",
    "department": "IT",
    "position": "Software Engineer"
  }
}
```

## 🧪 Testing Guide

### Using Postman

1. **Import the Postman Collection**:
   - Open Postman
   - Click `Import` → `Upload Files`
   - Select `JWT_Auth_Portal.postman_collection.json`

2. **Test Scenarios**:

   a. **Valid Authentication**:
      - Use "Login - Admin" request
      - Copy the token from response
      - Use token in Authorization header for admin endpoints

   b. **Invalid Credentials**:
      - Use "Login - Invalid Credentials" request
      - Should receive 401 Unauthorized

   c. **Missing Token**:
      - Try "Add Employee - Without Token"
      - Should receive 401 Unauthorized

   d. **Insufficient Permissions**:
      - Login as "employee"
      - Try "Add Employee - With Employee Token"
      - Should receive 403 Forbidden (Access Denied)

   e. **Admin Operations**:
      - Login as "admin"
      - Create employee with "Add Employee"
      - Verify with "Get All Employees"
      - Update with "Update Employee"
      - Delete with "Delete Employee"

### Manual Testing with cURL

**Login**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Add Employee** (replace TOKEN):
```bash
curl -X POST http://localhost:8080/api/admin/add \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@company.com","department":"IT","position":"Engineer"}'
```

**Get Profile** (replace TOKEN):
```bash
curl -X GET http://localhost:8080/api/employee/profile \
  -H "Authorization: Bearer TOKEN"
```

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE
);
```

### Employees Table
```sql
CREATE TABLE employees (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  department VARCHAR(255) NOT NULL,
  position VARCHAR(255) NOT NULL
);
```

## 🔧 Configuration

### JWT Configuration (application.properties)
```properties
jwt.secret=MyVerySecureAndLongSecretKeyForJWTTokenGeneration12345
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Security Configuration
- **Session Policy**: Stateless (STATELESS)
- **Password Encoding**: BCrypt
- **CORS**: Enabled for all origins (change in production)

### H2 Console
- **URL**: http://localhost:8080/api/h2-console
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: (empty)

## 🔒 Security Best Practices Implemented

1. ✅ Passwords are hashed using BCrypt
2. ✅ JWT tokens are signed with HS512 algorithm
3. ✅ Tokens expire after 24 hours
4. ✅ CSRF protection disabled (for stateless REST API)
5. ✅ Role-based authorization implemented
6. ✅ Secured endpoints require valid JWT tokens
7. ✅ Stateless session management

## ⚠️ Production Recommendations

1. **Change JWT Secret**: Use strong, random secret
   ```properties
   jwt.secret=YourVeryLongRandomSecureKeyAtLeast32Characters
   ```

2. **Use HTTPS**: Always use HTTPS in production

3. **Database**: Replace H2 with production database (PostgreSQL, MySQL, etc.)

4. **CORS Configuration**: Restrict origins
   ```java
   @CrossOrigin(origins = "https://trusted-domain.com")
   ```

5. **Token Refresh**: Implement refresh token mechanism

6. **Rate Limiting**: Add rate limiting for login endpoint

7. **Logging**: Configure proper logging and monitoring

8. **Environment Variables**: Use environment variables for secrets

## 📝 Build and Deployment

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/jwt-auth-portal-1.0.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/jwt-auth-portal-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| **Port 8080 already in use** | Change in application.properties: `server.port=8081` |
| **JWT token validation fails** | Check token hasn't expired, secret key matches |
| **403 Forbidden on admin endpoints** | Verify you're using admin token, check role in token |
| **H2 Console not accessible** | Enable in properties: `spring.h2.console.enabled=true` |
| **CORS errors** | Frontend might need to match allowed origins |

## 📚 Project Structure

```
skill-15/
├── src/main/java/com/corporate/
│   ├── JwtAuthPortalApplication.java       # Main application class
│   ├── config/
│   │   └── SecurityConfig.java             # Spring Security configuration
│   ├── controller/
│   │   ├── AuthController.java             # Authentication endpoints
│   │   ├── AdminController.java            # Admin endpoints
│   │   └── EmployeeController.java         # Employee endpoints
│   ├── entity/
│   │   ├── User.java                       # User entity
│   │   ├── Employee.java                   # Employee entity
│   │   └── Role.java                       # Role enum
│   ├── repository/
│   │   ├── UserRepository.java             # User data access
│   │   └── EmployeeRepository.java         # Employee data access
│   ├── dto/
│   │   ├── AuthenticationRequest.java      # Login request DTO
│   │   ├── AuthenticationResponse.java     # Login response DTO
│   │   └── EmployeeDTO.java                # Employee transfer object
│   └── security/
│       ├── JwtTokenProvider.java           # JWT generation & validation
│       ├── CustomUserDetails.java          # Custom user details
│       ├── CustomUserDetailsService.java   # User details service
│       └── JwtAuthenticationFilter.java    # JWT filter
├── src/main/resources/
│   └── application.properties               # Application configuration
├── pom.xml                                  # Maven configuration
├── JWT_Auth_Portal.postman_collection.json # Postman test collection
└── README.md                                # Documentation (this file)
```

## 📖 Learning Resources

- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [JWT Guide](https://tools.ietf.org/html/rfc7519)
- [Spring Boot Reference](https://spring.io/projects/spring-boot)
- [JJWT Documentation](https://github.com/jwtk/jjwt)

## 📄 License

This project is provided as-is for educational purposes.

## 👤 Author

Created for Skill-15: JWT-Based Authentication & Role Authorization learning exercise.

## ✅ Completion Checklist

- [x] User entity with username, password, and role
- [x] /login endpoint to generate JWT token
- [x] Spring Security configured with JWT filter
- [x] /admin/add endpoint with ADMIN authorization
- [x] /admin/delete endpoint with ADMIN authorization
- [x] /employee/profile endpoint with EMPLOYEE authorization
- [x] Authentication and authorization testing implementation
- [x] Postman collection for comprehensive API testing
- [x] Complete documentation

---

**Status**: ✅ Complete and Ready for Deployment

**Last Updated**: 2026-03-19
