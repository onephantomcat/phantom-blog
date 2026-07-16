# 幻影的小站服务端 v0.3.1

一个以游戏、音乐与个人收藏为主题的博客。服务端使用 Spring Boot 3、Java 21、MySQL 和 Thymeleaf；页面以 Semantic UI 组织，并由服务端直接渲染。

## 功能概览

- 沉浸式首页入口：文章、归档、游戏、音乐盒、友链、照片墙、留言和作者介绍。
- 文章：Markdown 安全渲染、导入 Word / Markdown、搜索、筛选、分页、编辑和删除。
- 后台内容管理：使用 Session + 服务端表单提交，覆盖文章、分类、标签、友链、音乐、照片墙和留言审核。
- 友链：支持站点链接、展示图片、简介、排序与前台显示控制。
- 照片墙：支持图片链接、标题、日期、地点、描述、排序与前台显示控制。
- 音乐盒：集成 APlayer，支持歌词滚动、循环/随机播放列表和自动播放尝试；同时保留官方音乐平台外链。
- Live2D 看板娘：左下角集成 `live2d-widgets`，支持拖动、模型切换、纹理（换装）切换、互动提示、截图、信息与关闭。
- 作者介绍：固定前台内容，无需后台维护。

## 环境变量

复制 `.env.example` 为 `.env`，并设置数据库密码、管理员账号密码和 JWT 密钥。开发环境默认连接 MySQL 主机端口 `3307`。

## 本地启动

```powershell
docker compose --env-file .env up -d
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.11.10-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:USERPROFILE\.tools\apache-maven-3.9.16\bin;$env:Path"
mvn spring-boot:run
```

打开 `http://127.0.0.1:8080/`；健康检查地址为 `http://127.0.0.1:8080/actuator/health`。

## 页面与后台

| 模块 | 前台路径 | 后台路径 | 说明 |
| --- | --- | --- | --- |
| 首页 | `/` | — | 沉浸式导航与社交入口 |
| 文章 | `/articles` | `/admin/posts` | 文章内容管理 |
| 分类 | — | `/admin/categories` | 分类 CRUD 与文章关联保护 |
| 标签 | — | `/admin/tags` | 标签 CRUD 与颜色设置 |
| 音乐盒 | `/music` | `/admin/music-page` | APlayer 界面与官方收听链接 |
| 友链 | `/links` | `/admin/links-page` | 图片、简介、排序和显示控制 |
| 照片墙 | `/photos` | `/admin/photos` | 图片链接、时间、地点和描述 |
| 留言 | `/guestbook` | `/admin/guestbook` | 留言审核 |
| 关于 | `/about` | — | 固定作者介绍 |

访问 `/admin`，使用 `.env` 中的 `PHANTOM_ADMIN_USERNAME` 与 `PHANTOM_ADMIN_PASSWORD` 登录。

## API

保留 `/api/v1` API 以供后续移动端或其他客户端接入：

- `GET /api/v1/posts`、`GET /api/v1/posts/{slug}`：公开文章。
- `GET /api/v1/links`：已启用友链。
- `GET /api/v1/music`：已启用音乐记录。
- `GET/POST /api/v1/guestbook`：留言读取与提交。
- `POST /api/v1/admin/auth/login`：JWT 登录入口。

Web 后台管理页面使用 Session 表单而非这些 JWT API。

## 部署

Thymeleaf 页面依赖 Java 服务端在运行时渲染，请部署为容器或云托管应用，并连接生产 MySQL。不要将本项目的服务端目录上传到纯静态网站托管。

## 版本历史

| 版本 | 日期 | 说明 |
| --- | --- | --- |
| 0.3.1 | 2026-07-15 | 左下角 Live2D 看板娘：模型/换装切换、互动工具与拖动支持 |
| 0.3.0 | 2026-07-15 | Session 后台表单、友链与照片墙 CRUD、前台友链/照片墙、APlayer 音乐盒、沉浸式首页与固定作者介绍 |
| 0.2.0 | 2026-07-15 | 分类/标签/友链/音乐后台管理，文章搜索、分页、编辑与删除 |
| 0.1.0 | 2026-07 | 初始版本：文章发布、前台渲染、JWT 认证和留言板 |
