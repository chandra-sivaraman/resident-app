# Residential Complaint Management System

## Overview

The **Residential Complaint Management System** (resident-app) is a comprehensive Java-based desktop application designed to streamline the management of residential complaints within apartment communities. This system provides a user-friendly interface for residents to submit complaints, estate managers to track and resolve issues, and IT administrators to oversee the entire system.

### Key Features

- **Role-Based Access Control**: Separate interfaces for Residents, Estate Managers, and IT Administrators
- **Complaint Management**: Create, track, update, and resolve resident complaints
- **Secure Authentication**: Encrypted user credentials and secure login system
- **Audit Logging**: Comprehensive action logging for compliance and tracking
- **File Storage**: Persistent storage of complaint data with file-based backend
- **Swing GUI**: Native desktop interface with system look-and-feel integration

### Target Users

- **Residents**: Submit and track their complaints
- **Estate Managers**: Review, manage, and resolve complaints
- **IT Administrators**: System administration and user management

---

## Technical Stack

### Core Technologies

| Component | Technology | Version/Details |
|-----------|-----------|-----------------|
| **Programming Language** | Java | 1.8 (Java 8) |
| **Build Systems** | Maven | Primary dependency management |
| | Apache Ant | Build automation and task execution |
| **GUI Framework** | Java Swing | Desktop UI components |
| **Testing Framework** | JUnit | Unit and integration testing |
| **Code Coverage** | JaCoCo | Test coverage analysis and reporting |
| **Logging** | Apache Log4j | Application logging framework |

### Build Configuration Files

- **pom.xml**: Maven project configuration and dependency management
- **build.xml**: Ant build script with comprehensive build targets

### Application Architecture

#### Main Entry Point
- **Class**: `com.community.ComplaintManagementSystem`
- **Package**: `com.community`
- **Method**: `public static void main(String[] args)`

#### Core Packages

1. **com.community.model**
   - `Apartment.java`: Apartment entity model
   - `Complaint.java`: Complaint entity with status tracking
   - `Resident.java`: Resident user model

2. **com.community.service**
   - `ComplaintService.java`: Business logic for complaint operations
   - `FileStorageService.java`: Persistent data storage service

3. **com.community.security**
   - `EncryptionUtil.java`: Security utilities for password encryption

4. **com.community.view**
   - `LoginFrame.java`: User authentication interface
   - `ResidentFrame.java`: Resident-specific UI
   - `EstateManagerFrame.java`: Estate manager interface
   - `ITAdminFrame.java`: Administrator interface
   - `ComplaintTableModel.java`: Data model for complaint tables

5. **com.community.util**
   - `Codec.java`: Encoding/decoding utilities
   - `AuditLogger.java`: System audit logging
   - `ActionAuditLogger.java`: User action logging

#### Testing Structure

- **Test Package**: `com.community.*` (mirrors main package structure)
- **Test Files**:
  - `ComplaintServiceTest.java`
  - `FileStorageServiceTest.java`
  - `ApartmentTest.java`
  - `ComplaintTest.java`

---

## Build Steps

The project supports both **Maven** and **Apache Ant** build systems. Below are detailed instructions for both.

### Prerequisites

Before building the application, ensure you have:

1. **Java Development Kit (JDK) 1.8 or higher**
   ```bash
   java -version
   javac -version
   ```

2. **Apache Maven** (for Maven builds)
   ```bash
   mvn --version
   ```

3. **Apache Ant** (for Ant builds)
   ```bash
   ant -version
   ```

4. **Required Dependencies**
   - JUnit 4.x (for testing)
   - JaCoCo (for code coverage)
   - Apache Log4j (for logging)

### Building with Apache Ant

Apache Ant provides fine-grained control over the build process with multiple targets.

#### 1. Clean Build Artifacts

Remove all previously compiled classes, test reports, and distribution files:

```bash
ant clean
```

