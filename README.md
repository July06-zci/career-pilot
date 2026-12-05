# CareerPilot · AI 智能求职招聘平台

<p>
  <a href="https://github.com/July06-zci/career-pilot/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/July06-zci/career-pilot/actions/workflows/ci.yml/badge.svg?branch=main"></a>
  <img alt="Java" src="https://img.shields.io/badge/Java-21-orange">
  <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F">
  <img alt="Vue" src="https://img.shields.io/badge/Vue-3-42B883">
  <img alt="Vite" src="https://img.shields.io/badge/Vite-6-646CFF">
  <img alt="License" src="https://img.shields.io/badge/License-MIT-yellow">
</p>

一个前后端分离的求职招聘平台：求职者可以投递岗位、上传解析简历、生成能力画像，并用 AI 做简历优化、岗位匹配和模拟面试；招聘方可以维护企业信息、发布岗位、管理候选人并做简历筛选。后端基于 Spring Boot 3 + MyBatis-Plus，前端基于 Vue 3 + Vite + Element Plus。

## 功能特性

### 求职者（CANDIDATE）

| 功能 | 说明 |
| --- | --- |
| 岗位广场 | 按城市、薪资、经验等多维筛选岗位并投递 |
| 我的投递 | 查看投递记录与当前状态流转 |
| 简历管理 | 上传 PDF 简历、维护多个版本、切换当前版本、下载 |
| 能力画像 | 结构化展示技能、经历与匹配标签 |
| AI 简历优化 | 调用大模型给出诊断与改写建议，结果落库可回溯 |
| AI 岗位匹配 | 简历与岗位的双向匹配打分（含本地规则引擎兜底） |
| 模拟面试 | 基于岗位的问答式模拟面试与作答记录 |
| AI 记录 | 历史 AI 任务列表、状态与每日额度消耗 |

### 招聘方（RECRUITER）

| 功能 | 说明 |
| --- | --- |
| 我的企业 | 维护企业资料 |
| 岗位管理 | 发布、编辑、上下架岗位 |
| 候选人管理 | 查看投递、更新投递状态 |
| 简历筛选 | 按岗位对候选人批量打分排序（HR Screening） |

### 平台能力

- **认证鉴权**：JWT（无状态）+ Spring Security + 基于角色的接口访问控制（`CANDIDATE` / `RECRUITER`）
- **AI 能力**：默认接入 SiliconFlow（DeepSeek-V3.2），未配置 Key 时自动降级到本地规则引擎，不会因为缺 Key 直接挂掉
- **额度控制**：基于 Redis 的每日 AI 调用额度（Lua 脚本原子自增 + 过期，默认 10 次/天/人）
- **接口文档**：SpringDoc OpenAPI，启动后可直接在线调试
- **统一响应与异常**：`ApiResponse` + `@RestControllerAdvice` 全局异常处理

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 后端 | Spring Boot 3.5 / Java 21 / Spring Security / JWT (jjwt) / MyBatis-Plus 3.5 / SpringDoc |
| 数据 | MySQL 8、Redis（额度与缓存） |
| 前端 | Vue 3（组合式 API）/ Vite 6 / Element Plus / Pinia / Vue Router / Axios |
| AI | SiliconFlow API（DeepSeek-V3.2），可替换为任意 OpenAI 兼容服务 |
| 构建 | Maven Wrapper / npm |

## 目录结构

```
career-pilot/
├── src/main/java/com/example/career_pilot/
│   ├── ai/            AI 简历优化、岗位匹配、任务记录、额度控制
│   ├── application/   投递、状态流转、HR 简历筛选
│   ├── auth/          注册登录、JWT 过滤器、用户与角色
│   ├── common/        统一响应体、业务异常、全局异常处理
│   ├── company/       企业信息
│   ├── config/        安全、CORS、MyBatis-Plus、OpenAPI 配置
│   ├── interview/     模拟面试
│   ├── job/           岗位
│   ├── profile/       能力画像
│   └── resume/        简历上传与版本管理
├── src/main/resources/
│   ├── application.yaml        本地开发配置
│   └── application-prod.yaml   生产配置（敏感项强制环境变量）
├── src/test/java/              单元测试 + 集成测试
├── sql/
│   ├── schema.sql              建库建表脚本（14 张表）
│   └── data.sql                示例数据（角色 / 测试账号 / 示例岗位）
├── frontend/                   Vue 3 前端（Vite）
├── uploads/                    本地简历存储（已 gitignore）
├── 启动项目.bat                Windows 一键启动后端 + 前端
└── pom.xml
```

