# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Layout

Microbank is a Spring Boot microservices workspace with three services, each a self-contained Maven project: `accounts/`, `cards/` and `loans/`. There is no root (aggregator) POM, so run Maven from inside the service directory.

Stack: Java 21, Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Bean Validation, H2 (in-memory), Lombok. `cards` and `loans` also have Actuator and DevTools.

`accounts` defaults to port 8000, `cards` to 8001 and `loans` to 8002 (override with `SERVER_PORT`). The services do not call each other, and each has its own in-memory database; `mobileNumber` is the only value linking a customer to a card or loan, and nothing checks it across services.

Code shared in shape (`BaseEntity`, exceptions, `GlobalExceptionHandler`, `ErrorResponseDto`, the deserializer) is copied per service, so a fix in one must be repeated in the others.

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
- **Errors:** services throw `ResourceNotFoundException(fieldName, fieldValue)` (the message names the missing field and value, → 404) and `AlreadyExistsException` (→ 400); controllers throw `InvalidRequestException` (→ 400). `exception/GlobalExceptionHandler` maps these and `ConstraintViolationException` to `ErrorResponseDto` (`ResponseDto` is unused), `@RequestBody` validation failures to a field→message map, missing query params, unreadable bodies and wrongly typed params to 400, and everything else to 500.
- **Customer lookup** is a single `GET /customer` taking optional `mobileNumber` and `email` query params; mobile number wins if both are sent, and neither is a 400. Controllers are `@Validated`, so constraints on `@RequestParam`s raise `ConstraintViolationException`. Deletes are `DELETE /customer/{id}` and `DELETE /customer?mobileNumber=`, both of which check existence first. The `mobileNumber` param on the latter is validated as 10 digits (400 otherwise).
- **Auditing:** `@EnableJpaAuditing(auditorAwareRef = "auditAwareImpl")` on `AccountsApplication`; `BaseEntity` uses `AuditingEntityListener`, and `audit/AuditAwareImpl` returns the fixed auditor `microbank_accounts` (no security context yet).

## Architecture of `cards`

Same layering and conventions as `accounts`, base package `com.microbank.cards`, a single `Card` entity and the auditor `microbank_cards`.

- **One card per mobile number** (unique). All lookups, updates and deletes go by `mobileNumber`: `POST /card`, and `GET`/`PUT`/`DELETE /card?mobileNumber=`.
- `cardNumber` (random 16 digits), `amountUsed` and `availableAmount` are set by the service on create. Updates cannot change the mobile or card number, and reject `amountUsed` above `totalLimit`.
- A missing required query param and an unreadable request body return 400.

## Architecture of `loans`

Mirrors `cards` (base package `com.microbank.loans`, endpoints at `/loan`, one loan per mobile number, auditor `microbank_loans`), with `totalLoan`, `amountPaid` and `outstandingAmount`. Unlike `cardNumber`, `loanNumber` is supplied by the client on create (12 digits, unique; a duplicate is an `AlreadyExistsException`) and cannot be changed by update.

In `cards` and `loans`, amounts are `BigDecimal` with `decimal(19,2)` columns (compare with `compareTo`). Every `BigDecimal` request field has `@Digits(integer = 17, fraction = 2)` and `@JsonDeserialize(using = NumericBigDecimalDeserializer.class)` (`validation` package), so only JSON numbers are accepted. Add both to any new amount field.

## Schema

Tables come from two sources: `src/main/resources/schema.sql` and Hibernate (`ddl-auto: update`) working from the entities. Keep both in step when changing a mapping. `schema.sql` creates the tables, then Hibernate **alters column types** to match the entities (for example `created_by` becomes `varchar(255)`, `created_at` `timestamp(6)`, and `accounts.balance` `numeric(38,2)`). So a length or precision set only in `schema.sql` is not enforced at runtime; declare it on the entity's `@Column` too.

## Known problems (as of 2026-12-08)

- All services: the catch-all turns client errors into 500 (unsupported method, unknown path) and returns the raw exception message.
