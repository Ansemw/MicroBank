# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Layout

Microbank is a Spring Boot microservices workspace with three services, each a self-contained Maven project: `accounts/`, `cards/` and `loans/`. There is no root (aggregator) POM, so run Maven from inside the service directory.

Stack: Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Bean Validation, H2 (in-memory), Lombok. `cards` and `loans` also have Actuator and DevTools.

`accounts` defaults to port 8000 and `cards` to 8001, `loans` to 8002 (override with `SERVER_PORT`).

## Commands

Run from `accounts/` (the same commands work in `cards/` and `loans/`). In PowerShell use `.\mvnw.cmd` in place of `./mvnw`.

```bash
./mvnw compile
./mvnw spring-boot:run                                  # accounts 8000, cards 8001, loans 8002
./mvnw test
./mvnw test -Dtest=AccountsApplicationTests             # single class
./mvnw test -Dtest=AccountsApplicationTests#contextLoads # single method
./mvnw package
```

No lint or formatting tool is configured. The only test in each service is the context-load smoke test (all pass).

The H2 console is enabled at `/h2-console` (`jdbc:h2:mem:testdb`, user `sa`, empty password).

## Architecture of `accounts`

Base package `com.microbank.accounts`. Requests flow `controller` → `service` interface (`I*Service`) → `service.impl` → `repository`. Controllers are mounted at `/account` and `/customer`.

- **DTOs are records** and entities do not leave the service layer. All conversion goes through the static methods in `util/MappingUtil`, named by target (`toAccountDto`, `toCustomerDto`, `toAccountEntity`, `toCustomerEntity`).
- **Transactions:** service implementations are `@Transactional(readOnly = true)` at class level, so every method that writes (including deletes) needs its own `@Transactional`. `Account.customer` is lazy, so map entities to DTOs inside the service method.
- **Relationship:** `Customer` 1—N `Account`. The cascade (`ALL` plus `orphanRemoval`) is only on `Customer.accounts`, so deleting a customer deletes their accounts but not the reverse. When creating an account, load the existing `Customer` through `CustomerRepository`; do not attach a stub holding only the ID.
- **Identifiers:** `customerId` is database-generated. `Account.accountNumber` is not: the service picks a random 10-digit number and retries while `existsById`. `Customer`'s ID property is `customerId` (not `id`), so `AccountRepository.findByCustomerId` relies on an explicit `@Query`; a derived query would have to be named `findByCustomerCustomerId`. Likewise the entity field is `mobileNumber`, so derived queries must use that name.
- **Errors:** services throw `ResourceNotFoundException(fieldName, fieldValue)` (the message names the missing field and value, → 404) and `AlreadyExistsException` (→ 400); controllers throw `InvalidRequestException` (→ 400). `exception/GlobalExceptionHandler` maps these and `ConstraintViolationException` to `ErrorResponseDto` (`ResponseDto` is unused), `@RequestBody` validation failures to a field→message map, and everything else (including Spring MVC exceptions such as a missing required param) to 500.
- **Customer lookup** is a single `GET /customer` taking optional `mobileNumber` and `email` query params; mobile number wins if both are sent, and neither is a 400. Controllers are `@Validated`, so constraints on `@RequestParam`s raise `ConstraintViolationException`. Deletes are `DELETE /customer/{id}` and `DELETE /customer?mobileNumber=`, both of which check existence first. The `mobileNumber` param on the latter is validated as 10 digits (400 otherwise).
- **Auditing:** `@EnableJpaAuditing(auditorAwareRef = "auditAwareImpl")` on `AccountsApplication`; `BaseEntity` uses `AuditingEntityListener`, and `audit/AuditAwareImpl` returns the fixed auditor `microbank_accounts` (no security context yet).

## Architecture of `cards`

Same layering and conventions as `accounts`, base package `com.microbank.cards`, a single `Card` entity and the auditor `microbank_cards`.

- **One card per mobile number** (unique). All lookups, updates and deletes go by `mobileNumber`: `POST /card`, and `GET`/`PUT`/`DELETE /card?mobileNumber=`.
- `cardNumber` (random 16 digits), `amountUsed` and `availableAmount` are set by the service on create. Updates cannot change the mobile or card number, and reject `amountUsed` above `totalLimit`.
- Unlike `accounts`, a missing required query param returns 400.

## Architecture of `loans`

Mirrors `cards` (base package `com.microbank.loans`, endpoints at `/loan`, one loan per mobile number, auditor `microbank_loans`), with `totalLoan`, `amountPaid` and `outstandingAmount`. `loanNumber` is generated the same way as `Account.accountNumber`, retrying while `existsByLoanNumber`.

## Schema

Tables come from two sources: `src/main/resources/schema.sql` and Hibernate (`ddl-auto: update`) working from the entities. Keep both in step when changing a mapping. `schema.sql` runs first, so its column definitions win. `accounts.balance` is `bigint` while the entity uses `BigDecimal` (account creation sets it to zero), and `created_by` is `varchar(20)`, so auditor names must fit 20 characters.

`application.yaml` is listed in `accounts/.gitignore` but is already tracked by git, so edits to it still appear in commits.

## Known problems (as of 2026-12-02)

- `MissingServletRequestParameterException` (e.g. `DELETE /customer` with no `mobileNumber`) has no handler and falls through to the 500 catch-all.
