# FAFSA Edit Rule Processor

A Spring Boot service that validates FAFSA (Free Application for Federal Student Aid) applications against configured
business rules.

## Overview

This service provides a REST API that accepts FAFSA application data and applies validation rules to ensure data
quality, consistency, and completeness. All applicable rules are executed and results are collected to provide
comprehensive feedback.

## Requirements

- **Java**: 17 or higher
- **Maven**: 3.6 or higher

## Quick Start

### Build the Project

```bash
mvn clean package
```

### Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR directly:

```bash
java -jar target/untitled-1.0-SNAPSHOT.jar
```

The service will start on `http://localhost:8080`

### Run Tests

```bash
mvn test
```

## API Usage

### Validate Application

**Endpoint:** `POST /api/v1/validate`

**Content-Type:** `application/json`

**Example Request:**

**Linux/Mac (bash):**
```bash
curl -X POST http://localhost:8080/api/v1/validate \
  -H "Content-Type: application/json" \
  -d '{
    "studentInfo": {
      "firstName": "Jane",
      "lastName": "Smith",
      "ssn": "123456789",
      "dateOfBirth": "2003-05-15"
    },
    "dependencyStatus": "dependent",
    "maritalStatus": "single",
    "household": {
      "numberInHousehold": 4,
      "numberInCollege": 1
    },
    "income": {
      "studentIncome": 5000,
      "parentIncome": 65000
    },
    "stateOfResidence": "CA"
  }'
```

**Windows Command Prompt:**

```cmd
curl -X POST http://localhost:8080/api/v1/validate -H "Content-Type: application/json" -d "{\"studentInfo\":{\"firstName\":\"Jane\",\"lastName\":\"Smith\",\"ssn\":\"123456789\",\"dateOfBirth\":\"2003-05-15\"},\"dependencyStatus\":\"dependent\",\"maritalStatus\":\"single\",\"household\":{\"numberInHousehold\":4,\"numberInCollege\":1},\"income\":{\"studentIncome\":5000,\"parentIncome\":65000},\"stateOfResidence\":\"CA\"}"
```

**Windows PowerShell:**

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/v1/validate" -ContentType "application/json" -Body '{"studentInfo":{"firstName":"Jane","lastName":"Smith","ssn":"123456789","dateOfBirth":"2003-05-15"},"dependencyStatus":"dependent","maritalStatus":"single","household":{"numberInHousehold":4,"numberInCollege":1},"income":{"studentIncome":5000,"parentIncome":65000},"stateOfResidence":"CA"}'
```

**Or use curl.exe in PowerShell:**

```powershell
curl.exe -X POST http://localhost:8080/api/v1/validate -H "Content-Type: application/json" -d "{\"studentInfo\":{\"firstName\":\"Jane\",\"lastName\":\"Smith\",\"ssn\":\"123456789\",\"dateOfBirth\":\"2003-05-15\"},\"dependencyStatus\":\"dependent\",\"maritalStatus\":\"single\",\"household\":{\"numberInHousehold\":4,\"numberInCollege\":1},\"income\":{\"studentIncome\":5000,\"parentIncome\":65000},\"stateOfResidence\":\"CA\"}"
```

**Example Response (Valid Application):**

```json
{
  "valid": true,
  "results": [
    {
      "ruleType": "STUDENT_AGE",
      "passed": true,
      "message": "Student Age Validation passed",
      "severity": "ERROR"
    },
    {
      "ruleType": "SSN_FORMAT",
      "passed": true,
      "message": "SSN Format Validation passed",
      "severity": "ERROR"
    }
    // ... other rules
  ],
  "totalRules": 7,
  "passedRules": 7,
  "failedRules": 0
}
```

**Example Response (Invalid Application):**

```json
{
  "valid": false,
  "results": [
    {
      "ruleType": "STUDENT_AGE",
      "passed": false,
      "message": "Student must be at least 14 years old (current age: 9)",
      "severity": "ERROR"
    },
    {
      "ruleType": "SSN_FORMAT",
      "passed": false,
      "message": "SSN must be exactly 9 digits (no dashes or spaces)",
      "severity": "ERROR"
    }
    // ... other rules
  ],
  "totalRules": 7,
  "passedRules": 0,
  "failedRules": 7
}
```

### Health Check

**Endpoint:** `GET /api/v1/health`

```bash
curl http://localhost:8080/api/v1/health
```

## Validation Rules

The service implements 7 validation rules:

| Rule Code | Description                                      | Severity |
|-----------|--------------------------------------------------|----------|
| E001      | Student must be at least 14 years old            | ERROR    |
| E002      | SSN must be exactly 9 digits (no dashes)         | ERROR    |
| E003      | Dependent students must provide parent income    | ERROR    |
| E004      | Income values cannot be negative                 | ERROR    |
| E005      | Number in college cannot exceed household size   | ERROR    |
| E006      | State code must be valid US state/territory      | ERROR    |
| E007      | Married students must provide spouse information | ERROR    |

## Application Data Model

```json
{
  "studentInfo": {
    "firstName": "string",
    "lastName": "string",
    "ssn": "string (9 digits)",
    "dateOfBirth": "string (YYYY-MM-DD)"
  },
  "dependencyStatus": "string (dependent|independent)",
  "maritalStatus": "string (single|married)",
  "spouseInfo": {
    "firstName": "string",
    "lastName": "string",
    "ssn": "string"
  },
  "household": {
    "numberInHousehold": "integer",
    "numberInCollege": "integer"
  },
  "income": {
    "studentIncome": "number",
    "parentIncome": "number"
  },
  "stateOfResidence": "string (2-letter state code)"
}
```

## Project Structure

```
src/
├── main/
│   ├── java/com/g2/fafsa/
│   │   ├── controller/          # REST API endpoints
│   │   ├── model/                # Domain models
│   │   ├── service/              # Business logic
│   │   └── validation/           # Validation rules
│   │       └── rules/            # Individual rule implementations
│   └── resources/
│       └── application.yml       # Configuration
└── test/
    └── java/com/g2/fafsa/
        ├── controller/           # Integration tests
        ├── service/              # Service tests
        └── validation/rules/     # Unit tests for each rule
```

## Configuration

Edit `src/main/resources/application.yml` to customize:

- Server port (default: 8080)
- Logging levels
- Application name

## Development

### Adding New Rules

1. Create a new class in `validation/rules/` implementing `EditRule` interface
2. Add new enum value to `EditRuleType`
3. Annotate with `@Component` for automatic registration
4. Write unit tests

The service automatically discovers and applies all rules via Spring's dependency injection.

## Time Spent

Approximately 2 hours on implementation and testing.

## License

Internal G2 project.
