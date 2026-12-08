---
name: aliyun-mysql-standards
description: Use when creating, planning, reviewing, or modifying MySQL 8 schemas, Flyway migrations, DDL, table designs, audit fields, soft delete rules, association tables, database reviews, or Java enum constants derived from MySQL column comments.
---

# Aliyun MySQL Standards

## Core Rule

Treat this as the user's house standard for MySQL schema work. Use it for DDL, Flyway migrations, schema reviews, table naming, audit columns, soft delete design, and Java entity/database mapping checks.

Do not replace these rules with generic database best practices. If a requested schema needs indexes, unique constraints, or foreign keys, explain the conflict and ask before overriding this standard.

## MySQL 8 DDL Standards

- Use MySQL 8.
- Use `InnoDB`.
- Use `utf8mb4` and `utf8mb4_0900_ai_ci` unless the existing project has a stricter collation.
- Use lower snake case for table and column names.
- Every table and column must have a Chinese comment.
- Include `id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键'`.
- Keep `id` as the primary key.
- Do not create secondary indexes, business indexes, unique indexes, or foreign key constraints unless the user explicitly overrides this standard.
- Express relationships with `xxx_id bigint(20)` columns and enforce consistency in application/service logic.
- Use `DECIMAL` for money, prices, quantities, ratios, percentages, valuation multiples, and financial values.
- Use `date` for trading dates, report dates, listed dates, and business dates.
- Use `datetime` for audit timestamps and event timestamps.
- Use `del_flag int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]'` for soft delete.

## Standard Business Table Fields

Every normal business table must include these base fields exactly:

```sql
`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
`create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '修改人',
`update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
`del_flag` int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]'
```

Example:

```sql
CREATE TABLE `company` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `company_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '公司编码',
  `company_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '公司名称',
  `market` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '市场',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  `del_flag` int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公司信息表';
```

## Association Table Fields

Association tables still need relationship columns, such as `portfolio_id` and `security_id`. Their standard metadata fields are only:

```sql
`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
`create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
`create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
`del_flag` int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]'
```

Do not add `update_by` or `update_time` to association tables unless the user explicitly asks.

Example:

```sql
CREATE TABLE `portfolio_security` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `portfolio_id` bigint(20) DEFAULT NULL COMMENT '投资组合ID',
  `security_id` bigint(20) DEFAULT NULL COMMENT '标的ID',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `del_flag` int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='投资组合标的关联表';
```

## Enum Generation From Column Comments

When a column comment contains enum data in square brackets, generate or update a global Java enum named `TableColumnEnum`.

Comment format:

```sql
COMMENT '应用类型[web：web应用、mobile：移动应用]'
```

Rules:

- Treat text inside `[]` as enum data.
- Split enum items by `、`.
- Split each enum item into `key` and `value` by Chinese colon `：`; also tolerate English colon `:`.
- The text before `[]` is the business meaning, such as `应用类型`.
- Keep the original column comment in the Java enum group comment.
- Table-specific enum constant format: `TABLE_NAME_COLUMN_NAME_FIELD_VALUE`.
- Common enum constant format: `COLUMN_NAME_FIELD_VALUE`.
- Default value constant format: `TABLE_NAME_COLUMN_NAME_DEFAULT_VALUE`.
- Default value constants are table-specific even when the enum field itself is common.
- Normalize enum constant parts to uppercase snake case.
- Preserve underscores in keys, for example `allow_all` becomes `ALLOW_ALL`.
- Replace other non-Java-identifier separators with `_`.
- If a key is numeric, keep the number, for example `0` becomes suffix `_0`.

Example source fields:

```sql
`app_type` varchar(32) DEFAULT NULL COMMENT '应用类型[web：web应用、mobile：移动应用]',
`enable_state` varchar(32) DEFAULT NULL COMMENT '开启状态[on：开启、off：停用]',
`del_flag` int(11) DEFAULT '0' COMMENT '删除标识[0：未删除、1：已删除]'
```

Generated global enum:

```java
public enum TableColumnEnum {
    /**
     * APP 应用表 app_type 应用类型[web：web应用、mobile：移动应用]
     */
    APP_APP_TYPE_WEB("web", "web应用"),
    APP_APP_TYPE_MOBILE("mobile", "移动应用"),

    /**
     * APP 应用表 enable_state 开启状态[on：开启、off：停用]
     */
    APP_ENABLE_STATE_ON("on", "开启"),
    APP_ENABLE_STATE_OFF("off", "停用"),

    /**
     * 删除状态
     */
    DEL_FLAG_0(0, "未删除"),
    DEL_FLAG_1(1, "已删除");

    private final Object code;
    private final String desc;

    TableColumnEnum(Object code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Object getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
```

Use common enum naming for standard shared fields such as `del_flag`. Use table-specific enum naming for business fields such as `app_type`, `enable_state`, and `more_device_login_strategy`.

If an enum field has a SQL default value, also generate a constant named `TABLE_NAME_COLUMN_NAME_DEFAULT_VALUE`. Its code must be the SQL default value. Its description should use the matching enum description when the default value appears in the bracket data; otherwise use `默认值`. Insert default value constants before the enum constant section's final semicolon.

Example default value constant:

```java
/**
 * APP 应用表 del_flag 默认值
 */
APP_DEL_FLAG_DEFAULT_VALUE(0, "未删除");
```

## Generation Checklist

When generating or reviewing DDL:

1. Confirm whether each table is a normal business table or an association table.
2. Apply the correct base fields exactly.
3. Add Chinese comments to every table and column.
4. Use `PRIMARY KEY (`id`)`.
5. Avoid secondary indexes, unique indexes, and foreign keys.
6. Parse `[]` column comments into `TableColumnEnum` constants when generating Java code.
7. Use soft-delete aware queries by filtering `del_flag = 0`.
8. Keep relationship integrity in application logic and tests.
9. Prefer ordered Flyway migrations for schema changes.

## Common Mistakes

- Do not add `INDEX`, `KEY`, `UNIQUE KEY`, `UNIQUE INDEX`, or `CONSTRAINT ... FOREIGN KEY` because a generic schema design would.
- Do not add update audit fields to association tables by habit.
- Do not omit Chinese comments from obvious columns.
- Do not ignore enum data embedded in comments like `状态[on：开启、off：停用]`.
- Do not generate table-specific names for standard common fields such as `del_flag`.
- Do not store financial values as floating-point types.
- Do not physically delete business rows; set `del_flag = 1`.
