# Payslip Gen

Spring Boot application for managing employees, users, payslips, South African payroll deductions, and payslip PDF downloads.

## Features

- Role-based login with seeded administrator account
- Employee management
- Payslip capture, editing, status tracking, and PDF download
- Dashboard totals for employees and payslip statuses
- Admin-editable company name and address for payslip output
- South African PAYE and UIF calculation support for the 2027 tax year
- Local H2 profile for development and MySQL configuration for normal runs

## Tech Stack

- Java 17
- Spring Boot 3.3
- Maven
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL and H2
- OpenHTMLToPDF

## Project Structure

```text
src/main/java/com/payslipgen/payslip/
  config/        Application configuration and seed data
  controller/    MVC controllers
  dto/           Form and dashboard DTOs
  entity/        JPA entities
  enums/         Role and payslip status enums
  repository/    Spring Data repositories
  security/      User details and security helpers
  service/       Business and PDF services
  util/          Formatting utilities

src/main/resources/
  templates/     Thymeleaf views
  static/css/    Application styles
```

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- MySQL 8 for the default profile

## Configuration

The default configuration uses MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/payslip_management?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Johannesburg
spring.datasource.username=root
spring.datasource.password=password
```

For local development without MySQL, use the `local` profile. It runs against an in-memory H2 database.

## Run Locally

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Then open:

```text
http://localhost:8080
```

Seeded admin login:

```text
Username: admin
Password: admin123
```

## Test

```powershell
mvn test
```

## Build

```powershell
mvn clean package
```

The packaged application is written to `target/`.
