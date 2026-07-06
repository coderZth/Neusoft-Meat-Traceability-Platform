# meat-trace-frontend

肉类食品溯源系统前端，基于 Vue 3 + Vite 构建。界面包含高级登录页、角色化后台、批次管理、溯源码管理和公开溯源查询页。

## 技术栈

- Vue 3
- Vite
- Vue Router
- Pinia
- Element Plus
- Axios

## 目录结构

```text
src
├── api                 # Axios 请求封装
│   ├── auth.js         # 登录、注册、退出
│   ├── batches.js      # 批次管理接口
│   ├── request.js      # Axios 实例与 Token 注入
│   └── trace.js        # 溯源码与公开查询接口
├── assets              # 登录页/公开页视觉素材
├── layout
│   └── AdminLayout.vue # 后台侧边栏、顶部栏、通知、设置
├── router
│   └── index.js        # 路由与角色访问控制
├── stores
│   ├── ui.js           # 深浅色、设置项
│   └── user.js         # 登录用户、角色、Token
├── views
│   ├── batches         # 养殖/屠宰/批发/零售批次复用页面
│   ├── dashboard       # 工作台
│   ├── enterprise      # 企业档案
│   ├── login           # 登录/注册
│   ├── public          # 公开溯源查询页
│   └── trace           # 溯源码管理
└── style.css           # 全局主题与通用样式
```

## 启动

安装依赖：

```bash
npm install
```

开发环境：

```bash
npm run dev
```

默认地址：

```text
http://127.0.0.1:5173
```

生产构建：

```bash
npm run build
```

本地预览构建产物：

```bash
npm run preview
```

## 后端代理

`vite.config.js` 将前端 `/api` 请求代理到后端：

```text
http://127.0.0.1:8080
```

因此开发时需要先启动后端服务。

## 页面路由

| 路由 | 页面 | 说明 |
| --- | --- | --- |
| `/login` | 登录页 | 选择角色、账号密码登录、注册演示账号 |
| `/dashboard` | 工作台 | 管理员查看整体数据 |
| `/enterprise` | 企业档案 | 企业列表 |
| `/breeding` | 养殖批次 | 养殖环节批次维护 |
| `/slaughter` | 屠宰批次 | 屠宰环节批次维护 |
| `/wholesale` | 批发批次 | 冷链批发环节批次维护 |
| `/retail` | 零售批次 | 零售上架批次维护 |
| `/trace-code` | 溯源码管理 | 零售批次生成、作废溯源码 |
| `/trace-query` | 公开查询页 | 消费者输入溯源码查询全链路 |

## 角色访问控制

前端路由会根据当前用户角色限制可访问模块：

| 角色 | 默认首页 | 可访问模块 |
| --- | --- | --- |
| ADMIN | `/dashboard` | 工作台、企业档案、全部批次、溯源码 |
| BREEDING | `/breeding` | 养殖批次 |
| SLAUGHTER | `/slaughter` | 屠宰批次 |
| WHOLESALE | `/wholesale` | 批发批次 |
| RETAIL | `/retail` | 零售批次、溯源码 |

公开查询页 `/trace-query` 不需要登录。

## 功能说明

### 登录与注册

- 支持系统管理员、养殖企业、屠宰企业、批发商、零售商五类身份。
- 登录成功后保存 Token、用户名、角色、企业名称到 `localStorage`。
- 注册时进行密码校验，密码至少 6 位且包含字母和数字。

### 批次管理

养殖、屠宰、批发、零售四类批次共用 `BatchView.vue`，根据路由 `meta.batchType` 切换业务文案和字段。

支持：

- 列表查询
- 搜索过滤
- 新增批次
- 编辑批次
- 查看详情
- 作废批次
- CSV/JSON 导入
- 模板下载
- 数据导出

### 溯源码管理

- 查询溯源码列表。
- 为零售批次生成溯源码。
- 作废溯源码。
- 防止同一零售批次重复生成未作废溯源码。

### 公开溯源查询

- 默认深色视觉，可独立切换浅色。
- 输入 `NFTS-20260704-0001` 可查看初始化演示链路。
- 查询结果展示产品摘要和四段式时间线。

### 后台布局

- 左侧菜单支持折叠。
- 菜单根据角色自动裁剪。
- 右上角支持消息通知、系统设置、退出登录。
- 后台支持深色/浅色模式切换。

## 默认演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 系统管理员 | `admin` | `123456` |
| 养殖企业 | `breeding` | `123456` |
| 屠宰企业 | `slaughter` | `123456` |
| 批发商 | `wholesale` | `123456` |
| 零售商 | `retail` | `123456` |

## 接口文件

| 文件 | 说明 |
| --- | --- |
| `src/api/request.js` | Axios 实例，自动拼接 `/api`，自动携带 Bearer Token |
| `src/api/auth.js` | 登录、注册、退出、当前用户 |
| `src/api/batches.js` | 批次 CRUD 和导入 |
| `src/api/trace.js` | 溯源码列表、生成、作废、公开查询 |

## 开发注意

- 若页面显示“查询失败”，先确认后端 `8080` 是否启动。
- 若公开查询无结果，确认 MySQL 是否已导入 `seed.sql`。
- 当前项目目录中 `src/data/mock.js` 仅作为早期页面参考，核心业务页面已改为调用后端接口。
- 公开查询页主题与后台主题分离，避免后台设置影响消费者页面默认展示。
