# Design Decisions and Rationale

This document explains the key architectural and design decisions made for the FAFSA Edit Rule Processor.

## Technology Stack

### Java 17 + Spring Boot 3.2.0

**Decision:** Use Java 17 with Spring Boot 3.2.0

**Rationale:**

- Aligns with the organization's existing Java/Spring stack
- Spring Boot provides production-ready features out of the box (health checks, logging, metrics)
- Mature ecosystem with excellent testing support
- Strong typing helps prevent errors at compile time
- Enterprise-grade reliability and performance
- It's what I'm used to and know best. Go with what you know.

**Trade-offs:**

- More verbose than Python, but provides better IDE support and refactoring capabilities
- Slightly longer startup time, but better throughput for high-volume validation

## Architecture Patterns

### Strategy Pattern for Rules

**Decision:** Implement each validation rule as a separate class implementing a common `EditRule` interface

**Rationale:**

- **Single Responsibility Principle**: Each rule class has one job - validate one aspect of the application
- **Open/Closed Principle**: New rules can be added without modifying existing code
- **Testability**: Each rule can be tested in isolation with comprehensive unit tests
- **Maintainability**: Rule logic is localized and easy to understand
- **Flexibility**: Rules can be easily enabled/disabled or prioritized in the future

**Implementation:**

```java
public interface EditRule {

    ValidationResult validate(FafsaApplication application);

    EditRuleType getRuleType();
}
```

**Alternative Considered:** Rule Engine (e.g., Drools)

- **Rejected because**: Adds complexity for 7 simple rules; harder to debug and test; requires learning DSL
- **When to reconsider**: If rules exceed 20+ or require complex decision trees

### Dependency Injection for Rule Discovery

**Decision:** Use Spring's `@Component` annotation and constructor injection to automatically discover and register
rules

**Rationale:**

- **Zero Configuration**: New rules are automatically discovered - just add `@Component`
- **Type Safety**: Compile-time checking ensures all rules implement the interface
- **Testability**: Easy to mock or inject specific rules for testing
- **Extensibility**: Future enhancements (rule ordering, conditional execution) can be added in the service layer

**Code:**

```java

@Service
public class ValidationService {

    private final List<EditRule> rules;

    // Spring automatically injects all EditRule beans
    public ValidationService(List<EditRule> rules) {

        this.rules = rules;
    }
}
```

## Rule Implementation Decisions

### Rule Representation

**Decision:** Rules implemented as code-based classes with enum metadata

**Rationale:**

- **Current Need**: 7 rules with straightforward logic - code is clearest
- **Type Safety**: Compile-time validation of rule logic
- **IDE Support**: Excellent refactoring, navigation, and debugging
- **Performance**: No parsing overhead, maximum execution speed
- **Testing**: Standard JUnit tests with excellent coverage

**Enum Design:**

```java
public enum EditRuleType {
    STUDENT_AGE("E001", "Student Age Validation", RuleSeverity.ERROR),
    // ...
}
```

**Future Path:** If rules need to change without redeployment, metadata (severity, description, parameters) could move
to YAML/database while core logic remains in code.

### Error Collection Strategy

**Decision:** Collect ALL validation errors, not fail-fast

**Rationale:**

- **User Experience**: Users see everything wrong at once, can fix all issues in one session
- **Efficiency**: Reduces round-trips and user frustration
- **Rule Independence**: Rules don't depend on each other, so all can execute safely

**Implementation:**

```java
List<ValidationResult> results = rules.stream()
        .map(rule -> rule.validate(application))
        .collect(Collectors.toList());
```

**Trade-off:** Slightly more processing time, but vastly better UX

### Rule Execution Order

**Decision:** Process all rules in parallel (no guaranteed order)

**Rationale:**

- **Independence**: The 7 rules are independent - no rule's output affects another
- **Simplicity**: No need to manage complex ordering logic
- **Performance**: Could parallelize in the future if needed (currently sequential via `stream()`)

**When Order Would Matter:**

- If one rule's validation depends on another's result
- If "fatal" errors should stop further processing
- Current rules don't have these dependencies
- Trade off: Full clarity for applicant of failed rules vs processing time (no fail fast ability)