**What it does:**
- Deletes `build/` directory (compiled classes)
- Deletes `test-reports/` directory
- Deletes `coverage-reports/` directory
- Deletes `dist/` directory (JAR files)

#### 2. Initialize Build Environment

Create necessary directories for the build process:

```bash
ant init
```

**What it does:**
- Creates `build/` directory for compiled classes
- Creates `test-reports/` directory for test results
- Creates `coverage-reports/` directory for coverage analysis
- Creates `dist/` directory for distribution files
- Creates `complaints/storage/` directory for application data
- Creates `logs/` directory for application logs

#### 3. Compile Source Code

Compile the main application source code:

```bash
ant compile
```

**What it does:**
- Compiles all Java source files from `src/main/java/`
- Outputs compiled `.class` files to `build/` directory
- Copies resource files (`.properties`) from `src/resources/` to `build/`
- Includes debug symbols for troubleshooting
- **Dependencies**: Automatically runs `init` target first

#### 4. Compile Test Code

Compile the test source code:

```bash
ant compile-tests
```

**What it does:**
- Compiles all test Java files from `src/test/java/`
- Outputs compiled test classes to `build/test/` directory
- Includes main classes and test dependencies in classpath
- **Dependencies**: Automatically runs `compile` target first

#### 5. Run Tests with Coverage

Execute all unit tests and generate code coverage reports:

```bash
ant coverage
```

**What it does:**
- Runs all JUnit test classes matching `**/*Test.java` pattern
- Collects code coverage data using JaCoCo
- Generates XML and plain text test reports in `test-reports/`
- Generates HTML coverage report in `coverage-reports/report/`
- Prints test summary to console
- **Dependencies**: Automatically runs `compile-tests` target first

**View Coverage Report:**
```bash
# Open the HTML report in a browser
open coverage-reports/report/index.html  # macOS
xdg-open coverage-reports/report/index.html  # Linux
```

#### 6. Package Application (Create JAR)

Create an executable JAR file with all dependencies:

```bash
ant jar
```

**What it does:**
- Creates a manifest file with Main-Class attribute
- Packages compiled classes into a JAR file
- Bundles all library dependencies into the JAR
- Outputs to `dist/ResidentialComplaintSystem.jar`
- **Dependencies**: Automatically runs `compile` target first

#### 7. Run the Application

Execute the packaged application:

```bash
ant run
```

**What it does:**
- Executes the JAR file created by the `jar` target
- Launches the Complaint Management System GUI
- Loads configuration from `src/resources/`
- **Dependencies**: Automatically runs `jar` target first

#### 8. Complete Build Cycle

To perform a complete clean build, test, and package:

```bash
ant clean init compile compile-tests coverage jar
```

Or simply:

```bash
ant clean jar
```

### Building with Maven

Maven provides a standardized build lifecycle.

#### 1. Clean Build Artifacts

```bash
mvn clean
```

#### 2. Compile Source Code

```bash
mvn compile
```

#### 3. Run Tests

```bash
mvn test
```

#### 4. Package Application

```bash
mvn package
```

This creates a JAR file in the `target/` directory.

#### 5. Complete Build Cycle

```bash
mvn clean package
```

### Build Validation

After building, validate the build artifacts:

#### Verify JAR Creation

```bash
ls -lh dist/ResidentialComplaintSystem.jar
```

#### Verify JAR Contents

```bash
jar -tf dist/ResidentialComplaintSystem.jar | head -20
```

#### Verify Main Class

```bash
jar -xf dist/ResidentialComplaintSystem.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF
```

Should show:
```
Main-Class: com.community.ComplaintManagementSystem
```

#### Test the Application

```bash
java -jar dist/ResidentialComplaintSystem.jar
```

---

## Release Steps and Deployment Procedures

### Pre-Release Checklist

Before creating a release, ensure the following:

1. **Code Quality Checks**
   ```bash
   # Run full test suite
   ant coverage
   
   # Verify all tests pass
   # Check coverage reports meet minimum threshold (e.g., 80%)
   ```

