# typecoh-gateway 测试与完善指南
### 1.5 完全未实现（文档进阶项）
限流、熔断降级、超时与重试、灰度/金丝雀、流量染色、CORS、敏感数据脱敏、请求大小限制、TokenRelay、TraceId 链路追踪、动态路由、Swagger 文档聚合。
> 结论：**黑名单 key 格式与查询 API、用户信息载体、全链路 header 契约（含 permissions 解析）、编解码对称、JWT 安全（公钥内置 + 删除 HS256 降级）均已修复并通过编译。P0 黑名单阻塞调用、P2 白名单 AntPathMatcher CPU 热点本轮也已改造完成（未编译，待本地验证）。仅剩 1 个 P2（Nacos config import 缺失）。项目未引入测试依赖、无单测（当前选择）。不具备上线条件。**

---

## 二、测试工具清单
### 2.1 必装（开发与构建）

| 工具 | 版本 | 用途 | 本机状态 |
|---|---|---|---|
| JDK | 17（项目编译目标） | 编译运行 | ✅ Java 17 可用（IDEA 自带 Maven 用 JDK17 编译通过） |
| Maven | 3.8+ | 构建/跑测试 | ✅ IDEA 内置：`/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn`（系统 `mvn` 仍未安装） |
| IDE | IDEA | 单测调试 | 已有 `.idea` |
| Docker + Compose | Docker 29.5 / Compose v5.1.4 | 起中间件 | ✅ 已就绪 |

> 构建顺序（gateway 依赖三者）：parent → typecoh-model → typecoh-common → typecoh-gateway。

### 2.2 单元测试（当前 pom 未引入测试依赖，如需单测请先加回 `spring-boot-starter-test`）

| 工具 | 测什么 |
|---|---|
| JUnit 5 + Mockito | `JwtTokenParser.parse`（用 jjwt 签发的 RSA token 验证 claim 解析/过期/篡改）、`UrlWhiteListGlobalFilter.match`、`TokenBlackLIstProvider`、`RedisWhitelistProvider.deserializePaths` |
| `WebTestClient` + `@SpringBootTest(RANDOM_PORT)` | 端到端：白名单放行 / 无 Token 401 / 黑名单 401 / 头透传 |
| `ApplicationContextRunner` | 自动配置条件是否生效 |

### 2.3 集成测试（真实中间件）

| 工具 | 用途 |
|---|---|
| Testcontainers（`testcontainers-redis`，可选） | 单测中拉起真实 Redis，验证黑名单/白名单读写 |
| Postman / Apifox / curl | 手工构造 Bearer Token 打网关，观察状态码与响应头 |
| 一个能签发 JWT 的服务 | 用户服务私钥签发，或本地用 jjwt 生成（测公钥验签） |

### 2.4 进阶功能专项测试（后续补齐时用）

| 工具 | 测什么 |
|---|---|
| JMeter / wrk / k6 | 限流压测：并发打接口，验证 429 触发与阈值 |
| Resilience4j + Actuator | 熔断：模拟下游高失败率，观察 circuit breaker 状态与降级返回 |
| SkyWalking / Zipkin + Micrometer Tracing | TraceId 透传链路 |

---

## 三、Docker 中间件清单

网关运行强依赖 **Nacos（注册/配置）** 与 **Redis（白名单/黑名单）**。

### 3.1 必需的中间件

| 中间件 | 镜像 | 端口 | 被谁用 |
|---|---|---|---|
| Redis | `redis:7-alpine` | 6379 | 白名单缓存拉取、黑名单校验、后续限流令牌桶 |
| Nacos | `nacos/nacos-server:v2.3.2` | 8848 + 9848/9849 | 服务注册发现、动态路由与配置下发 |
| MySQL 8 | `mysql:8.0` | 3306 | Nacos 配置持久化（standalone 可用 Derby 省掉，生产建议 MySQL） |

> 说明：`application.yml` 里 `spring.cloud.nacos.config` 只配了地址、**没有 `spring.config.import: nacos:...`**，配置中心实际没加载。补齐动态路由时需要加这一行。

