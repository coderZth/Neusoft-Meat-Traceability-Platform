# NFTS 肉类食品全流程溯源系统

NFTS 是一个面向肉类食品供应链的前后端分离溯源管理系统。项目围绕“养殖源头、屠宰加工、冷链批发、零售上架、公开溯源查询”建立业务闭环：不同环节的管理者只维护自己负责的数据，消费者通过一枚溯源码查看完整流转记录。

本项目适合作为 JavaEE 实践、课程设计、毕业项目雏形或 GitHub 展示项目。它不是单纯静态页面，业务批次、企业档案、溯源码和公开查询链路均已接入 MySQL。

## 项目亮点

- 全链路业务建模：企业、养殖批次、屠宰批次、批发批次、零售批次、溯源码、导入记录。
- 角色化后台：系统管理员、养殖企业、屠宰企业、批发商、零售商进入系统后只能看到自己负责的模块。
- 真实数据库驱动：核心业务数据来自 MySQL，不再依赖前端假数据。
- 批次管理完整操作：列表查询、新增、编辑、作废、导入、导出、模板下载。
- 公开查询页：消费者无需登录，输入溯源码即可查看从养殖到零售的完整链路。
- 深色质感界面：后台和公开查询页均支持主题切换，默认偏专业化的深色视觉。
- 前后端分离：Vue 3 + Vite 前端，Spring Boot + JDBC 后端，接口通过 `/api` 统一代理。

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios |
| 后端 | Java 17、Spring Boot 4.1、Spring WebMVC、Spring JDBC、Validation |
| 数据库 | MySQL 8.x |
| 预留 | Redis 已启动环境预留，当前核心业务未强依赖 Redis |
| 构建 | npm、Maven Wrapper |

## 目录结构

```text
meat-trace-system
├── meat-trace-frontend       # Vue 前端项目
│   ├── src/api               # Axios 接口封装
│   ├── src/layout            # 后台整体布局
│   ├── src/router            # 路由与角色访问控制
│   ├── src/stores            # Pinia 用户与 UI 状态
│   └── src/views             # 登录、工作台、批次、溯源码、公开查询页
└── meat-trace-backend        # Spring Boot 后端项目
    ├── src/main/java         # 控制器、DTO、实体、服务
    └── src/main/resources/db # MySQL 建表与初始化数据
```

## 业务流程

```mermaid
flowchart LR
  A["养殖企业<br/>创建养殖批次"] --> B["屠宰企业<br/>关联养殖批次"]
  B --> C["批发商<br/>关联屠宰批次并记录冷链"]
  C --> D["零售商<br/>关联批发批次并上架"]
  D --> E["生成溯源码"]
  E --> F["消费者公开查询<br/>查看完整链路"]
```

### 批次与企业的关系

- 企业是业务主体，例如“冀鲜源养殖场”“安平肉联屠宰厂”“华北冷链批发中心”“万家生鲜超市”。
- 批次是某个企业在某个环节处理的一批产品记录。
- 下游批次通过上游批号建立关联，例如屠宰批次关联养殖批次，批发批次关联屠宰批次，零售批次关联批发批次。
- 溯源码只绑定零售批次，因为消费者最终购买的是零售端上架商品。

## 快速启动

### 1. 准备环境

- JDK 17
- Node.js 18+
- MySQL 8.x
- npm

### 2. 初始化数据库

```bash
mysql -u root < meat-trace-backend/src/main/resources/db/schema.sql
mysql -u root < meat-trace-backend/src/main/resources/db/seed.sql
```

默认数据库名为 `meat_trace_system`。如果本机 MySQL 有密码，请同步修改：

```text
meat-trace-backend/src/main/resources/application.yaml
```

### 3. 启动后端

```bash
cd meat-trace-backend
./mvnw spring-boot:run
```

后端默认运行在：

```text
http://127.0.0.1:8080
```

### 4. 启动前端

```bash
cd meat-trace-frontend
npm install
npm run dev
```

前端默认运行在：

```text
http://127.0.0.1:5173
```

Vite 已将 `/api` 代理到 `http://127.0.0.1:8080`。

## 演示账号

当前用户模块为演示登录，业务数据已接入 MySQL。所有默认账号密码均为：

```text
123456
```

| 角色 | 账号 | 可访问模块 |
| --- | --- | --- |
| 系统管理员 | `admin` | 工作台、企业档案、全部批次、溯源码管理 |
| 养殖企业 | `breeding` | 养殖批次 |
| 屠宰企业 | `slaughter` | 屠宰批次 |
| 批发商 | `wholesale` | 批发批次 |
| 零售商 | `retail` | 零售批次、溯源码管理 |

公开查询页无需登录：

```text
http://127.0.0.1:5173/trace-query
```

可测试溯源码：

```text
NFTS-20260704-0001
```

## 核心功能

### 后台管理

- 登录、注册、退出登录。
- 根据角色控制菜单和首页跳转。
- 企业档案查看。
- 养殖、屠宰、批发、零售批次维护。
- 批次数据导入、导出和模板下载。
- 零售批次生成溯源码。
- 消息通知、系统设置、深浅色主题切换。

### 公开溯源

- 输入溯源码查询产品。
- 展示销售门店、销售价格、保质期、检测结论。
- 以时间线展示养殖、屠宰、批发、零售四个环节。
- 公开页默认深色模式，可独立切换浅色模式。

## 数据库表

| 表名 | 说明 |
| --- | --- |
| `enterprise` | 企业档案 |
| `breeding_batch` | 养殖批次 |
| `slaughter_batch` | 屠宰批次 |
| `wholesale_batch` | 批发批次 |
| `retail_batch` | 零售批次 |
| `trace_code` | 溯源码 |
| `import_record` | 数据导入记录 |

## 主要接口

| 方法 | 地址 | 说明 |
| --- | --- | --- |
| POST | `/api/auth/login` | 登录 |
| POST | `/api/auth/register` | 注册演示账号 |
| POST | `/api/auth/logout` | 退出登录 |
| GET | `/api/enterprises` | 企业列表 |
| GET | `/api/batches/{type}` | 批次列表，type 为 breeding/slaughter/wholesale/retail |
| POST | `/api/batches/{type}` | 新增批次 |
| PUT | `/api/batches/{type}/{code}` | 编辑批次 |
| DELETE | `/api/batches/{type}/{code}` | 作废批次 |
| POST | `/api/batches/{type}/import` | 批量导入批次 |
| GET | `/api/trace/codes` | 溯源码列表 |
| POST | `/api/trace/codes` | 生成溯源码 |
| DELETE | `/api/trace/codes/{traceCode}` | 作废溯源码 |
| GET | `/api/trace/{traceCode}` | 公开溯源查询 |

## 验证命令

前端构建：

```bash
cd meat-trace-frontend
npm run build
```

后端测试：

```bash
cd meat-trace-backend
./mvnw test
```

接口冒烟：

```bash
curl http://127.0.0.1:8080/api/trace/NFTS-20260704-0001
```

## 当前边界

- 用户账号、Token 和注册功能目前为演示级内存实现，符合当前“不做用户表”的项目范围。
- Redis 环境已预留，但核心业务查询与写入当前直接使用 MySQL。
- 文件导入由前端解析为结构化数据后提交后端，当前记录导入结果，不保存原始上传文件。

## 子项目文档

- [前端说明](./meat-trace-frontend/README.md)
- [后端说明](./meat-trace-backend/README.md)
