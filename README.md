# EIP Admin

Enterprise Intelligence Platform（EIP）的后端学习工程。目前提供一个 Spring Boot 应用和 `GET /health` 接口；MySQL、Redis、Qdrant 由 Docker Compose 单独运行。`/health` 只验证应用的 HTTP 接口，不代表三个依赖服务已经连通。

## 环境要求

- Java 25（`java -version` 和 `mvn -version` 均应显示 Java 25）
- Maven、Docker Desktop（包含 Docker Compose）
- 以下命令在 PowerShell 中执行，工作目录为本文件所在的 `eip-admin` 目录

## 首次启动

1. 复制环境变量示例文件，并在新建的 `.env` 中填写本机使用的两个 MySQL 密码。不要把真实密码写回 `.env.example`。

   ```powershell
   Copy-Item .env.example .env
   notepad .env
   ```

2. 启动依赖服务并查看容器状态。

   ```powershell
   docker compose up -d
   docker compose ps
   ```

3. 构建并以 `dev` Profile 启动应用。此终端需要保持运行。

   ```powershell
   mvn clean package
   java -jar .\target\eip-admin-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
   ```

`dev` Profile 默认使用 `8081` 端口；可以通过 `SERVER_PORT` 环境变量覆盖。不启用 `dev` Profile 时，`application-dev.yaml` 不会生效。

## 验证

在另一个 PowerShell 终端中执行：

```powershell
Invoke-RestMethod http://127.0.0.1:8081/health
docker compose exec redis redis-cli ping
docker compose exec mysql mysql --user=eip --password --database=eip --execute="SELECT 1;"
Invoke-RestMethod http://127.0.0.1:6333/healthz
```

预期分别得到 `status = UP`、`PONG`、查询值 `1`，以及 Qdrant 的成功健康响应。MySQL 命令会提示输入 `.env` 中的 `MYSQL_PASSWORD`，输入时不会显示字符。当前 Compose 只为 Redis 配置了容器级 `healthcheck`；MySQL 和 Qdrant 应以上述实际请求验证，不能仅凭 `docker compose ps` 中的 `running` 判断可用。

## 本机端口与数据

| 服务 | 本机端口 | 容器端口 | 数据卷 |
| --- | --- | --- | --- |
| MySQL | `127.0.0.1:3307` | `3306` | `mysql_data` |
| Redis | `127.0.0.1:6379` | `6379` | `redis_data` |
| Qdrant HTTP | `127.0.0.1:6333` | `6333` | `qdrant_data` |
| Qdrant gRPC | `127.0.0.1:6334` | `6334` | `qdrant_data` |

Redis 启用了 AOF 持久化。停止应用时在运行它的终端按 `Ctrl+C`；停止依赖服务时执行 `docker compose down`。不要在保留练习数据时使用 `docker compose down -v`，因为 `-v` 会删除数据卷。

`.env` 是本机配置，已被 Git 忽略；仓库只保留不含密码的 `.env.example`。不要提交真实密码、Token 或 API Key。