### 3.2 推荐 docker-compose.yml（放在 gateway 根目录，可直接 `docker compose up -d`）

```yaml
version: "3.8"
services:
  redis:
    image: redis:7-alpine
    container_name: typecoh-redis
    ports:
      - "6379:6379"
    command: redis-server --appendonly yes
    volumes:
      - redis-data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 5s

  nacos:
    image: nacos/nacos-server:v2.3.2
    container_name: typecoh-nacos
    environment:
      MODE: standalone
      SPRING_DATASOURCE_PLATFORM: mysql
      MYSQL_SERVICE_HOST: mysql
      MYSQL_SERVICE_DB_NAME: nacos
      MYSQL_SERVICE_USER: nacos
      MYSQL_SERVICE_PASSWORD: nacos@123
      MYSQL_SERVICE_PORT: 3306
    ports:
      - "8848:8848"
      - "9848:9848"
      - "9849:9849"
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    container_name: typecoh-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root@123
      MYSQL_DATABASE: nacos
      MYSQL_USER: nacos
      MYSQL_PASSWORD: nacos@123
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql

volumes:
  redis-data:
  mysql-data:
```

> Nacos 2.x 必须额外开放 **9848（客户端 gRPC）和 9849（服务端 gRPC）**，只开 8848 会导致注册/配置客户端连不上。首次启动需初始化 Nacos 的 MySQL 表结构（官方 `nacos-mysql.sql`）。

### 3.3 用于验证路由转发的下游（二选一）

- 真实下游：启动 `hesai-biz-kosmo-user` 等 4 个服务并注册到 Nacos（文档路由指向它们）；
- 轻量替代：用 `nginx:alpine` 或 `wiremock/wiremock` 起一个假服务并手动在 Nacos 注册同名实例，验证 `lb://` 转发与 StripPrefix。

---

## 四、按文档逐步完善的建议顺序

1. **~~修 P0（黑名单阻塞调用）~~ 已完成**：已改用 `ReactiveStringRedisTemplate.opsForHash().hasKey()` 返回 `Mono<Boolean>`，`isBlacklisted` 与过滤器全链路 `flatMap` 响应式，不阻塞事件循环线程。仍需确认写入端用 `HSET sit:token:blacklist <tokenId> <value>`（key 不带尾冒号）。
2. **对齐配置（唯一剩余 P2）**：补 `spring.config.import: nacos:`。（JWT 公钥已内置于 yml + 配置类默认值，生产用环境变量 `JWT_PUBLIC_KEY` 覆盖；认证当前强制开启、无开关）
3. **补测试（可选，当前项目未引入测试依赖）**：如需单测，先加回 `spring-boot-starter-test`，再用 JUnit + WebTestClient 覆盖白名单放行、无 Token 401、黑名单 401、头透传、claim 解析。
4. **进阶功能按文档顺序加**：限流（Redis 令牌桶）→ 超时/重试 → CORS → 熔断降级 → 灰度/染色 → 脱敏/大小限制 → TraceId → 动态路由 → 文档聚合。每加一个都配专项测试。
5. **压测验收**：用 k6/JMeter 验证限流 429、熔断降级在高并发下的正确性。

---

## 五、快速起步命令

```bash
# 1) 用 IDEA 内置 Maven（系统未装 mvn）
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
MVN="/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn"

# 2) 依次安装依赖模块（gateway 依赖三者）
cd /Users/typecoh/Desktop/framework
"$MVN" -f typecoh-parent/pom.xml install -DskipTests
"$MVN" -f typecoh-model/pom.xml install -DskipTests
"$MVN" -f typecoh-common/pom.xml install -DskipTests

# 3) 编译 gateway（已验证 BUILD SUCCESS）
"$MVN" -f typecoh-gateway/pom.xml compile

# 4) 起中间件
cd typecoh-gateway && docker compose up -d

# 5) 启动网关（需先准备 JWT 公钥）
JWT_PUBLIC_KEY="<你的RSA公钥base64>" "$MVN" spring-boot:run
```
