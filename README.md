# NovaPlay Platform

NovaPlay 企业级电竞陪玩开放平台。

当前仓库以**后端服务、架构文档、部署编排与研发脚本**为主。历史前端目录 `frontend-web/`、`frontend-admin/` 已不在当前代码树中，后续如重新纳入前端工程，应同步补充对应目录与启动说明。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21、Spring Boot 3.3、Spring Cloud Alibaba、Maven Multi Module、DDD |
| 中间件 | MySQL、Redis、RabbitMQ、Nacos、Elasticsearch、MinIO |
| 文档/契约 | Markdown、OpenAPI YAML |

## 目录结构

```
NovaPlay/
├── novaplay-services/       # 后端 Maven 多模块工程
├── docs/                    # PRD、系统设计、数据库设计、OpenAPI 契约
├── deploy/                  # 本地开发中间件编排
├── scripts/                 # 后端构建与代码生成脚本
└── logs/                    # 本地运行日志（不纳入版本管理）
```

## 快速开始

### 1. 启动中间件（Docker）

```bash
cd deploy/docker
docker compose up -d
```

### 2. 构建后端

```powershell
# Windows（需 Java 21）
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
.\scripts\build-services.ps1
```

```bash
# Linux / macOS
./scripts/build-services.sh
```

### 3. 启动后端

**方式 A：独立模式（无需中间件，快速验证骨架）**

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
java -jar novaplay-services/novaplay-server/target/novaplay-server-1.0.0-SNAPSHOT.jar
```

**方式 B：完整模式（需先启动 Docker 中间件）**

```powershell
# 启动中间件后
java -jar novaplay-services/novaplay-server/target/novaplay-server-1.0.0-SNAPSHOT.jar --spring.profiles.active=docker
```

健康检查：`http://localhost:8080/actuator/health`

## 后端服务入口

| 服务 | 模块 | 默认端口 | 说明 |
|------|------|----------|------|
| novaplay-server | `novaplay-services/novaplay-server` | 8080 | 模块化单体主启动器 |
| novaplay-gateway | `novaplay-services/novaplay-gateway` | 8088 | API 网关 |
| novaplay-bff-web | `novaplay-services/novaplay-bff/novaplay-bff-web` | 8081 | 用户端 BFF |
| novaplay-bff-admin | `novaplay-services/novaplay-bff/novaplay-bff-admin` | 8082 | 管理端 BFF |

## 中间件端口

| 服务 | 默认端口 |
|------|----------|
| MySQL | 3306 |
| Redis | 6379 |
| RabbitMQ | 5672 / 15672 |
| Nacos | 8848 |
| MinIO | 9000 / 9001 |
| Elasticsearch | 9200 |

## 后端模块

- `novaplay-dependencies` — BOM 依赖管理
- `novaplay-common` — 公共能力
- `novaplay-framework-*` — 框架扩展
- `novaplay-module-*` — 22 个业务域（api + biz）
- `novaplay-server` — 模块化单体启动器
- `novaplay-gateway` — API 网关
- `novaplay-bff-*` — BFF 聚合层

## 文档

核心设计文档位于 `docs/`：

- `001-需求分析（PRD）.md`
- `002-系统设计.md`
- `003-数据库设计说明书.md`
- `998-研发规范与AI协作指南.md`
- `openapi/` — 已拆分的 OpenAPI 契约文件

当前文档状态以文件头记录为准；进入编码前应以实际 Review 与 Freeze 结论作为约束。

## 许可证

待定
