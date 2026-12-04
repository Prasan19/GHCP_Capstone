<<<<<<< HEAD
# automated-documentation
Automated Documentation Sync using GitHub Copilot Agentic SDLC
=======
# Employee Leave Management

Beginner-friendly Spring Boot scaffold for an employee leave management application.

## Requirements

- Java 17
- Maven
- PostgreSQL

## Local configuration

Set these environment variables before starting the application:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `APP_EMPLOYEE_1_USERNAME`
- `APP_EMPLOYEE_1_PASSWORD`
- `APP_EMPLOYEE_2_USERNAME`
- `APP_EMPLOYEE_2_PASSWORD`

Exactly two in-memory employee identities are supported. Authentication credentials are derived only from these environment variables; the application does not provide employee registration or embedded credentials.

A placeholder configuration example is available in `.env.example`. Do not commit real credentials.

## Run

```shell
mvn spring-boot:run
```
>>>>>>> origin/master
