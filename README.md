# Employee Management System

A Spring Boot REST API for managing employee records with full CRUD operations.

## Tech Stack

- **Java 21**
- **Spring Boot 3.4.2**
- **Spring Data JPA** - For database operations
- **Spring Web** - For REST API endpoints
- **Spring Validation** - For input validation
- **MySQL** - Database
- **Lombok** - To reduce boilerplate code
- **Maven** - Build tool

## Project Structure

```
EmployeeManagement/
├── src/main/java/com/practice/employeemanagement/
│   ├── controller/
│   │   └── EmployeeController.java       # REST API endpoints
│   ├── dto/
│   │   └── EmployeeDTO.java              # Data Transfer Object
│   ├── mapper/
│   │   └── EmployeeMapper.java           # Entity-DTO mapping
│   ├── model/
│   │   └── Employee.java                 # JPA Entity
│   ├── repository/
│   │   └── EmployeeRepository.java       # JPA Repository
│   ├── service/
│   │   ├── EmployeeService.java          # Service interface
│   │   └── impl/
│   │       └── EmployeeServiceImpl.java  # Service implementation
│   └── utility/
│       └── ApiResponse.java              # API response wrapper
├── src/main/resources/
│   └── application.yaml                  # Application configuration
└── pom.xml                               # Maven dependencies
```

## Database Configuration

The application uses MySQL database. Configure your database credentials in `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employee_db
    username: root
    password: password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

**Note:** Create the MySQL database `employee_db` before running the application.

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd EmployeeManagement
   ```

2. **Configure MySQL Database**
   ```sql
   CREATE DATABASE employee_db;
   ```

3. **Update database credentials** in `src/main/resources/application.yaml` if needed

4. **Build the project**
   ```bash
   ./mvnw clean install
   ```

5. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

The application will start on `http://localhost:8080`

## API Endpoints

### Base URL
```
http://localhost:8080/api/employees
```

### Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/registration` | Create a new employee |
| GET | `/{id}` | Get employee by ID |
| GET | `/email/{email}` | Get employee by email |
| GET | `/` | Get all employees |
| GET | `/paged` | Get paginated employees |
| PUT | `/{id}` | Update employee by ID |
| DELETE | `/{id}` | Delete employee by ID |

### Request/Response Examples

#### Create Employee
**Request:**
```http
POST /api/employees/registration
Content-Type: application/json

{
  "fullName": "John Doe",
  "department": "IT",
  "manager": "JOHN_DOVE",
  "joiningDate": "2024-01-15T09:00:00",
  "email": "john.doe@example.com",
  "phoneNumber": "+1234567890"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": {
    "employeeCode": 1,
    "fullName": "John Doe",
    "department": "IT",
    "manager": "JOHN_DOVE",
    "joiningDate": "2024-01-15T09:00:00",
    "email": "john.doe@example.com",
    "phoneNumber": "+1234567890"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

#### Get All Employees
**Request:**
```http
GET /api/employees
```

**Response:**
```json
{
  "success": true,
  "message": "Employees retrieved successfully",
  "data": [
    {
      "employeeCode": 1,
      "fullName": "John Doe",
      "department": "IT",
      "manager": "JOHN_DOVE",
      "joiningDate": "2024-01-15T09:00:00",
      "email": "john.doe@example.com",
      "phoneNumber": "+1234567890"
    }
  ],
  "timestamp": "2024-01-15T10:30:00"
}
```

#### Get Paginated Employees
**Request:**
```http
GET /api/employees/paged?page=0&size=10&sortBy=fullName&sortDir=asc
```

**Query Parameters:**
- `page` - Page number (default: 0)
- `size` - Page size (default: 10)
- `sortBy` - Sort field (default: fullName)
- `sortDir` - Sort direction: asc/desc (default: asc)

#### Update Employee
**Request:**
```http
PUT /api/employees/1
Content-Type: application/json

{
  "fullName": "John Smith",
  "department": "FINANCE",
  "manager": "JANE_SMITH",
  "joiningDate": "2024-01-15T09:00:00",
  "email": "john.smith@example.com",
  "phoneNumber": "+1234567890"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Employee updated successfully",
  "data": {
    "employeeCode": 1,
    "fullName": "John Smith",
    "department": "FINANCE",
    "manager": "JANE_SMITH",
    "joiningDate": "2024-01-15T09:00:00",
    "email": "john.smith@example.com",
    "phoneNumber": "+1234567890"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

#### Delete Employee
**Request:**
```http
DELETE /api/employees/1
```

**Response:**
```json
{
  "success": true,
  "message": "Employee deleted successfully",
  "timestamp": "2024-01-15T10:30:00"
}
```

## Employee Entity Fields

| Field | Type | Validation |
|-------|------|------------|
| employeeCode | Long | Auto-generated ID |
| fullName | String | Required, 2-100 characters |
| department | Enum | Required (HR, FINANCE, IT, MARKETING, OPERATIONS) |
| manager | Enum | Required (JOHN_DOVE, JANE_SMITH, ALICE_JOHNSON, BOB_WILLIAMS) |
| joiningDate | LocalDateTime | Required |
| email | String | Required, valid email format, unique |
| phoneNumber | String | Required, valid phone format (10-15 digits), unique |

## Validation Rules

- **Email**: Must be a valid email format and unique across all employees
- **Phone Number**: Must match pattern `^\+?[0-9]{10,15}$` and be unique
- **Full Name**: Must be between 2 and 100 characters
- **Department**: Must be one of: HR, FINANCE, IT, MARKETING, OPERATIONS
- **Manager**: Must be one of: JOHN_DOVE, JANE_SMITH, ALICE_JOHNSON, BOB_WILLIAMS

## Error Handling

The API returns consistent error responses:

```json
{
  "success": false,
  "message": "Error message describing the issue",
  "timestamp": "2024-01-15T10:30:00"
}
```

Common error scenarios:
- Duplicate email or phone number
- Employee not found
- Invalid input data (validation errors)
- Database connection issues

## Architecture Layers

1. **Controller Layer** (`EmployeeController`)
   - Handles HTTP requests/responses
   - Validates input using `@Valid`
   - Delegates business logic to service layer

2. **Service Layer** (`EmployeeService`, `EmployeeServiceImpl`)
   - Contains business logic
   - Handles duplicate validation
   - Manages transactions with `@Transactional`

3. **Repository Layer** (`EmployeeRepository`)
   - Extends `JpaRepository` for CRUD operations
   - Custom queries for email and phone lookup

4. **Data Layer** (`Employee`, `EmployeeDTO`)
   - `Employee` - JPA entity for database mapping
   - `EmployeeDTO` - Data transfer object for API communication

5. **Mapper Layer** (`EmployeeMapper`)
   - Converts between Entity and DTO
   - Separates internal data model from API contract

## Features

- Full CRUD operations for employee management
- Input validation using Jakarta Bean Validation
- Unique email and phone number enforcement
- Pagination support for large datasets
- Sorting capabilities on any field
- Consistent API response format
- Transaction management
- Automatic database schema generation (ddl-auto: update)

## License

This project is for educational purposes.
