# JWT Auth Portal - Testing Guide

## Quick Start Testing

### 1. **Test Login with Admin Credentials**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Expected Response (200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful"
}
```

---

## Test Cases

### Phase 1: Authentication Tests

#### Test Case 1.1: Valid Admin Login
- **Method**: POST
- **URL**: `/auth/login`
- **Payload**: `{"username":"admin","password":"admin123"}`
- **Expected**: 200 OK with JWT token

#### Test Case 1.2: Valid Employee Login
- **Method**: POST
- **URL**: `/auth/login`
- **Payload**: `{"username":"employee","password":"emp123"}`
- **Expected**: 200 OK with JWT token

#### Test Case 1.3: Invalid Credentials
- **Method**: POST
- **URL**: `/auth/login`
- **Payload**: `{"username":"admin","password":"wrongpass"}`
- **Expected**: 401 Unauthorized

#### Test Case 1.4: Non-existent User
- **Method**: POST
- **URL**: `/auth/login`
- **Payload**: `{"username":"nonexistent","password":"password"}`
- **Expected**: 401 Unauthorized

#### Test Case 1.5: Register New User
- **Method**: POST
- **URL**: `/auth/register`
- **Payload**: `{"username":"newuser","password":"newpass123"}`
- **Expected**: 201 Created with EMPLOYEE role

---

### Phase 2: Authorization Tests - Admin Endpoints

#### Test Case 2.1: Admin Add Employee (with Admin Token)
- **Method**: POST
- **URL**: `/admin/add`
- **Headers**: `Authorization: Bearer ADMIN_TOKEN`
- **Payload**:
```json
{
  "name": "John Developer",
  "email": "john@company.com",
  "department": "IT",
  "position": "Senior Developer"
}
```
- **Expected**: 201 Created

#### Test Case 2.2: Admin Delete Employee (with Admin Token)
- **Method**: DELETE
- **URL**: `/admin/delete/1`
- **Headers**: `Authorization: Bearer ADMIN_TOKEN`
- **Expected**: 200 OK

#### Test Case 2.3: Admin Get All Employees
- **Method**: GET
- **URL**: `/admin/employees`
- **Headers**: `Authorization: Bearer ADMIN_TOKEN`
- **Expected**: 200 OK with employee list

#### Test Case 2.4: Admin Update Employee
- **Method**: PUT
- **URL**: `/admin/update/1`
- **Headers**: `Authorization: Bearer ADMIN_TOKEN`
- **Payload**:
```json
{
  "name": "John Developer Updated",
  "email": "john.updated@company.com",
  "department": "IT",
  "position": "Lead Developer"
}
```
- **Expected**: 200 OK

#### Test Case 2.5: Admin Add Employee (with Employee Token) - Should Fail
- **Method**: POST
- **URL**: `/admin/add`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Payload**: Same as 2.1
- **Expected**: 403 Forbidden

#### Test Case 2.6: Admin Add Employee (without Token) - Should Fail
- **Method**: POST
- **URL**: `/admin/add`
- **Payload**: Same as 2.1
- **Expected**: 401 Unauthorized

---

### Phase 3: Authorization Tests - Employee Endpoints

#### Test Case 3.1: Employee Get Profile (with Employee Token)
- **Method**: GET
- **URL**: `/employee/profile`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Expected**: 200 OK

#### Test Case 3.2: Employee View All Employees
- **Method**: GET
- **URL**: `/employee/view-all`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Expected**: 200 OK with employee list

#### Test Case 3.3: Employee Get by Department
- **Method**: GET
- **URL**: `/employee/department/IT`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Expected**: 200 OK with filtered list

#### Test Case 3.4: Employee Get by ID
- **Method**: GET
- **URL**: `/employee/1`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Expected**: 200 OK

#### Test Case 3.5: Employee Admin Access Denied
- **Method**: POST
- **URL**: `/admin/add`
- **Headers**: `Authorization: Bearer EMPLOYEE_TOKEN`
- **Expected**: 403 Forbidden

#### Test Case 3.6: Employee without Token - Should Fail
- **Method**: GET
- **URL**: `/employee/profile`
- **Expected**: 401 Unauthorized

---

### Phase 4: Token Validation Tests

#### Test Case 4.1: Validate Valid Token
- **Method**: GET
- **URL**: `/auth/validate`
- **Headers**: `Authorization: Bearer VALID_TOKEN`
- **Expected**: 200 OK

#### Test Case 4.2: Validate Expired Token
- **Method**: GET
- **URL**: `/auth/validate`
- **Headers**: `Authorization: Bearer EXPIRED_TOKEN`
- **Expected**: 401 Unauthorized

#### Test Case 4.3: Validate Malformed Token
- **Method**: GET
- **URL**: `/auth/validate`
- **Headers**: `Authorization: Bearer INVALID_TOKEN_FORMAT`
- **Expected**: 401 Unauthorized

---

## Postman Collection Testing Steps

1. **Import Collection**:
   - Open Postman
   - Click "Import"
   - Select `JWT_Auth_Portal.postman_collection.json`

2. **Login Tests**:
   - Run "Login - Admin"
   - Copy token to clipboard
   - Run "Login - Employee"
   - Copy token to clipboard

3. **Admin Endpoint Tests**:
   - Paste admin token in "Add Employee"
   - Run "Add Employee"
   - Note the employee ID
   - Run "Get All Employees"
   - Run "Update Employee" with same ID
   - Run "Delete Employee" with same ID
   - Try "Add Employee - With Employee Token" (should fail)
   - Try "Add Employee - Without Token" (should fail)

4. **Employee Endpoint Tests**:
   - Paste employee token in "Get Profile"
   - Run "Get Profile"
   - Run "View All Employees"
   - Run "Get Employees by Department"
   - Run "Get Employee by ID"
   - Try "Get Profile - Without Token" (should fail)
   - Try "Get Profile - With Admin Token" (should succeed)

---

## Expected Test Results Summary

| Test Case | Method | Endpoint | Admin Token | Employee Token | No Token |
|-----------|--------|----------|-------------|----------------|----------|
| Add Employee | POST | /admin/add | ✅ 201 | ❌ 403 | ❌ 401 |
| Delete Employee | DELETE | /admin/delete/{id} | ✅ 200 | ❌ 403 | ❌ 401 |
| Get Employees | GET | /admin/employees | ✅ 200 | ❌ 403 | ❌ 401 |
| Update Employee | PUT | /admin/update/{id} | ✅ 200 | ❌ 403 | ❌ 401 |
| Get Profile | GET | /employee/profile | ✅ 200 | ✅ 200 | ❌ 401 |
| View All | GET | /employee/view-all | ✅ 200 | ✅ 200 | ❌ 401 |
| By Department | GET | /employee/department/{dept} | ✅ 200 | ✅ 200 | ❌ 401 |
| Get by ID | GET | /employee/{id} | ✅ 200 | ✅ 200 | ❌ 401 |

---

## Troubleshooting During Testing

### Issue: Connection Refused
- **Cause**: Server not running
- **Solution**: Ensure JAR is running: `java -jar jwt-auth-portal-1.0.0.jar`

### Issue: 401 Unauthorized
- **Cause**: Missing or invalid token
- **Solution**: Copy token from login response and add it to Authorization header

### Issue: 403 Forbidden
- **Cause**: User role doesn't have permission
- **Solution**: Use correct token for the endpoint (admin token for /admin/*, employee token for /employee/*)

### Issue: CORS Errors in Browser
- **Cause**: Frontend and backend on different origins
- **Solution**: See SecurityConfig for CORS configuration

---

## Performance Testing (Optional)

```bash
# Load testing with Apache Bench
ab -n 100 -c 10 http://localhost:8080/api/auth/login

# Using curl with time stats
curl -w "@timings.txt" http://localhost:8080/api/employee/profile \
  -H "Authorization: Bearer TOKEN"
```

---

## Security Validation

- ✅ Passwords are BCrypt encrypted
- ✅ Tokens are JWT signed with HS512
- ✅ Tokens expire after 24 hours
- ✅ CSRF protection configured
- ✅ Role-based access implemented
- ✅ Stateless session management

---

## Continuous Integration Testing

For CI/CD pipelines, run:

```bash
# Build
mvn clean install

# Run tests (when added)
mvn test

# Generate reports
mvn surefire-report:report
```
