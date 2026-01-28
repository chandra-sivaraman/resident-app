# Architecture Documentation

## Overview

The Residential Complaint System is a Java desktop application for managing resident complaints in a community/apartment complex. It follows a layered MVC (Model-View-Controller) architecture pattern with a Swing-based GUI.

## Architecture Approach

### Layered MVC Architecture

The application is structured into distinct layers:

```
┌──────────────────────────────────────────┐
│             View Layer (Swing GUI)        │
│  - LoginFrame, ResidentFrame              │
│  - EstateManagerFrame, ITAdminFrame       │
│  - ComplaintTableModel                    │
├──────────────────────────────────────────┤
│             Service Layer                 │
│  - ComplaintService                       │
│  - FileStorageService                     │
├──────────────────────────────────────────┤
│              Model Layer                  │
│  - Complaint, Resident, Apartment         │
├──────────────────────────────────────────┤
│            Utility Layer                  │
│  - EncryptionUtil, AuditLogger            │
│  - ActionAuditLogger, Codec, Constants    │
└──────────────────────────────────────────┘
```

### Package Structure

```
com.community/
├── ComplaintManagementSystem.java   # Main entry point
├── model/                           # Domain models
│   ├── Apartment.java
│   ├── Complaint.java
│   └── Resident.java
├── service/                         # Business logic
│   ├── ComplaintService.java
│   └── FileStorageService.java
├── security/                        # Security utilities
│   └── EncryptionUtil.java
├── util/                            # Utility classes
│   ├── ActionAuditLogger.java
│   ├── AuditLogger.java
│   ├── Codec.java
│   └── Constants.java
└── view/                            # Swing UI components
    ├── ComplaintTableModel.java
    ├── EstateManagerFrame.java
    ├── ITAdminFrame.java
    ├── LoginFrame.java
    └── ResidentFrame.java
```

### User Roles

The application supports three user types:
1. **Residents** (apartment ID format: A01-X24) - Can submit and view their complaints
2. **Estate Manager** (EMUSR) - Can view all complaints and update status
3. **IT Administrator** (ITUSR) - Can view storage information and partition complaints (currently disabled)

### Data Flow

1. User authenticates via `LoginFrame`
2. Based on role, appropriate frame is displayed
3. Complaints are managed through `ComplaintService`
4. Data persistence handled by `FileStorageService` using COBOL copybook format
5. Actions are logged via `ActionAuditLogger`

## Technology Stack

### Core Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 1.8 | Primary programming language |
| Maven | - | Build automation and dependency management |
| Apache Ant | - | Alternative build system (build.xml provided) |
| Swing/AWT | Java 1.8 | GUI framework |

### Dependencies

| Library | Purpose |
|---------|---------|
| Google Guava | Preconditions validation, Objects utility |
| IBM ICU4J | Unicode compression/decompression |
| Apache Log4j | Application logging |
| JUnit 3.x | Unit testing framework |
| JaCoCo | Code coverage analysis |

### Build Configuration

- **Source Encoding**: UTF-8
- **Compiler Source/Target**: Java 1.8
- **Main Class**: `com.community.ComplaintManagementSystem`

### Data Storage

- **Format**: COBOL Copybook fixed-width format (150 characters per record)
- **Storage Location**: `complaints/storage/`
- **Encryption**: DES encryption for sensitive data (summaries)
- **Binary Storage**: Unicode compressed binary format (`complaints.bin`)

## Technical Debt

### 1. TODO/FIXME Comments

| File | Line | Description |
|------|------|-------------|
| `ITAdminFrame.java` | 30 | `// TODO: commenting for testing. uncomment later` - Major functionality disabled |

The `ITAdminFrame` class has its `initComponents()` and `updateStorageInfo()` methods commented out, leaving the IT Admin dashboard non-functional.

### 2. Missing Abstractions/Interfaces

- **No Service Interfaces**: `ComplaintService` and `FileStorageService` are concrete classes without interfaces, making testing and future extensibility difficult
- **No Repository Pattern**: Direct file I/O operations in `FileStorageService` without a proper repository abstraction
- **No DAO Layer**: Data access is tightly coupled with business logic
- **No User/Authentication Interface**: User validation is hardcoded in `LoginFrame`
- **No Storage Strategy Interface**: File storage implementation cannot be easily swapped (e.g., for database storage)

### 3. Tightly Coupled Components

- **View-Service Coupling**: View classes directly instantiate `ComplaintService` rather than receiving it via dependency injection
  ```java
  // In ResidentFrame, EstateManagerFrame, ITAdminFrame:
  private final ComplaintService complaintService = new ComplaintService();
  ```

- **Encryption Hardcoded**: `EncryptionUtil` is directly called from `FileStorageService` and `ComplaintService`

- **Storage Path Hardcoding**: Multiple classes define the same storage paths:
  - `ComplaintService`: `"complaints/storage/main_complaints.txt"`
  - `FileStorageService`: `"complaints/storage/"` 
  - `Codec`: `"complaints/storage/complaints.bin"`
  - These should use `Constants.STORAGE_DIR` consistently

- **COBOL Record Length Duplication**: Record length (145/150 chars) is defined in multiple places with inconsistencies

### 4. Outdated Testing Patterns

- **JUnit 3.x Style Tests**: Tests extend `TestCase` and use JUnit 3 patterns instead of modern JUnit 4/5 annotations
  ```java
  public class ApartmentTest extends TestCase {
      public ApartmentTest(String name) {
          super(name);
      }
  ```

