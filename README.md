# Insurance Policy Management System

A full-stack web application where customers register, choose an insurance policy, see their premium and file claims, while admins manage policies and approve or reject claims.

!\[CI](https://github.com/Bhavana625/insurance-policy-management/actions/workflows/ci.yml/badge.svg)

## Tech stack

Java 17, Spring Boot 3 (Web, Data JPA, Security, Validation), MySQL, HTML, CSS, JavaScript, JUnit 5, Mockito, H2 (tests only), GitHub Actions.

## Features

**Customer:** register, log in, browse policies, see a personal premium (based on age and policy type), buy a policy, file claims, track claim status.

**Admin:** add policies, stop selling a policy, review all claims, approve or reject with remarks.

**Engineering:**

* Layered architecture: Controller → Service → Repository → MySQL
* OOP: encapsulated entities, `PremiumStrategy` interface, `AbstractPremiumStrategy` template method, one subclass per policy type (polymorphism)
* Collections and streams: `EnumMap` of strategies, stream totals of used coverage
* Custom exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `InvalidOperationException`) handled in one `@RestControllerAdvice`
* Role-based login with Spring Security (HTTP Basic, BCrypt passwords, `ADMIN` and `CUSTOMER` roles)
* JUnit unit tests (premium rules, claim rules with Mockito) and integration tests (full API with MockMvc + H2)
* GitHub Actions runs every test on every push

## Business rules

* Premium = base premium × risk factor. Health: by age band. Life: +3% per year above 18, +1% per year of cover. Vehicle: surcharge under 25 and over 65.
* A customer can't hold two active copies of the same policy.
* Claims are only allowed on active policies, and the total of non-rejected claims can't exceed the cover amount.
* Only pending claims can be approved or rejected.

## Run it locally

**Requirements:** JDK 17, Maven 3.9+, MySQL 8 (or Docker).

1. Start MySQL. Either use your own (user `root`, password `root`) or run `docker compose up -d`. The database `insurance\_db` is created automatically.
Different credentials? Set `DB\_USERNAME` and `DB\_PASSWORD` environment variables.
2. Start the app:

```bash
   mvn spring-boot:run
   ```

3. Open http://localhost:8080
4. Log in as admin with `admin@insurance.com` / `admin123`, or create a customer account.

Run the tests (no MySQL needed, they use H2):

```bash
mvn test
```

## REST API

|Method|Endpoint|Access|Purpose|
|-|-|-|-|
|POST|`/api/auth/register`|Public|Create customer account|
|GET|`/api/auth/me`|Logged in|Current user (used for login)|
|GET|`/api/policies`|Public|Policies on sale|
|GET|`/api/policies/{id}`|Public|One policy|
|GET|`/api/subscriptions/quote/{policyId}`|Customer|Premium for this customer|
|POST|`/api/subscriptions`|Customer|Buy a policy `{ "policyId": 1 }`|
|GET|`/api/subscriptions`|Customer|My policies|
|POST|`/api/claims`|Customer|File claim `{ "subscriptionId": 1, "amount": 5000, "description": "..." }`|
|GET|`/api/claims`|Customer|My claims|
|GET|`/api/admin/policies`|Admin|All policies|
|POST|`/api/admin/policies`|Admin|Add policy|
|PUT|`/api/admin/policies/{id}`|Admin|Edit policy|
|DELETE|`/api/admin/policies/{id}`|Admin|Stop selling policy|
|GET|`/api/admin/claims?status=PENDING`|Admin|Claims, optional filter|
|PUT|`/api/admin/claims/{id}/decision`|Admin|`{ "status": "APPROVED", "remarks": "..." }`|

Try it with curl:

```bash
curl -u admin@insurance.com:admin123 http://localhost:8080/api/admin/claims
```

## Project structure

```
src/main/java/com/insurance
├── InsuranceApplication.java     entry point
├── config/                       SecurityConfig, DataSeeder (admin + sample policies)
├── controller/                   REST endpoints
├── dto/                          request/response records with validation
├── exception/                    custom exceptions + GlobalExceptionHandler
├── model/                        JPA entities and enums
├── repository/                   Spring Data JPA interfaces
├── security/                     CustomUserDetailsService
├── service/                      business logic
│   └── premium/                  premium strategies (OOP showcase)
└── util/                         NumberGenerator
src/main/resources/static         HTML, CSS, JS pages
src/test/java                     JUnit unit + integration tests
.github/workflows/ci.yml          CI pipeline
```

## Database tables

`users` (customers and admins) → `subscriptions` (policies a customer bought) ← `policies`; `claims` belong to a subscription. Hibernate creates them from the entity classes.

