# JOSP-SystemTempleJava

## 项目简介

JOSP-SystemTempleJava 是企业级后台管理系统**后端服务**，基于 Spring Boot 4.2.1 + MyBatis-Plus + JWT + Redis 构建，提供用户管理、角色权限管理、部门管理、菜单管理、字典管理、系统配置、登录/操作日志、在线用户、系统监控及仪表盘统计等核心能力。项目采用 RBAC 权限模型，通过 Spring Security + JWT 实现无状态认证，MyBatis-Plus 作为 ORM 框架，Redis 承担缓存与会话存储，主键统一使用 Snowflake 雪花 ID，数据库结构由 Flyway 统一管理，定位为前后端分离架构中的后端 API 服务。

## 系统架构图

```mermaid
graph LR
    User["浏览器 / 客户端"] -->|HTTP / HTTPS| Gateway["网关 / 安全层<br/>Spring Security + JWT Filter + CORS"]
    Gateway --> Controller["应用层 / Controller<br/>REST API"]
    Controller --> Service["业务层 / Service"]
    Service --> MyBatis["数据访问层<br/>MyBatis-Plus"]
    Service --> Redis["Redis<br/>缓存 / 会话 / 在线用户"]
    MyBatis --> MySQL["MySQL 8.0+<br/>业务数据持久化"]
    Service --> Actuator["Actuator<br/>系统监控"]
```

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 核心框架 | Spring Boot | 4.2.1 |
| Java 版本 | OpenJDK | 25 |
| ORM | MyBatis-Plus | 3.5.19 |
| 数据库 | MySQL | 8.0+ |
| 数据库迁移 | Flyway（spring-boot-starter-flyway + flyway-mysql） | 12.11.0（Boot 管理） |
| 连接池 | HikariCP | 跟随 Spring Boot |
| 多数据源 | dynamic-datasource | 4.6.0 |
| 缓存 / 会话 | Redis | 跟随 Spring Boot |
| 认证 / Token | Spring Security + JJWT | 0.13.0 |
| API 文档 | Knife4j | 5.0.0 |
| 工具库 | Hutool | 5.8.48 |
| JSON | FastJSON2 | 2.0.67 |
| Excel 处理 | Apache POI | poi 6.0.1 / poi-ooxml 6.0.1 |
| 代码简化 | Lombok | 1.18.48 |
| 格式化 | Spotless + google-java-format | 2.43.0 |

## 项目结构

```
JOSP-SystemTempleJava/
├── pom.xml                              # Maven 构建配置
├── mvnw / mvnw.cmd                      # Maven Wrapper
├── src/main/java/com/josp/system/
│   ├── JospSystemApplication.java       # 应用入口
│   ├── controller/                      # REST API 控制器（业务接口需认证）
│   ├── service/                         # 业务逻辑接口与实现
│   │   └── impl/                        # Service 实现
│   ├── dao/                             # MyBatis-Plus Mapper 接口
│   ├── entity/                          # 数据库实体
│   ├── dto/                             # 数据传输对象
│   ├── config/                          # Spring / MyBatis-Plus / Redis / CORS 配置
│   ├── security/                        # Spring Security + JWT 认证配置
│   │   ├── config/
│   │   └── jwt/
│   └── common/                          # 公共模块
│       ├── annotation/                  # 操作日志注解
│       ├── aspect/                      # 操作日志 AOP 切面
│       ├── api/                         # 统一响应封装
│       ├── constant/                    # 全局常量
│       ├── exception/                   # 全局异常处理
│       └── utils/                       # 工具类
├── src/main/resources/
│   ├── application.yml                  # 主配置文件
│   ├── banner.txt                       # 启动 Banner
│   ├── db/migration/
│   │   └── V1__init_schema.sql          # Flyway 初始化脚本（建表 + 基础数据）
│   └── mapper/                          # XML Mapper
├── src/test/                            # 单元/集成测试（H2 内存数据库 + Mock Redis）
│   └── resources/                       # application-test.yml / schema-h2.sql / data-h2.sql
├── db/
│   └── database_design.md               # 数据库设计文档
├── LICENSE                              # AGPL-3.0 开源协议
└── README.md                            # 本文件
```

