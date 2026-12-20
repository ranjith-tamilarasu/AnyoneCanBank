BANKING DIGITAL SERVICES - BACKEND PACKAGE

Target folder:
C:\Projects\BankingProject\app

WHAT THIS PACKAGE CONTAINS
- Customer REST API (CRUD)
- Account REST API (CRUD and customer association)
- Transaction REST API (create and list)
- Spring Data JPA repositories
- PostgreSQL configuration
- Basic request validation
- Health endpoint
- Dockerfile for a later containerization phase

IMPORTANT
This package expects Java 21 and Maven.
It is designed for the Spring Boot 4.2.0 project generated in Spring Initializr.

INSTALL
1. Stop Spring Boot if it is running (Ctrl+C).
2. Back up your existing app/src/main/java/com/banking/api folder if you want to preserve it.
3. Extract this ZIP into:
   C:\Projects\BankingProject\app
   Allow the package's src folder to merge with the existing src folder.
4. Replace app/src/main/resources/application.properties with the one in this package.
5. Replace app/pom.xml with the pom.xml in this package.
6. Start PostgreSQL before starting the backend.

START POSTGRESQL
From the project root C:\Projects\BankingProject, run:
   docker compose -f docker-compose.backend.yml up -d

This requires Docker Desktop to be running.

START BACKEND
From C:\Projects\BankingProject\app:
   .\mvnw.cmd clean spring-boot:run

API BASE URL
   http://localhost:8080

ENDPOINTS
GET    /api/health
GET    /api/customers
GET    /api/customers/{id}
POST   /api/customers
PUT    /api/customers/{id}
DELETE /api/customers/{id}

GET    /api/accounts
GET    /api/accounts/{id}
POST   /api/accounts
PUT    /api/accounts/{id}
DELETE /api/accounts/{id}

GET    /api/transactions
GET    /api/transactions/{id}
POST   /api/transactions

For POST/PUT examples, see API-EXAMPLES.http.

DATABASE
PostgreSQL database: bankingdb
Username: bankinguser
Password: bankingpass
Local port: 5432

These are LOCAL PRACTICE credentials only. Do not use them in production.

NOTE
This is a learning/demo backend, not a real banking system. It does not implement
authentication, authorization, transaction posting/ledger controls, encryption,
or production-grade financial validation. The transaction endpoint records demo
transaction rows only; it does not move money or update account balances.
