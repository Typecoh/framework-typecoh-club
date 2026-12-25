# typecoh-club-user 用户服务

按 `typecoh-skill` 四模块规范创建的测试用用户服务：**注册 / 登录（JWT RS256 签发）/ 个人信息查询修改 / 退出登录（写网关黑名单）**。
公共能力直接复用框架 `typecoh-common`、`typecoh-model`，不重复创建。

## 模块结构

```
typecoh-club-user
├── typecoh-club-user-api           契约层：UserApi、req/res DTO、UserStatusEnum、错误码
├── typecoh-club-user-infrastructure 基础设施：UserPo(BasePo)、Mapper、Dao、PoService、JWT/黑名单配置属性
├── typecoh-club-user-bizservice    业务层：UserApiService、UserDomainService、Converter、JwtTokenProvider
└── typecoh-club-user-apiserver     启动层：UserApplication、UserController、Mybatis/WebMvc 配置、application.yml、db/user.sql
```

依赖方向：`apiserver → bizservice → infrastructure → api`

## 复用的公共模块内容

| 来源 | 内容 |
| --- | --- |
| `typecoh-model` | `HeadConstants`（JWT claim 名 / 网关透传 Header 名）、`ApiResult`、`VoidResDto`、`ErrorCode`、`TypecohException`、`BasePo`、`TypecohBaseMapper` |
| `typecoh-common` | `UserContext`、`UserContextInterceptor`、`PublicApi`、`WhitelistRedisReporter`、`StringRedisUtil`、`AssertUtil`、`GlobalExceptionHandler`、`DefaultMetaObjectHandler` |

## 接口

| 方法 | 路径 | 说明 | 网关 |
| --- | --- | --- | --- |
| POST | `/api/user/register` | 手机号+密码注册（`@PublicApi`） | 白名单放行 |
| POST | `/api/user/login` | 登录，返回 RS256 JWT（不设 exp，永久有效） | 白名单放行 |
| GET | `/api/user/profile` | 查询当前登录用户信息 | 需 Token |
| PUT | `/api/user/profile` | 修改昵称/邮箱/简介/头像 | 需 Token |
| POST | `/api/user/logout` | 退出登录，把当前 token 的 `jti` 写入 `sit:token:blacklist` | 需 Token |

## 启动前准备

1. 建表（已执行到 `typecoh_user` 库，可重复执行）：
   ```bash
   docker exec -i typecoh-mysql mysql -uroot -p123456 typecoh_user \
     < typecoh-club-user/typecoh-club-user-apiserver/src/main/resources/db/user.sql
   ```
2. 确认框架 `typecoh-common` / `typecoh-model` 最新代码已编译安装到本地仓库（`mvn install`）。
3. 启动 `UserApplication`（端口 `9095`）。
   - 默认连 MySQL `127.0.0.1:3306/typecoh_user`（root/123456）、Redis `127.0.0.1:9379`（密码 123456）。
   - 默认用 `/Users/typecoh/Desktop/framework/keys/jwt-rs256/keystore.jks` 签发（密码见 yml，可用 `JWT_KEYSTORE_PATH` 环境变量覆盖）。
   - 不需要 Nacos 时加环境变量 `NACOS_DISCOVERY_ENABLED=false`；需要网关注册发现时启动 Nacos（默认 `127.0.0.1:8848`）。

## 用网关测试

网关（`framework/typecoh-gateway`）需连同一个 Redis：`REDIS_PORT=9379 REDIS_PASSWORD=123456`。
路由示例（`typecoh-gateway/src/main/resources/application.yml`）：

```yaml
- id: typecoh-club-user-service
  uri: lb://UserService
  predicates:
    - Path=/api/user/**
```

测试流程：

```bash
# 1. 注册（白名单）
curl -X POST http://127.0.0.1:8080/api/user/register \
  -H 'Content-Type: application/json' \
  -d '{"phone":"13800000000","password":"123456","nickname":"测试用户"}'

# 2. 登录（白名单）→ 拿 token
TOKEN=$(curl -s -X POST http://127.0.0.1:8080/api/user/login \
  -H 'Content-Type: application/json' \
  -d '{"phone":"13800000000","password":"123456"}' | jq -r '.data.token')

# 3. 不带 token 访问个人信息 → 网关 401
curl http://127.0.0.1:8080/api/user/profile

# 4. 带 token 访问个人信息 → 网关验签并透传 Header，user 服务还原 UserContext
curl http://127.0.0.1:8080/api/user/profile -H "Authorization: Bearer $TOKEN"

# 5. 登出写黑名单 → 再访问 profile 应 401 TOKEN_BLACKLISTED
curl -X POST http://127.0.0.1:8080/api/user/logout \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d '{}'
curl http://127.0.0.1:8080/api/user/profile -H "Authorization: Bearer $TOKEN"
```
