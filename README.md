# 幻影的小站服务端 v0.2.0

服务端使用 Spring Boot 3 + Java 21 + MySQL + Thymeleaf。Semantic UI 负责前台与后台页面组件，Thymeleaf 在服务器读取文章和站点数据后直接输出 HTML。

## 环境变量

复制 `.env.example` 为 `.env`，并设置数据库密码、管理员账号密码和 JWT 密钥。开发环境已使用 MySQL 主机端口 `3307`。

## 启动

```powershell
docker compose --env-file .env up -d
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:USERPROFILE\.tools\apache-maven-3.9.16\bin;$env:Path"
mvn spring-boot:run
```

打开 `http://127.0.0.1:8080/`。健康检查地址为 `/actuator/health`。

## 管理后台

访问 `/admin`，使用 `.env` 中的 `PHANTOM_ADMIN_USERNAME` 与 `PHANTOM_ADMIN_PASSWORD` 登录。

| 模块 | 路径 | 功能 |
|------|------|------|
| 📝 文章管理 | `/admin/posts` | 搜索、筛选、分页、新建、编辑、删除 |
| 📂 分类管理 | `/admin/categories` | 新建、编辑、删除、排序 |
| 🏷️ 标签管理 | `/admin/tags` | 新建、编辑、删除、颜色 |
| 🔗 友链管理 | `/admin/links-page` | 新建、编辑、删除、启用/禁用、排序 |
| 🎵 音乐管理 | `/admin/music-page` | 新建、编辑、删除、启用/禁用、排序 |
| 💬 留言审核 | `/admin/guestbook` | 通过/隐藏审核 |

> 旧的 JWT API 仍保留在 `/api/v1`，以便后续接入移动端或其他客户端。

## API 接口

### 文章
- `GET /api/v1/posts` — 公开文章列表（支持 keyword / category / tag 筛选）
- `GET /api/v1/posts/{slug}` — 文章详情
- `GET/POST/PUT/DELETE /api/v1/admin/posts` — 后台文章 CRUD

### 分类 / 标签
- `GET/POST/PUT/DELETE /api/v1/admin/categories` — 分类 CRUD
- `GET/POST/PUT/DELETE /api/v1/admin/tags` — 标签 CRUD

### 友链 / 音乐
- `GET /api/v1/links` — 已启用的友链
- `GET/POST/PUT/DELETE /api/v1/admin/links` — 后台友链管理
- `GET /api/v1/music` — 已启用的音乐曲目
- `GET/POST/PUT/DELETE /api/v1/admin/music` — 后台音乐管理

### 留言 / 认证
- `GET/POST /api/v1/guestbook` — 留言列表 / 提交留言
- `GET/PATCH /api/v1/admin/guestbook/{id}` — 审核留言
- `POST /api/v1/admin/auth/login` — JWT 登录

## 部署

Thymeleaf 需要 Java 服务在运行时渲染页面，因此请部署为容器或云托管应用，并连接生产 MySQL。不要将本项目的服务端目录上传到静态网站托管。

## 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 0.2.0 | 2026-07-15 | 新增分类/标签/友链/音乐后台管理、文章搜索/分页/编辑/删除 |
| 0.1.0 | 2026-07 | 初始版本：文章发布、前台渲染、JWT 认证、留言板 |
