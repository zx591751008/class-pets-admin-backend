# class-pets-admin-backend

独立运营后台后端（B 方案），用于：
- 管理员登录
- 教师账号监管（禁用/启用、续期）
- 激活码批量生成与管理
- 操作审计

## 运行

```bash
mvn spring-boot:run
```

默认端口：`8081`

## 关键配置

- `DB_USERNAME` / `DB_PASSWORD`
- `ADMIN_JWT_SECRET`（必须设置强随机串）
- `ADMIN_INIT_USERNAME` / `ADMIN_INIT_PASSWORD`（首次初始化管理员可用）

## Flyway

- 使用独立历史表：`flyway_schema_history_admin`
- 迁移目录：`src/main/resources/db/migration`
