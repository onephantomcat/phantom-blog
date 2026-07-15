# 幻影的小站服务端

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

访问 `/admin`，使用 `.env` 中的 `PHANTOM_ADMIN_USERNAME` 与 `PHANTOM_ADMIN_PASSWORD` 登录。后台可以查看文章并发布草稿或公开文章；旧的 JWT API 仍保留在 `/api/v1`，以便后续接入移动端或其他客户端。

## 部署

Thymeleaf 需要 Java 服务在运行时渲染页面，因此请部署为容器或云托管应用，并连接生产 MySQL。不要将本项目的服务端目录上传到静态网站托管。