### Severity Levels

**Decision:** Implement severity as enum with ERROR and WARNING levels

**Rationale:**

- **Extensibility**: Easy to add WARNING or INFO levels later
- **Type Safety**: Enum prevents invalid severity values
- **Clear Semantics**: ERROR = blocks submission, WARNING = review recommended

**Current Implementation:**

```java
public enum RuleSeverity {
    ERROR,    // Blocks application
    WARNING   // Should be reviewed
}
```

All current rules use ERROR severity. Future rules might use WARNING for suspicious but valid data (e.g., very high
income, unusual age).

## Data Model Decisions

### Immutability with Lombok

**Decision:** Use Lombok's `@Data` and `@Builder` for domain models

**Rationale:**

- **Boilerplate Reduction**: Eliminates hundreds of lines of getters/setters/constructors
- **Readability**: Focus on data structure, not mechanics
- **Builder Pattern**: Clean, readable object construction in tests
- **Standard Practice**: Widely used in enterprise Java

**Example:**

```java

@Data
@Builder
public class FafsaApplication {

    private StudentInfo studentInfo;
    private String dependencyStatus;
    // ...
}
```

### Nullable Fields

**Decision:** Allow null fields, validate in rules

**Rationale:**

- **Flexibility**: Different rules have different requirements
- **Conditional Logic**: "If dependent, parent income required" needs to check both fields
- **Clear Errors**: Each rule reports specific missing data

**Alternative Considered:** Bean Validation annotations (`@NotNull`)

- **Rejected because**: Too rigid for conditional requirements; less clear error messages. This could also be
  compensated for via UI field validation.

## API Design Decisions

### REST over Other Protocols

**Decision:** Simple REST API with JSON

**Rationale:**

- **Universality**: REST/JSON works everywhere - cURL, browser, any language
- **Simplicity**: No special libraries or protocols needed
- **Tooling**: Excellent debugging tools (Postman, curl, browser dev tools)
- **Documentation**: Self-explanatory with clear examples

### Response Structure

**Decision:** Return comprehensive results with summary statistics

```json
{
  "valid": true,
  "results": [
    ...
  ],
  "totalRules": 7,
  "passedRules": 7,
  "failedRules": 0
}
```

**Rationale:**

- **At-a-glance Status**: `valid` field for quick checks
- **Detailed Feedback**: Full results for debugging/display
- **Statistics**: Quick understanding of validation health
- **Extensibility**: Easy to add fields (e.g., `warnings`, `executionTime`)

### Error Handling

**Decision:** Return 200 OK even for invalid applications; validation status in response body

**Rationale:**

- **Semantic Correctness**: Validation failure is not an HTTP error - the request succeeded
- **Client Simplicity**: Clients don't need to handle error responses for normal validation
- **Consistent Response**: Same structure for valid and invalid applications

**When to use 4xx/5xx:**

- 400: Malformed JSON, invalid data types
- 500: Internal server errors during validation

## Testing Strategy

### Three-Layer Testing

**Decision:** Unit tests for rules, integration tests for API, service tests for orchestration

**Rationale:**

- **Unit Tests**: Fast, focused, test each rule's logic exhaustively
- **Integration Tests**: Verify end-to-end behavior, Spring context, JSON serialization
- **Service Tests**: Verify rule orchestration and error collection

**Coverage:**

- 7 rule classes × ~5 test cases each = 35+ unit tests
- Integration tests for valid/invalid/edge cases
- Service tests for multi-rule scenarios

### Test Data Strategy

**Decision:** Use builder pattern in tests for readable test data

**Example:**

```java
FafsaApplication app = FafsaApplication.builder()
        .studentInfo(StudentInfo.builder()
                .ssn("123456789")
                .build())
        .build();
```

**Rationale:**

- **Clarity**: Only specify relevant fields for each test
- **Maintainability**: Easy to modify test scenarios
- **Reusability**: Common test data can be extracted to helper methods

## Performance Considerations

### In-Memory Rule Execution

**Decision:** All rules execute in-memory, no database or external calls

