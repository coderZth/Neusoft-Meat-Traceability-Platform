# meat-trace-backend

肉类食品溯源系统后端，基于 Spring Boot 提供登录、企业档案、批次管理、溯源码管理和公开溯源查询接口。核心业务数据使用 MySQL 持久化。

## 技术栈

- Java 17
- Spring Boot 4.1.0
- Spring WebMVC
- Spring JDBC
- Spring Validation
- MySQL Connector/J
- Maven Wrapper

## 目录结构

```text
src/main/java/com/example/meattracebackend
├── common        # 通用响应、角色枚举
├── config        # CORS 配置
├── controller    # REST API 控制器
├── dto           # 请求 DTO
├── entity        # 前后端传输实体/记录
├── service       # 业务服务与 MySQL 操作
└── vo            # 响应 VO

src/main/resources
├── application.yaml
└── db
    ├── schema.sql # 建库建表
    └── seed.sql   # 初始化演示数据
```

## 数据库初始化

默认连接配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/meat_trace_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password:
```

初始化命令：

```bash
mysql -u root < src/main/resources/db/schema.sql
mysql -u root < src/main/resources/db/seed.sql
```

如果 MySQL 有密码：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
mysql -u root -p < src/main/resources/db/seed.sql
```

并同步修改 `src/main/resources/application.yaml`。

## 启动

```bash
./mvnw spring-boot:run
```

默认端口：

```text
http://127.0.0.1:8080
```

根路径会返回服务运行说明：

```bash
curl http://127.0.0.1:8080/
```

## 测试

```bash
./mvnw test
```

## 默认演示账号

用户模块当前为演示级内存实现，没有创建用户表。默认账号：

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 系统管理员 | `admin` | `123456` |
| 养殖企业 | `breeding` | `123456` |
| 屠宰企业 | `slaughter` | `123456` |
| 批发商 | `wholesale` | `123456` |
| 零售商 | `retail` | `123456` |

登录时会校验账号、密码和所选角色是否匹配，并返回演示 Token。

## 数据表

| 表名 | 作用 |
| --- | --- |
| `enterprise` | 企业档案，包括企业类型、联系人、许可证等 |
| `breeding_batch` | 养殖批次，记录动物类型、出栏、检疫等 |
| `slaughter_batch` | 屠宰批次，关联养殖批次 |
| `wholesale_batch` | 批发批次，关联屠宰批次，记录冷链与运输 |
| `retail_batch` | 零售批次，关联批发批次，记录门店、价格、保质期 |
| `trace_code` | 溯源码，绑定零售批次 |
| `import_record` | 批量导入记录 |

## 业务关系

```text
enterprise
  ├─ breeding_batch
  │   └─ slaughter_batch
  │       └─ wholesale_batch
  │           └─ retail_batch
  │               └─ trace_code
```

公开查询接口通过 `trace_code` 找到零售批次，再向上关联批发、屠宰、养殖和企业信息，最终组装完整时间线。

## API 说明

统一响应格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 认证

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 登录 |
| POST | `/api/auth/register` | 注册演示账号 |
| GET | `/api/auth/me` | 根据 Token 获取当前用户 |
| POST | `/api/auth/logout` | 退出登录 |

登录请求示例：

```json
{
  "username": "retail",
  "password": "123456",
  "role": "RETAIL"
}
```

### 企业

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `/api/enterprises` | 企业档案列表 |

### 批次

`type` 支持：

```text
breeding / slaughter / wholesale / retail
```

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `/api/batches/{type}` | 查询批次列表 |
| POST | `/api/batches/{type}` | 新增批次 |
| PUT | `/api/batches/{type}/{code}` | 编辑批次 |
| DELETE | `/api/batches/{type}/{code}` | 作废批次 |
| POST | `/api/batches/{type}/import` | 批量导入批次 |

新增批次请求示例：

```json
{
  "code": "LS20260704003",
  "upstreamCode": "PF20260702004",
  "enterprise": "万家生鲜超市",
  "product": "精品牛肉",
  "date": "2026-07-04",
  "quantity": "200 kg",
  "check": "5 天",
  "next": "待生成"
}
```

### 溯源码

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| GET | `/api/trace/codes` | 查询溯源码列表 |
| POST | `/api/trace/codes` | 为零售批次生成溯源码 |
| DELETE | `/api/trace/codes/{traceCode}` | 作废溯源码 |
| GET | `/api/trace/{traceCode}` | 公开溯源查询 |

生成溯源码请求示例：

```json
{
  "retailBatch": "LS20260704002",
  "product": "精品牛肉",
  "shop": "万家生鲜超市学院路店"
}
```

公开查询示例：

```bash
curl http://127.0.0.1:8080/api/trace/NFTS-20260704-0001
```

## 设计说明

- 批次删除采用软删除，将状态更新为 `VOID`。
- 生成溯源码时会检查同一个零售批次是否已经存在未作废溯源码。
- 批次新增时，如果企业不存在，会自动创建对应类型的企业档案。
- 当前用户模块没有入库，适合课程项目阶段演示；如需生产化，可新增 `user_account`、`role_permission`、`login_token` 等表。
