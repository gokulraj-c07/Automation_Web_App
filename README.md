# Project - Spring Boot Authentication Application

## Overview

This is a Spring Boot web application that provides user authentication features including signup, login, and password recovery. The application uses a MySQL database for persistent data storage and includes Spring Security for authentication and authorization.

## Features

- User Registration/Signup
- User Login
- Forgot Password functionality
- Session management
- Responsive web interface with HTML templates
- Input validation using JavaScript

## Prerequisites

Before running the project, ensure you have the following installed:

### System Requirements

- **Java Development Kit (JDK)**: Version 17 or higher
- **Maven**: Version 3.6.0 or higher
- **MySQL**: Version 5.7 or higher
- **Git** (optional, for cloning the repository)
- **Windows OS** (application includes Windows browser launcher)

### Installation

1. **Download and Install JDK 17**
   - Download from [Oracle JDK 17](https://www.oracle.com/java/technologies/downloads/#java17) or [OpenJDK](https://jdk.java.net/17/)
   - Set the `JAVA_HOME` environment variable
   - Verify installation: `java -version`

2. **Download and Install Maven**
   - Download from [Apache Maven](https://maven.apache.org/download.cgi)
   - Extract to a location (e.g., `C:\Maven`)
   - Add Maven `bin` folder to `PATH` environment variable
   - Verify installation: `mvn -version`

3. **Download and Install MySQL**
   - Download from [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)
   - Install MySQL Server
   - Note the port (default: 3306) and root password

## Project Structure

```
project/
├── src/
│   ├── main/
│   │   ├── java/com/functions/project/
│   │   │   ├── controller/          # REST controllers (AuthController, MainController)
│   │   │   ├── models/              # Entity classes (User)
│   │   │   ├── services/            # Business logic (UserService)
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── BrowserLauncher.java # Auto-launches browser on startup
│   │   │   └── ProjectApplication.java
│   │   └── resources/
│   │       ├── application.properties  # Configuration file
│   │       ├── templates/              # Thymeleaf HTML templates
│   │       └── static/                 # CSS, JavaScript, media files
│   └── test/                        # Unit tests
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## Configuration

### 1. Database Configuration

Before running the application, configure the MySQL database connection in `application.properties`:

**File**: `src/main/resources/application.properties`

```properties
# Application name
spring.application.name=project

# Database connection
spring.datasource.url=jdbc:mysql://localhost:3306/project_db
spring.datasource.username=root
spring.datasource.password=your_password_here
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Thymeleaf configuration
spring.thymeleaf.cache=false
```

#### Database Setup Steps:

1. **Create the database:**
   ```sql
   CREATE DATABASE project_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. **Create MySQL user (optional but recommended):**
   ```sql
   CREATE USER 'project_user'@'localhost' IDENTIFIED BY 'secure_password_here';
   GRANT ALL PRIVILEGES ON project_db.* TO 'project_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Update application.properties:**
   - Replace `localhost:3306` with your MySQL server address if it's on a different machine
   - Replace `root` with the database username
   - Replace `your_password_here` with the actual password

### 2. Application Properties Configuration

| Property | Description | Default |
|----------|-------------|---------|
| `spring.datasource.url` | MySQL connection URL | `jdbc:mysql://localhost:3306/project_db` |
| `spring.datasource.username` | Database username | `root` |
| `spring.datasource.password` | Database password | (must be set) |
| `spring.jpa.hibernate.ddl-auto` | Auto-create/update schema | `update` |
| `spring.jpa.show-sql` | Log SQL queries | `true` |
| `spring.thymeleaf.cache` | Cache Thymeleaf templates | `false` |

**Note**: Never commit credentials to version control. Consider using environment variables for sensitive data.

## Building the Project

### 1. Clean and Build

```bash
# Navigate to project directory
cd c:\Users\ADMIN\Documents\1_Webapplications\project

# Clean previous builds and compile
.\mvnw clean compile
```

### 2. Build with Maven

```bash
# Build the project (creates JAR file in target/ directory)
.\mvnw clean package
```

### 3. Skip Tests (optional)

```bash
# Build without running tests
.\mvnw clean package -DskipTests
```

## Running the Project

### Method 1: Using Maven (Recommended during Development)

```bash
# Navigate to project directory
cd c:\Users\ADMIN\Documents\1_Webapplications\project

# Run the application
.\mvnw spring-boot:run
```

Expected output:
```
...
Opening browser: http://localhost:8080
...
```

### Method 2: Using Java (After Building)

```bash
# Navigate to project directory
cd c:\Users\ADMIN\Documents\1_Webapplications\project

# Build the project
.\mvnw clean package

# Run the JAR file
java -jar target/project-0.0.1-SNAPSHOT.jar
```

### Method 3: Using IDE (IntelliJ IDEA / Eclipse / VS Code)

1. Open the project in your IDE
2. Right-click on `ProjectApplication.java`
3. Select "Run" or "Run As" → "Java Application"
4. Or use the IDE's built-in run button

## Accessing the Application

Once the application is running, a browser window will automatically open to:

```
http://localhost:8080
```

### Available Pages:

- **Login Page**: `http://localhost:8080/auth/login`
- **Signup Page**: `http://localhost:8080/auth/signup`
- **Forgot Password Page**: `http://localhost:8080/auth/forgot-password`
- **Home Page**: `http://localhost:8080/` (requires login)

## Troubleshooting

### Common Issues

1. **"Could not connect to database"**
   - Verify MySQL is running
   - Check database connection URL in `application.properties`
   - Ensure username and password are correct
   - Verify the database exists: `SHOW DATABASES;`

2. **"Port 8080 is already in use"**
   - Change the port in `application.properties`:
     ```properties
     server.port=8081
     ```
   - Or kill the process using port 8080

3. **"Maven command not found"**
   - Ensure Maven is installed and added to PATH
   - Verify: `mvn -version`
   - Restart terminal after adding to PATH

4. **"Java version mismatch"**
   - Ensure JDK 17+ is installed
   - Verify: `java -version`
   - Update `JAVA_HOME` environment variable

5. **"Cannot open browser automatically"**
   - The automatic browser launcher only works on Windows
   - Manually navigate to `http://localhost:8080`
   - Or disable browser launcher in `BrowserLauncher.java`

## Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Spring Boot | 4.0.6 | Web framework |
| Spring Data JPA | Latest | ORM and database access |
| Spring Security | Latest | Authentication & authorization |
| Thymeleaf | Latest | Template engine |
| MySQL | 5.7+ | Database |
| Lombok | Latest | Boilerplate reduction |
| Java | 17 | Programming language |

## Dependencies

Main dependencies (from pom.xml):

- `spring-boot-starter-data-jpa` - Data access layer
- `spring-boot-starter-web` - Web application support
- `spring-boot-starter-thymeleaf` - Template engine
- `spring-boot-starter-security` - Authentication and security
- `mysql-connector-j` - MySQL JDBC driver
- `lombok` - Reduces boilerplate code

## Development Notes

### Modifying Templates

HTML templates are located in:
```
src/main/resources/templates/
```

Thymeleaf is configured with caching disabled (`spring.thymeleaf.cache=false`) for development, so changes are reflected immediately on refresh.

### Adding New Features

1. **Add new entity**: Create class in `models/` package
2. **Add repository**: Extend `JpaRepository` in `repository/` package
3. **Add service**: Create service class in `services/` package
4. **Add controller**: Create controller in `controller/` package
5. **Add template**: Create HTML file in `templates/` folder

### Database Schema

The application uses Hibernate's `ddl-auto=update` setting, which:
- Creates tables if they don't exist
- Updates schema on entity changes
- **Does not delete columns** (safe for development)

For production, use `ddl-auto=validate` instead.

## Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=ProjectApplicationTests
```

## Production Deployment

For production deployment:

1. **Change Hibernate configuration**:
   ```properties
   spring.jpa.hibernate.ddl-auto=validate
   ```

2. **Disable debug logging**:
   ```properties
   spring.jpa.show-sql=false
   ```

3. **Enable caching**:
   ```properties
   spring.thymeleaf.cache=true
   ```

4. **Use environment variables for credentials** (never hardcode passwords)

5. **Build standalone JAR**:
   ```bash
   mvn clean package -DskipTests
   ```

## Support & Documentation

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA Guide](https://spring.io/projects/spring-data-jpa)
- [Thymeleaf Documentation](https://www.thymeleaf.org/)
- [MySQL Documentation](https://dev.mysql.com/doc/)
- [Maven Documentation](https://maven.apache.org/guides/)

## License

This project is provided as-is for educational and development purposes.

---

**Last Updated**: May 30, 2026
