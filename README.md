# 📝 个人博客系统

> 基于 **Vue.js + Spring Boot + MySQL** 的前后端分离个人博客系统  
> 完整实现文章生命周期管理：草稿 → 待审核 → 已发布 → 已归档

---

## 🏗️ 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **前端** | Vue.js 3 + Vite + Pinia + Vue Router + Axios | - |
| **后端** | Spring Boot 3.3 + Spring Security + JPA | - |
| **数据库** | MySQL | 8.0+ |
| **Java** | JDK | 21 |
| **接口规范** | RESTful API | - |

---

## 🚀 快速启动

### 1. 环境要求

- **Node.js** >= 18
- **Java JDK** >= 17（推荐 21）
- **Maven** >= 3.8（或使用 Maven Wrapper）
- **MySQL** >= 8.0

### 2. 数据库配置

```sql
-- 创建数据库（MySQL）
CREATE DATABASE IF NOT EXISTS blog_db 
  DEFAULT CHARACTER SET utf8mb4 
  DEFAULT COLLATE utf8mb4_unicode_ci;
```

> 数据库配置在 `blog-backend/src/main/resources/application.yml` 中，默认连接 `localhost:3306/blog_db`，用户名/密码为 `root/root`。

### 3. 启动后端（Spring Boot）

```bash
cd blog-backend

# Windows（使用 Maven Wrapper）
./mvnw.cmd spring-boot:run

# 或直接使用 Maven
mvn spring-boot:run
```

后端启动后访问：`http://localhost:8080`

### 4. 启动前端（Vue.js）

```bash
cd blog-frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端启动后访问：`http://localhost:5173`

---

## 👥 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| **管理员** | `admin` | `admin123` |
| **普通用户** | `user` | `user123` |

> 系统首次启动时会自动创建测试账号和示例数据。

---

## 📋 核心业务流程

### 文章生命周期（状态流转）

```
草稿 (DRAFT) ──提交审核──▶ 待审核 (PENDING_REVIEW) ──审核通过──▶ 已发布 (PUBLISHED) ──归档──▶ 已归档 (ARCHIVED)
    ▲                          │                                                  │
    └─────────驳回─────────────┘                                                  │
                                                                                  │
                         ◀────────────── 重新发布 ──────────────────────────────┘
```

### 角色权限

| 操作 | 普通用户（作者） | 管理员 |
|------|:---:|:---:|
| 创建文章 | ✅ | ✅ |
| 编辑自己的文章 | ✅（仅草稿/待审核） | ✅ |
| 提交审核 | ✅（自己的文章） | ✅ |
| 删除文章 | ✅（仅草稿） | ✅ |
| 审核文章（通过/驳回） | ❌ | ✅ |
| 归档文章 | ✅（自己的已发布文章） | ✅（所有已发布文章） |
| 重新发布 | ❌ | ✅ |
| 查看所有文章 | ❌（仅已发布的公开文章） | ✅ |

---

## 📁 项目结构

```
📦 根目录
├── 📂 blog-backend/          # Spring Boot 后端
│   ├── pom.xml               # Maven 配置
│   └── src/main/java/com/blog/
│       ├── BlogApplication.java        # 启动类
│       ├── config/                     # 配置（安全、CORS、数据初始化）
│       ├── controller/                 # RESTful API 控制器
│       │   ├── AuthController.java     # 注册/登录
│       │   └── ArticleController.java  # 文章 CRUD + 状态流转
│       ├── model/                      # 数据实体
│       │   ├── User.java
│       │   ├── Article.java
│       │   └── ArticleStatus.java      # 文章状态枚举 + 状态机
│       ├── repository/                 # JPA 数据访问
│       ├── service/                    # 业务逻辑
│       │   ├── UserService.java
│       │   └── ArticleService.java     # 文章生命周期管理
│       └── dto/                        # 数据传输对象
│
├── 📂 blog-frontend/         # Vue.js 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js            # 入口
│       ├── App.vue            # 根组件
│       ├── router/index.js    # 路由配置 + 权限守卫
│       ├── store/index.js     # Pinia 状态管理
│       ├── api/index.js       # Axios API 封装
│       ├── components/        # 通用组件
│       │   ├── Navbar.vue     # 导航栏
│       │   ├── ArticleCard.vue # 文章卡片
│       │   └── StatusBadge.vue # 状态标签
│       └── views/             # 页面
│           ├── Home.vue       # 首页（公开文章列表）
│           ├── Login.vue      # 登录页
│           ├── Register.vue   # 注册页
│           ├── ArticleList.vue     # 我的文章管理
│           ├── ArticleEdit.vue     # 新建/编辑文章
│           ├── ArticleDetail.vue   # 文章详情
│           ├── AdminDashboard.vue  # 管理后台
│           └── AdminReview.vue     # 审核管理
│
└── README.md                 # 项目说明
```

---

## 🔌 API 接口

### 认证接口

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|:---:|
| POST | `/api/auth/register` | 用户注册 | ❌ |
| POST | `/api/auth/login` | 用户登录 | ❌ |

### 文章接口（公开）

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|:---:|
| GET | `/api/articles` | 获取已发布文章列表 | ❌ |
| GET | `/api/articles?category=xxx` | 按分类获取 | ❌ |
| GET | `/api/articles/{id}` | 获取文章详情 | ❌ |

### 文章接口（需登录）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/articles` | 创建文章（草稿） |
| PUT | `/api/articles/{id}` | 编辑文章 |
| DELETE | `/api/articles/{id}` | 删除文章（仅草稿） |
| GET | `/api/articles/my` | 获取我的文章 |
| GET | `/api/articles/my/drafts` | 获取我的草稿 |

### 文章状态流转（需登录 + 角色权限）

| 方法 | 路径 | 说明 | 操作人 |
|------|------|------|------|
| POST | `/api/articles/{id}/submit` | 提交审核 | 作者 |
| POST | `/api/articles/{id}/approve` | 审核通过 | 管理员 |
| POST | `/api/articles/{id}/reject` | 审核驳回 | 管理员 |
| POST | `/api/articles/{id}/archive` | 归档 | 作者/管理员 |
| POST | `/api/articles/{id}/republish` | 重新发布 | 管理员 |

### 管理员接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/articles/admin/all` | 获取所有文章 |
| GET | `/api/articles/admin/pending` | 获取待审核文章 |

---

## 📄 文档产出

按照课程设计要求，本项目包含以下文档：

- ✅ **用例图** — 普通用户和管理员与核心功能的关系
- ✅ **系统架构图** — 前端（Vue.js）→ RESTful API → 后端（Spring Boot）→ MySQL
- ✅ **ER 图** — 用户表、文章表的实体关系
- ✅ **界面截图** — 登录页、文章列表页、文章操作页
- ✅ **测试用例** — 黑盒测试
- ✅ **部署说明** — 本 README

---

## ⚠️ 注意事项

1. 后端启动前请确保 MySQL 服务已启动
2. 前端通过 Vite 代理将 `/api` 请求转发到后端 `localhost:8080`
3. 首次启动会自动创建数据库表和测试数据
4. Token 存储在浏览器 localStorage 中
