---
name: aliyun-java-mysql-standards
description: Use when creating, planning, reviewing, or modifying Java backend projects that must follow the user's Aliyun/Alibaba-style Java conventions with JDK 21, Spring Boot, MyBatis, Maven, Flyway, and MySQL-backed persistence.
---

# Aliyun Java Backend Standards

## Core Rule

Treat this as the user's house standard for Java backend projects. Prefer JDK 21, Spring Boot 3.x, Maven, MyBatis/MyBatis-Plus, Flyway, JUnit 5, and MySQL-backed persistence unless the current project already has a compatible convention.

For MySQL DDL, audit fields, soft delete fields, association table rules, no business indexes, and no foreign keys, also use `aliyun-mysql-standards`.

Do not silently replace these rules with generic "best practices". If a requested feature conflicts with this standard, explain the conflict and ask before changing the standard.

## Java Project Standards

- Use JDK 21 language/runtime features conservatively; keep code readable for long-lived business systems.
- Use Spring Boot 3.x for the service layer.
- Prefer MyBatis or MyBatis-Plus over JPA when SQL clarity matters.
- Prefer Flyway for database migrations.
- Keep packages by business capability first, then layer: `company`, `security`, `market`, `finance`, `portfolio`, `strategy`, `research`, `report`, `scheduler`.
- Keep controllers thin. Business logic belongs in services; SQL belongs in mapper/XML or repository code.
- Use `BigDecimal` for money, prices, rates, percentages, quantities, and financial calculations. Do not use `double` or `float` for financial values.
- Use `LocalDate` for trading dates and report dates; use `LocalDateTime` for audit and event timestamps.
- Use clear Java names in lower camel case. Use database names in lower snake case.
- Add validation at DTO/request boundaries and keep entity classes aligned with table columns.
- Use constants/enums for status values, market codes, security types, signal types, and delete flags.

## Suggested Backend Stack

- JDK 21
- Spring Boot 3.x
- Maven
- MyBatis or MyBatis-Plus
- MySQL 8
- Flyway
- JUnit 5

## Generation Checklist

When generating a Java backend project, module, entity, mapper, service, or controller:

1. Use the business package boundary first, such as `portfolio` or `market`.
2. Keep DTO/request validation outside persistence entities.
3. Keep SQL explicit and readable.
4. Map MySQL `DECIMAL` fields to `BigDecimal`.
5. Map MySQL `date` fields to `LocalDate`.
6. Map MySQL `datetime` fields to `LocalDateTime`.
7. Generate soft-delete aware reads by filtering `del_flag = 0`.
8. Use `aliyun-mysql-standards` before writing or changing DDL.

## Common Mistakes

- Do not use floating-point types for financial calculations.
- Do not put business logic in controllers.
- Do not let ORM defaults generate schema that violates the MySQL skill.
- Do not mix unrelated business domains into one large service class.
- Do not skip tests for conventions that can be checked automatically.