**Rationale:**

- **Speed**: Sub-millisecond validation for simple applications
- **Reliability**: No external dependencies to fail
- **Scalability**: Can handle thousands of requests per second on modest hardware

**Throughput Estimate:**

- Simple rules: ~1-2ms per application
- Target: 500+ validations/second on single instance
- Horizontal scaling: Add more instances behind load balancer

### Rule Ordering Optimization

**Decision:** Don't optimize rule order initially

**Rationale:**

- **Premature Optimization**: All rules are fast (<1ms each)
- **Collect All Errors**: Need to run all rules anyway
- **Simplicity**: Unordered execution is easier to reason about

**Future Optimization:** If performance becomes an issue:

1. Run cheap rules first (SSN format)
2. Run expensive rules last (complex date calculations)
3. Parallelize rule execution with `parallelStream()`

## Extensibility Path

### Adding New Rules

**Process:**

1. Create new enum value in `EditRuleType`
2. Create new class implementing `EditRule`
3. Add `@Component` annotation
4. Write unit tests
5. Deploy (Spring auto-discovers new rule)

**Time to Add Rule:** ~15 minutes

### Moving to Configuration-Based Rules

**When to Consider:**

- Rules change monthly or more frequently
- Non-developers need to modify rules
- A/B testing different rule configurations
- My guess is that these requirements are based on federal law or guidlines, and will not change frequently.
  (And when they do, there will likely be lots of head notice.)

**Migration Path:**

1. Keep rule implementations in code
2. Move rule metadata to YAML (enabled/disabled, severity, parameters)
3. Add `RuleConfiguration` service to load config
4. Inject config into rule implementations
5. Add management API to reload configuration

### Rule Dependencies

**If Needed in Future:**

- Add `List<EditRuleType> dependencies()` to interface
- Build dependency graph in `ValidationService`
- Use topological sort to determine execution order
- Skip dependent rules if dependency fails

## Security Considerations

### Input Validation

**Decision:** Accept all input, validate in rules

**Rationale:**

- **Flexibility**: Rules can handle invalid/missing data gracefully
- **Error Messages**: Better error messages from business rules than framework validation

**Enhancement:** Add Spring Validation for JSON structure validation

### Sensitive Data

**Decision:** Log at INFO level, exclude PII from logs

**Current Logging:**

- INFO: Rule execution summary (pass/fail counts)
- DEBUG: Detailed rule results (no PII)
- No SSNs, names, or DOB in logs

**Production Enhancement:**

- Mask SSNs in responses (show last 4 digits)
- Encrypt data in transit (HTTPS)
- Add audit logging for compliance

## Assumptions Made

1. **Date Format**: All dates in ISO format (YYYY-MM-DD). Fairly standard federal format.
2. **State Codes**: Includes DC and territories (PR, VI, GU, AS, MP)
3. **SSN Format**: 9 digits, no dashes or spaces. Easier for user. Easier RegEx. Perhaps not always expected... but hey,
   that's what these rules will tell you.
4. **Age Calculation**: Based on current date (not school year)
5. **Income Currency**: USD, no validation of reasonable ranges
6. **Concurrent Requests**: Service is stateless and thread-safe

## Known Limitations

1. **No Persistence**: Results not stored (stateless validation only)
2. **No Rule Versioning**: All applications validated against current rules
3. **No Partial Validation**: Always runs all rules
4. **No Custom Error Codes**: Each rule type has one code
5. **No Internationalization**: English error messages only

## Production Readiness Enhancements

**Implemented:**

- ✅ Comprehensive logging
- ✅ Health check endpoint
- ✅ Graceful error handling
- ✅ Clean configuration

**Future Enhancements:**

- Metrics (Micrometer/Prometheus)
- Distributed tracing (Sleuth/Zipkin)
- Rate limiting
- API documentation (Swagger/OpenAPI)
- Docker containerization
- CI/CD pipeline

## Time Investment

**Actual Time Spent:** ~2 hours

**Breakdown:**

- Architecture design: 20 minutes
- Core implementation: 60 minutes
- Testing: 30 minutes
- Documentation: 10 minutes