## 快速开始

### 环境要求

- JDK 21+、Maven 3.9+（或直接用仓库里的 `mvnw`）
- Node.js 18+ / npm
- MySQL 8、Redis 5+

### 1. 准备数据库与缓存

```bash
# 建库 + 建表（14 张表）
mysql -uroot -p < sql/schema.sql

# 可选：导入示例数据（3 个角色、2 个测试账号、1 家企业、6 个岗位）
mysql -uroot -p career_pilot < sql/data.sql
```

`sql/schema.sql` 会自己创建 `career_pilot` 库，表结构与代码中的实体一一对应；`sql/data.sql` 让你不必手动注册就能登录看效果。

Redis 默认连 `127.0.0.1:6379`，本地无密码即可直接启动。

### 2. 启动后端

```bash
# 默认读取 application.yaml（本机 MySQL root/1234、Redis 默认端口）
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

后端启动在 <http://localhost:8080>，接口文档见 <http://localhost:8080/swagger-ui/index.html>。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173> —— Vite 已把 `/api` 代理到 `http://localhost:8080`，无需额外配置跨域。

### 4. 一键启动（Windows）

双击 `启动项目.bat`：会检查 MySQL 是否在跑、避开已占用端口，分别拉起后端与前端，等两个端口都可用后自动打开浏览器。

### 测试账号（本地开发数据）

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 求职者 | `interview_test_1201` | `test123456` |
| 招聘方 | `match_hr_1201` | `test123456` |

> 这两个账号来自 `sql/data.sql`，密码是 BCrypt 哈希存的，导入后即可直接登录。

## 配置说明

所有敏感项都支持环境变量覆盖，`application-prod.yaml` 中强制要求（无默认值，缺了就启动失败，避免误带弱密钥上线）。

| 变量 | 说明 | 开发默认值 |
| --- | --- | --- |
| `DB_URL` | JDBC 连接串 | `jdbc:mysql://localhost:3306/career_pilot...` |
| `DB_USERNAME` / `DB_PASSWORD` | 数据库账号 | `root` / `1234` |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis | `127.0.0.1` / `6379` / 空 |
| `JWT_SECRET` | JWT 签名密钥（≥32 字符） | 仅本地开发占位值，生产必填 |
| `SILICONFLOW_API_KEY` | 大模型 API Key，留空则走本地规则引擎 | 空 |
| `SILICONFLOW_MODEL` | 模型名 | `Pro/deepseek-ai/DeepSeek-V3.2` |
| `RESUME_STORAGE_DIR` | 简历存储绝对路径（生产） | `./uploads/resumes` |

启用 AI：申请 [SiliconFlow](https://siliconflow.cn) 的 Key 后

```bash
export SILICONFLOW_API_KEY=sk-xxxx      # Windows: set SILICONFLOW_API_KEY=sk-xxxx
```

## 生产部署

```bash
# 1. 打包
./mvnw -DskipTests package

# 2. 带上环境变量与 prod profile 启动
export JWT_SECRET="换成你自己的 32+ 位随机串"
export DB_USERNAME=... DB_PASSWORD=... REDIS_HOST=...
java -jar target/career-pilot-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod

# 3. 前端构建产物
cd frontend && npm ci && npm run build   # 产物在 frontend/dist，交给 Nginx 托管
```

生产环境建议由 Nginx 托管 `frontend/dist` 并把 `/api` 反向代理到后端，同时开启 HTTPS。

## 测试

```bash
./mvnw test        # 单元测试（Mockito）
```

> 集成测试 `ApplicationFlowIntegrationTest` / `CareerPilotApplicationTests` 需要可用的 MySQL 与 Redis，CI 中默认跳过，请在本地环境运行。

## 已知限制 / Roadmap

- [x] 补充 SQL DDL 与初始化数据脚本（`sql/schema.sql`、`sql/data.sql`）
- [ ] 简历解析支持更多格式（目前以 PDF 为主）
- [ ] AI 任务改为异步队列，支持长文本流式返回
- [ ] 补充前端单元测试与 E2E
- [ ] Docker Compose 一键起全套依赖

## 贡献

欢迎提 Issue / PR。提交前请确保 `./mvnw -DskipTests package` 与 `npm run build` 均通过。

## License

[MIT](LICENSE)