2. **Build Verification**
   ```bash
   # Clean build from scratch
   ant clean jar
   
   # Verify JAR is created successfully
   ls -lh dist/ResidentialComplaintSystem.jar
   ```

3. **Functional Testing**
   ```bash
   # Run the application manually
   ant run
   
   # Test critical paths:
   # - Login functionality
   # - Complaint creation
   # - Complaint management
   # - User role switching
   ```

4. **Documentation Review**
   - Ensure README is up-to-date
   - Verify all configuration files are documented
   - Update CHANGELOG with release notes

5. **Version Management**
   - Update version in `pom.xml`
   - Tag the release in version control
   ```bash
   git tag -a v1.0.0 -m "Release version 1.0.0"
   git push origin v1.0.0
   ```

### Release Build Process

#### Step 1: Prepare Release Environment

```bash
# Ensure clean working directory
git status

# Pull latest changes
git pull origin main

# Create release branch (optional)
git checkout -b release/v1.0.0
```

#### Step 2: Build Release Artifacts

```bash
# Clean all previous builds
ant clean

# Run comprehensive build with tests and coverage
ant init compile compile-tests coverage jar

# Verify build success
echo $?  # Should output 0
```

#### Step 3: Create Distribution Package

```bash
# Create release directory
mkdir -p releases/v1.0.0

# Copy JAR file
cp dist/ResidentialComplaintSystem.jar releases/v1.0.0/

# Copy configuration files
cp -r src/resources/ releases/v1.0.0/config/

# Create necessary runtime directories
mkdir -p releases/v1.0.0/complaints/storage
mkdir -p releases/v1.0.0/logs

# Copy documentation
cp product.md releases/v1.0.0/
cp README.md releases/v1.0.0/ 2>/dev/null || echo "README not found"

# Create release notes
cat > releases/v1.0.0/RELEASE_NOTES.txt << EOF
Residential Complaint Management System - Version 1.0.0
Release Date: $(date +%Y-%m-%d)

Features:
- Role-based access control
- Complaint management workflow
- Secure authentication
- Audit logging
- File-based storage

Requirements:
- Java Runtime Environment (JRE) 1.8 or higher

Installation:
1. Extract all files to installation directory
2. Ensure Java 1.8+ is installed
3. Run: java -jar ResidentialComplaintSystem.jar

EOF
```

#### Step 4: Package for Distribution

```bash
# Create ZIP archive
cd releases
zip -r ResidentialComplaintSystem-v1.0.0.zip v1.0.0/

# Create TAR.GZ archive (for Unix/Linux)
tar -czf ResidentialComplaintSystem-v1.0.0.tar.gz v1.0.0/

# Verify archives
ls -lh *.zip *.tar.gz
```

#### Step 5: Generate Checksums

```bash
# Generate MD5 checksums
md5sum ResidentialComplaintSystem-v1.0.0.zip > ResidentialComplaintSystem-v1.0.0.zip.md5
md5sum ResidentialComplaintSystem-v1.0.0.tar.gz > ResidentialComplaintSystem-v1.0.0.tar.gz.md5

# Generate SHA256 checksums
sha256sum ResidentialComplaintSystem-v1.0.0.zip > ResidentialComplaintSystem-v1.0.0.zip.sha256
sha256sum ResidentialComplaintSystem-v1.0.0.tar.gz > ResidentialComplaintSystem-v1.0.0.tar.gz.sha256
```

### Deployment Procedures

#### Desktop Deployment (End Users)

**For Windows Users:**