## 安全配置说明

- 公开接口（无需 JWT）：`/api/v1/auth/login`、`/api/v1/auth/register`、`/api/v1/auth/captcha`、Knife4j / Swagger / OpenAPI 文档（`/doc.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/webjars/**`）以及 CORS 预检 `OPTIONS` 请求。
- 其余所有接口（`/api/v1/users/**`、`/api/v1/roles/**`、`/api/v1/dept/**`、`/api/v1/dashboard/**`、`/api/v1/demo/**`、`/api/v1/auth/me`、`/api/v1/auth/logout` 等）默认要求认证：未携带有效 JWT 返回 HTTP 401，控制器同时使用 `@PreAuthorize("isAuthenticated()")` 做方法级兜底。

## 启动方式

### 环境要求

- JDK 25
- Maven 3.9+（或直接使用 `./mvnw`）
- MySQL 8.0+
- Redis 6.0+

### 1. 初始化数据库

数据库结构由 **Flyway** 在应用启动时自动迁移，只需先创建空库：

```sql
CREATE DATABASE IF NOT EXISTS postgraduate
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

启动后 Flyway 会自动执行 `src/main/resources/db/migration/V1__init_schema.sql`（15 张表 + 管理员/菜单/字典等基础数据），并在 `flyway_schema_history` 表中记录版本。

- **已有旧库**（此前用 `db/schema.sql` 手工建过表）：`spring.flyway.baseline-on-migrate=true` 且 `baseline-version=1`，首次启动会自动基线化并跳过 V1，不会重复建表。
- **后续变更**：新增 `V2__xxx.sql`、`V3__xxx.sql` 后重启即可自动执行，勿修改已发布的迁移脚本。
- 相关配置见 `src/main/resources/application.yml` 中 `spring.flyway`；测试 profile 下 `spring.flyway.enabled=false`，测试继续使用 H2 的 `schema-h2.sql` / `data-h2.sql`。

### 2. 配置环境变量 / 应用配置

编辑 `src/main/resources/application.yml`，确认以下连接信息，生产环境通过环境变量注入敏感配置：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `SPRING_DATASOURCE_PASSWORD` | MySQL 密码 | 空（生产环境必须设置） |
| `JWT_SECRET` | JWT 签名密钥（生产环境务必替换为高强度随机值） | 见配置文件 |
| `SPRING_SECURITY_PASSWORD` | Spring Security 默认用户密码 | 空 |

其他配置项：

- `spring.datasource.dynamic.datasource.master.url`（默认库名 `postgraduate`）
- `spring.datasource.dynamic.datasource.master.username`
- `spring.redis.host`、`spring.redis.port`
- `spring.flyway.*`（迁移开关、脚本位置、基线策略）

### 3. 编译并运行

```bash
cd JOSP-SystemTempleJava

# 编译（跳过测试）
./mvnw compile -DskipTests

# 开发启动（自动执行 Flyway 迁移）
./mvnw spring-boot:run

# 打包
./mvnw package -DskipTests

# 运行 JAR
java -jar target/system-1.0.0-SNAPSHOT.jar
```

服务默认运行在 `http://localhost:8081`，API 文档地址为 `http://localhost:8081/api/v1/doc.html`。

> Knife4j 文档路径前缀为 `/api/v1`（`server.servlet.context-path` 未设置时以实际访问为准）。

### 4. 运行测试

```bash
mvn -q test
```

测试使用 H2 内存数据库（`application-test.yml` + `schema-h2.sql` / `data-h2.sql`），Redis 通过 `TestRedisConfig` 与 Mockito 隔离，Flyway 在 test profile 下关闭。包含 Service 单元测试与 `SecurityIntegrationTest` 登录/鉴权集成测试（MockMvc）。

## 开源协议

本项目采用 [GNU Affero General Public License v3.0](https://www.gnu.org/licenses/agpl-3.0.html)（AGPL-3.0）开源协议，详见项目根目录 [LICENSE](LICENSE) 文件。
