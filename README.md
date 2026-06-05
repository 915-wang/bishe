# 青园 - 大学校园信息共享平台

一个基于 Java + Spring Boot + Vue.js + MySQL 的校园信息共享平台，为大学生提供学习交流、校园活动、失物招领、二手交易等信息发布与浏览服务。

## 技术栈

### 后端
- **Java 8** + **Spring Boot 2.7.18**
- **MyBatis-Plus 3.5.5** — ORM 框架
- **Spring Security** + **JWT** — 身份认证与授权
- **MySQL 8.x** — 数据库
- **Maven** — 项目构建

### 前端
- **Vue 3.4** + **Vue Router 4** + **Pinia**
- **Element Plus 2.6** — UI 组件库
- **Vite 5** — 构建工具
- **Axios** — HTTP 请求
- **Day.js** — 日期处理
- **Sass** — CSS 预处理

## 项目结构

```
campus-info-hub/
├── backend/                          # 后端 Spring Boot 项目
│   ├── src/main/java/com/campus/
│   │   ├── common/                   # 通用类（R、PageResult）
│   │   ├── config/                   # 配置（Security、WebMvc、JWT）
│   │   ├── controller/               # 前台控制器
│   │   │   └── admin/                # 后台管理控制器
│   │   ├── entity/                   # 实体类
│   │   ├── mapper/                   # MyBatis Mapper 接口
│   │   ├── service/                  # 业务逻辑层
│   │   └── vo/                       # 视图对象
│   ├── src/main/resources/
│   │   ├── db/init.sql               # 数据库初始化脚本
│   │   ├── mapper/                   # MyBatis XML 映射文件
│   │   ├── static/                   # 前端构建输出（自动生成）
│   │   └── application.yml           # 应用配置
│   └── pom.xml
├── frontend/                         # 前端 Vue 3 项目
│   ├── src/
│   │   ├── api/                      # API 接口定义
│   │   ├── components/               # 公共组件
│   │   ├── layouts/                  # 页面布局
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # Pinia 状态管理
│   │   └── views/                    # 页面视图
│   │       ├── front/                # 前台页面
│   │       └── admin/                # 后台管理页面
│   ├── package.json
│   └── vite.config.js
└── uploads/                          # 上传文件存储目录
```

## 功能模块

### 用户功能
| 功能 | 说明 |
|------|------|
| 注册与登录 | 支持账号注册、密码登录，JWT 令牌认证 |
| 校园信息浏览 | 浏览各类校园信息，支持按浏览量或发布时间排序 |
| 信息发布 | 发布图文信息，支持封面图与多图上传 |
| 信息分类与搜索 | 按分类浏览（学习交流、校园活动、失物招领、二手交易等），关键词搜索 |
| 失物招领 | 发布失物/招领信息，附带联系方式 |
| 二手交易 | 发布二手商品，支持价格标注与留言咨询 |
| 评论与互动 | 对帖子进行评论、回复，支持嵌套评论 |
| 个人中心 | 管理发布的信息、评论记录，修改个人资料与密码 |
| 通知公告 | 查看管理员发布的校园通知公告 |

### 管理员功能
| 功能 | 说明 |
|------|------|
| 数据统计 | 用户数、帖子数、评论数、浏览量等数据概览与图表展示 |
| 用户管理 | 查看用户列表，冻结/解封违规账号 |
| 信息审核 | 审核用户发布的帖子（通过/拒绝），支持免审直发模式 |
| 分类管理 | 增删改查信息分类，启用/禁用分类 |
| 通知公告管理 | 发布、编辑、删除校园通知公告 |
| 评论监管 | 查看所有评论，隐藏/删除违规言论 |
| 敏感词过滤 | 维护敏感词库，自动检测并替换为 `***` |
| 轮播图管理 | 首页轮播图的增删改查与排序 |
| 系统配置 | 网站名称、描述、审核开关等系统参数配置 |

## 环境要求

- **JDK** 8+
- **Node.js** 16+
- **MySQL** 8.0+
- **Maven** 3.6+

## 快速开始

### 1. 数据库初始化

创建数据库并执行初始化脚本：

```sql
CREATE DATABASE campus_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_hub;
SOURCE backend/src/main/resources/db/init.sql;
```

### 2. 后端配置

编辑 `backend/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_hub?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: root      # 修改为你的数据库用户名
    password: root      # 修改为你的数据库密码
```

### 3. 前端构建

```bash
cd frontend
npm install
npm run build
```

构建产物会自动输出到 `backend/src/main/resources/static/` 目录。

### 4. 启动项目

使用 IDE（如 IntelliJ IDEA）打开 `backend` 目录，运行 `CampusApplication.java` 主类。

或通过 Maven 命令启动：

```bash
cd backend
mvn spring-boot:run
```

启动后访问 http://localhost:8088 即可。

### 5. 前端开发模式（可选）

如需前端热更新开发：

```bash
cd frontend
npm run dev
```

开发服务器默认运行在 http://localhost:5173，API 请求会自动代理到后端 8080 端口。

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | zhangwei | 123456 |
| 普通用户 | liming | 123456 |

> 所有测试账号密码均为 `123456`

## 配置说明

### application.yml 关键配置

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `server.port` | 服务端口 | 8080 |
| `file.upload.path` | 文件上传路径 | `${user.dir}/uploads/` |
| `jwt.secret` | JWT 签名密钥 | — |
| `jwt.expiration` | JWT 过期时间（毫秒） | 604800000（7天） |

### 系统配置（后台可修改）

| 配置键 | 说明 |
|--------|------|
| `site_name` | 网站名称 |
| `site_description` | 网站描述 |
| `post_audit_enabled` | 是否开启帖子审核（true/false） |
| `max_images_per_post` | 每帖最多图片数 |
| `upload_max_size` | 上传文件最大MB数 |

## API 接口概览

### 前台接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/login` | 用户登录 |
| GET | `/api/posts` | 帖子列表（分页、搜索、分类筛选） |
| GET | `/api/posts/{id}` | 帖子详情 |
| POST | `/api/posts` | 发布帖子 |
| GET | `/api/posts/my` | 我的帖子 |
| GET | `/api/comments/post/{postId}` | 帖子评论列表 |
| POST | `/api/comments` | 发表评论 |
| GET | `/api/comments/my` | 我的评论 |
| GET | `/api/categories` | 分类列表 |
| GET | `/api/notifications` | 通知公告列表 |
| GET | `/api/carousels` | 轮播图列表 |
| GET | `/api/user/me` | 当前用户信息 |
| PUT | `/api/user/profile` | 修改个人资料 |
| PUT | `/api/user/password` | 修改密码 |
| POST | `/api/files/upload` | 文件上传 |

### 管理后台接口（`/api/admin/`）

| 模块 | 路径前缀 | 功能 |
|------|----------|------|
| 用户管理 | `/api/admin/users` | 列表、冻结/解封 |
| 帖子审核 | `/api/admin/posts` | 列表、审核、置顶、删除 |
| 分类管理 | `/api/admin/categories` | CRUD、启用/禁用 |
| 通知公告 | `/api/admin/notifications` | CRUD |
| 评论管理 | `/api/admin/comments` | 列表、隐藏、删除 |
| 敏感词 | `/api/admin/sensitive-words` | CRUD、启用/禁用 |
| 轮播图 | `/api/admin/carousels` | CRUD、启用/禁用 |
| 系统配置 | `/api/admin/system/config` | 读取、保存 |
| 数据统计 | `/api/stats` | 平台数据概览 |