1. Download the release ZIP file
2. Extract to desired location (e.g., `C:\Program Files\ResidentialComplaintSystem\`)
3. Ensure Java 1.8+ is installed
4. Double-click `ResidentialComplaintSystem.jar` or run:
   ```cmd
   java -jar ResidentialComplaintSystem.jar
   ```

**For macOS/Linux Users:**

1. Download the release TAR.GZ file
2. Extract to desired location:
   ```bash
   tar -xzf ResidentialComplaintSystem-v1.0.0.tar.gz -C /opt/
   cd /opt/v1.0.0
   ```
3. Ensure Java 1.8+ is installed:
   ```bash
   java -version
   ```
4. Run the application:
   ```bash
   java -jar ResidentialComplaintSystem.jar
   ```
5. (Optional) Create desktop launcher:
   ```bash
   cat > ~/Desktop/complaint-system.sh << 'EOF'
   #!/bin/bash
   cd /opt/v1.0.0
   java -jar ResidentialComplaintSystem.jar
   EOF
   chmod +x ~/Desktop/complaint-system.sh
   ```

#### Enterprise Deployment

**Centralized Installation:**

1. **Network Share Deployment**
   ```bash
   # Copy to network share
   cp -r v1.0.0/ /mnt/network-share/applications/complaint-system/
   
   # Users run from network location
   java -jar /mnt/network-share/applications/complaint-system/ResidentialComplaintSystem.jar
   ```

2. **Configuration Management**
   ```bash
   # Customize properties for organization
   vi v1.0.0/config/environment.properties
   
   # Set centralized storage location
   # Set logging preferences
   # Configure security settings
   ```

3. **User Access Control**
   - Distribute with read-only permissions
   - Store complaint data in centralized location
   - Configure audit logging to central server

### Post-Deployment Verification

After deployment, verify the installation:

```bash
# Test application launch
java -jar ResidentialComplaintSystem.jar &

# Check log files for errors
tail -f logs/application.log

# Verify data directory creation
ls -la complaints/storage/

# Test basic functionality
# - Login with test credentials
# - Create sample complaint
# - Verify data persistence
```

### Rollback Procedures

If issues are detected after deployment:

1. **Stop the application** (if running)
2. **Backup current data**:
   ```bash
   cp -r complaints/storage/ complaints/storage.backup.$(date +%Y%m%d)
   ```
3. **Restore previous version**:
   ```bash
   # Replace JAR with previous version
   cp ResidentialComplaintSystem.jar.backup ResidentialComplaintSystem.jar
   ```
4. **Verify rollback**:
   ```bash
   java -jar ResidentialComplaintSystem.jar
   ```

### Maintenance and Updates

**Regular Maintenance:**

1. **Monitor log files** for errors or warnings
2. **Backup complaint data** regularly:
   ```bash
   tar -czf complaints-backup-$(date +%Y%m%d).tar.gz complaints/
   ```
3. **Review audit logs** for security compliance
4. **Update dependencies** as security patches are released

**Update Process:**

1. Download new version
2. Backup current installation and data
3. Stop application
4. Replace JAR file with new version
5. Review configuration for new settings
6. Restart application
7. Verify functionality

---

## Troubleshooting

### Common Build Issues

**Issue: "javac not found"**
```bash
# Solution: Ensure JDK is installed and JAVA_HOME is set
export JAVA_HOME=/path/to/jdk1.8
export PATH=$JAVA_HOME/bin:$PATH
```

**Issue: "ant: command not found"**
```bash
# Solution: Install Apache Ant
# Ubuntu/Debian:
sudo apt-get install ant

# macOS:
brew install ant
```

**Issue: Test failures**
```bash
# Solution: Check test reports for details
cat test-reports/TEST-*.xml
```

### Common Runtime Issues

**Issue: "UnsatisfiedLinkError" or GUI not displaying**
- Ensure X11 or display server is available
- For headless servers, use Xvfb

**Issue: "ClassNotFoundException: org.apache.log4j.Logger"**
- Ensure log4j JAR is included in distribution
- Verify JAR packaging includes all dependencies

**Issue: Data not persisting**
- Check write permissions on `complaints/storage/` directory
- Verify disk space availability

---

## Support and Contribution

For issues, feature requests, or contributions, please contact the development team or submit through the appropriate channels.

**Project Repository**: resident-app  
**Owner**: chandra-sivaraman  
**Version**: 1.0-SNAPSHOT
