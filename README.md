# NovaPlay Platform

NovaPlay 企业级电竞陪玩开放平台 — Monorepo 工程。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Java 21、Spring Boot 3.3、Spring Cloud Alibaba、Maven Multi Module、DDD |
| 前端 | Vue 3、TypeScript、Vite、Pinia、Element Plus、TailwindCSS |
| 中间件 | MySQL、Redis、RabbitMQ、Nacos、Elasticsearch、MinIO |

## 目录结构

```
NovaPlay/
├── novaplay-services/       # 后端 Maven 多模块（微服务 Monorepo）
├── frontend-web/            # 用户端 Web
├── frontend-admin/          # 管理后台
├── docs/                    # 项目文档（Freeze）
├── deploy/                  # 部署编排
└── scripts/                 # 构建与运维脚本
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

### 4. 启动前端

```bash
cd frontend-web && npm install && npm run dev
cd frontend-admin && npm install && npm run dev
```

## 服务端口

| 服务 | 端口 |
|------|------|
| novaplay-server | 8080 |
| novaplay-gateway | 8088 |
| novaplay-bff-web | 8081 |
| novaplay-bff-admin | 8082 |
| frontend-web | 5173 |
| frontend-admin | 5174 |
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

所有设计文档位于 `docs/`，遵循 Freeze 机制，编码须严格遵循已冻结文档。

## 许可证

待定