- **Manual Test Execution**: Tests include `main()` methods for manual execution

- **Legacy Vector Usage in Tests**: Tests use `Vector` instead of generic `ArrayList`

- **No Mocking Framework**: Tests create real instances of all dependencies, no use of Mockito or similar

- **Limited Test Coverage**: Missing tests for:
  - View layer components
  - `EncryptionUtil`
  - `AuditLogger`/`ActionAuditLogger`
  - `Codec` class (test code is commented out)

### 5. Code Quality Issues

#### 5.1 Debug Code in Production
Multiple `System.out.println` and `System.err.println` statements left in production code:
- `ComplaintManagementSystem.java` (lines 12, 14)
- `Complaint.java` (lines 95, 123)
- `ComplaintService.java` (lines 81, 98)
- `FileStorageService.java` (lines 131, 135, 168, 183)
- `EstateManagerFrame.java` (line 197)
- `Codec.java` (multiple lines)
- `AuditLogger.java` (line 23)

#### 5.2 Deprecated/Internal API Usage
- `EncryptionUtil.java` uses deprecated internal Sun APIs:
  ```java
  sun.misc.BASE64Encoder
  sun.misc.BASE64Decoder
  ```
  Should use `java.util.Base64` instead (available since Java 8)

#### 5.3 Weak Encryption
- Uses DES algorithm which is considered cryptographically weak
- Key is loaded from properties file in plain text
- Should migrate to AES or other modern encryption standards

#### 5.4 Legacy Collection Usage
- `Codec.java` uses raw `Vector` instead of generic `ArrayList<Complaint>`

#### 5.5 Exception Handling Issues
- `e.printStackTrace()` calls instead of proper logging:
  - `ComplaintManagementSystem.java` (line 22)
  - `Codec.java` (line 278)
  - `FileStorageService.java` (line 228)

#### 5.6 Commented-Out Code
Significant amounts of commented-out code throughout:
- `Complaint.java`: Old `toString()` implementation (lines 52-65)
- `ComplaintService.java`: Old `updateComplaintStatus()` method (lines 121-131), old `saveComplaint()` logic (lines 148-167)
- `FileStorageService.java`: Old `saveComplaint()` and `convertComplaintToString()` methods (lines 69-128), old parsing logic (lines 139-161)
- `LoginFrame.java`: Old validation and login logic (lines 60-121)
- `ITAdminFrame.java`: Most of the class functionality (lines 37-116)
- `Codec.java`: Test `main()` method (lines 221-296)

#### 5.7 Inconsistent COBOL Record Length
- `Complaint.getCOBOLRecordLength()` returns 145
- `FileStorageService.COBOLFields.TOTAL_LENGTH` is 150
- `extractComplaintId()` expects line length of 150
- `Complaint.isValidCOBOLRecord()` validates against `getCOBOLRecordLength()` (145)

#### 5.8 Resource Management
- `FileStorageService.saveComplaint()` uses manual try-finally for resource cleanup instead of try-with-resources
- Some stream operations don't use try-with-resources pattern

#### 5.9 Thread Safety
- `SimpleDateFormat` instances are stored as static fields but are not thread-safe
- Shared mutable state in service classes without synchronization

#### 5.10 Orphaned File
- `src/App.java` appears to be a leftover/orphaned file with just a "Hello, World!" program

### 6. Missing Documentation

- **No README.md**: No project overview or setup instructions
- **No Javadoc**: Limited or no Javadoc comments on public APIs
- **No API Documentation**: Service methods lack proper documentation
- **No Configuration Guide**: No documentation for `environment.properties` or `log4j.properties`
- **No User Guide**: No documentation for end users
- **No Deployment Guide**: No instructions for building and deploying the application
- **Incomplete COBOL Format Documentation**: COBOL copybook format documented in comments but incomplete and inconsistent

### 7. Security Concerns

- **Hardcoded User IDs**: Special user IDs (EMUSR, ITUSR) are hardcoded
- **No Password Authentication**: Users can login with just a user ID
- **Encryption Key in Properties File**: Sensitive key stored in `environment.properties` (appears to contain sensitive data in the key value)
- **DES Encryption**: Using outdated encryption algorithm

### 8. Additional Issues

- **No Input Sanitization**: User input is not sanitized before storage
- **No Logging Levels in UI**: Log level configuration only in properties file
- **Mixed Build Systems**: Both Maven (pom.xml) and Ant (build.xml) configured
- **Empty Dependencies Section**: `pom.xml` has empty dependencies section despite requiring Guava, ICU4J, and Log4j
- **No CI/CD Configuration**: No continuous integration configuration files

## Recommendations

### High Priority
1. Fix COBOL record length inconsistency (145 vs 150)
2. Replace `sun.misc.BASE64Encoder/Decoder` with `java.util.Base64`
3. Remove all `System.out.println` debugging statements
4. Clean up commented-out code
5. Complete the `pom.xml` dependencies section
6. Fix `ITAdminFrame` by uncommenting disabled functionality or removing if not needed

### Medium Priority
1. Introduce service interfaces for better testability
2. Implement dependency injection
3. Upgrade tests to JUnit 4/5 with mocking framework
4. Replace DES with AES encryption
5. Add proper error handling and logging
6. Consolidate constants (storage paths, record lengths)

### Low Priority
1. Add comprehensive Javadoc documentation
2. Create README.md with setup instructions
3. Add CI/CD pipeline configuration
4. Implement proper authentication mechanism
5. Remove orphaned `src/App.java` file
