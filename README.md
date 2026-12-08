# Spring Boot 实验项目

用一条实验记录验证从 HTTP 请求、参数校验、MyBatis 到 MySQL 8 的完整流程。应用首次启动时由 Flyway 建表，后续启动会校验迁移版本。

## 本地启动

准备 JDK 21、Maven 3.9 和 Docker Compose v2。在项目根目录执行以下命令，输入自选的本地数据库密码。同一数据库卷再次启动时使用原密码。

```bash
read -rsp '实验数据库密码: ' DB_PASSWORD && echo
export DB_PASSWORD
docker compose up -d --wait
mvn spring-boot:run
```

打开 http://localhost:8080/ 即可新增和查看实验记录。也可以另开终端，通过接口创建记录并读取最近 50 条有效记录。

```bash
curl -i -X POST http://localhost:8080/api/notes \
  -H 'Content-Type: application/json' -d '{"title":"第一次实验"}'
curl http://localhost:8080/api/notes
```

创建成功返回 HTTP 201。列表按 ID 倒序返回，每项包含 id、title 和 createTime。标题不能为空，最多 120 个字符。

## 验证与停止

在已导出 DB_PASSWORD 的终端运行以下命令，用真实 MySQL 验证创建、读取、软删除过滤及空标题校验。测试写入会在事务结束时回滚。

```bash
mvn -Dtest=NoteFlowIT test
```

在应用终端按 Ctrl+C 停止服务，再执行 `docker compose down` 停止数据库并保留数据卷。默认数据库地址为 127.0.0.1:3307，库名和用户名均为 experiment。连接已有 MySQL 8 时，可通过 DB_URL、DB_USER、DB_PASSWORD 指定连接信息。
