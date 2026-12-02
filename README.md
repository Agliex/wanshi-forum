# 万事论坛 · 轻量社区论坛 v1.0

> 用 Scrum 交付的社区论坛：**4 个 Sprint × 1 周**（2026-12-02 – 12-29），**Vue 3 + Spring Boot** 前后端分离。
> 版块 · 发帖 · 回复 · 搜索 · 点赞 · 通知 · 举报治理 · 后台统计，单机一条命令跑起来。

**技术栈**：Java 17 · Spring Boot 3.3 · Spring Security + JWT · JPA · H2/Flyway · commonmark + OWASP Sanitizer ｜ Vue 3 · TypeScript · Vite · Pinia · Element Plus

---

## 项目状态：v1.0 已交付

| 项 | 结果 |
|---|---|
| 版本 | **v1.0.0**（`target/wanshi-forum-1.0.0.jar`，61 MB） |
| 故事点 | **64 / 64**（S1 16 / S2 18 / S3 16 / S4 14） |
| 后端测试 | **28 个全绿**，行覆盖率 **79.4%**（`target/site/jacoco`） |
| 前端质量 | lint / typecheck / 9 tests / build 全绿 |
| 验收用例 | **20 / 20 通过**（`scripts/acceptance.ps1`） |
| 性能（1000 帖） | 列表 35ms / 搜索 42ms / 版块 29ms |
| 启动 | 约 8.5s（含 Flyway 迁移与种子） |
| 过程文档 | 21 类 / 40+ 文件 |

> PO 逐条验收仍为「待确认」，评审记录中如实标注，未把未确认工作计入速度。

## 功能

| 模块 | 能力 |
|---|---|
| 账号 | 注册、登录、JWT、BCrypt、401 拦截、个人主页 |
| 版块 | 列表、分页、排序、后台 CRUD |
| 帖子 | 发帖、Markdown 渲染 + XSS 消毒、详情、编辑/删除、标签、浏览数 |
| 回复 | 楼层号（悲观锁）、Markdown、删除 |
| 搜索 | 标题/正文、分页、通配符转义 |
| 互动 | 点赞（幂等/取消）、通知（未读/已读）、全文搜索 |
| 治理 | 举报、后台举报处理、禁言/解禁、版主置顶/加精 |
| 统计 | 今日帖、总帖、用户数、回复数、热帖 Top5 |

## 快速开始

```powershell
# 交付包（推荐演示）
java -jar target\wanshi-forum-1.0.0.jar --spring.profiles.active=demo
# 打开 http://localhost:8080

# 开发模式
.\mvnw.cmd spring-boot:run              # 后端 8080
cd frontend; npm.cmd install; npm.cmd run dev   # 前端 5173

# 构建与质量
.\mvnw.cmd verify                       # 28 测试 + 覆盖率
cd frontend; npm.cmd run lint; npm.cmd run typecheck; npm.cmd run test:unit; npm.cmd run build
.\scripts\build.ps1                     # 前端构建 + 拷贝 dist + 打包 jar

# 验收（需先启动 demo 实例）
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\acceptance.ps1
```

**演示账号**：`admin`（管理员）/ `mod`（版主）/ `alice`、`bob`、`carol`（用户），密码统一 `demo1234`。

> 常见问题：`mvn` 不在 PATH 用 `.\mvnw.cmd`；`npm.ps1` 被策略阻止用 `npm.cmd`；Maven 慢加 `-s settings-aliyun.xml`；
> 演示数据重置：停止服务 → 删除 `data/` → 重启（勿强杀正在写库的进程）。

## 4 个 Sprint

| Sprint | Goal | 版本 | 点 | 状态 |
|---|---|---|---|---|
| S1 | 注册登录后浏览版块与分页帖子 | v0.1 | 16 | ✅ 实现 / 🟡 PO 待确认 |
| S2 | 发 Markdown 帖、回复带楼层 | v0.2 | 18 | ✅ / 🟡 |
| S3 | 搜索、点赞、通知、置顶加精 | v0.3 | 16 | ✅ / 🟡 |
| S4 | 举报、后台、统计、交付包 | v1.0 | 14 | ✅ / 🟡 |

## 文档地图

| 文档 | 内容 |
|---|---|
| [00 项目章程](docs/00-项目章程.md) | 背景、愿景、范围、成功标准 |
| [01 Scrum 过程定义](docs/01-Scrum过程定义.md) | 角色、事件、工件、DoR/DoD、度量、红线 |
| [02 发布计划与 Sprint 路线图](docs/02-发布计划与Sprint路线图.md) | 4 个 Sprint 与产品待办 |
| [03 质量与测试策略](docs/03-质量与测试策略.md) | 测试金字塔、安全基线、质量门禁 |
| [04 风险管理](docs/04-风险管理.md) | 20 条风险与预案、环境实测 |
| [05 交付物与仓库结构](docs/05-交付物清单与仓库结构.md) | 交付物、目录、架构、演示脚本 |
| [06 记录模板](docs/06-记录模板.md) | 站会/评审/回顾/ADR/缺陷模板 |
| [07 架构设计](docs/07-架构设计.md) | 模块、数据模型、ADR |
| [08 API 摘要](docs/08-API摘要.md) | 全部接口与错误码 |
| [09 用户手册](docs/09-用户手册.md) | 安装、操作、FAQ |
| [10 演示脚本](docs/10-演示脚本.md) | 5 分钟演示流程 |
| [11 项目总结](docs/11-项目总结.md) | 结果、度量、反思 |
| [测试用例总表](docs/测试用例总表.md) | 20 条验收 + 10 条安全用例 |
| [度量记录](docs/度量记录.md) | 速度、覆盖率、性能 |
| [变更日志](docs/变更日志.md) | 两次规划变更 |
| Sprint 记录 | [S1](docs/sprints/sprint-1/计划.md) · [S2](docs/sprints/sprint-2/计划.md) · [S3](docs/sprints/sprint-3/计划.md) · [S4](docs/sprints/sprint-4/计划.md) |

## 仓库结构

```
项目/
├─ pom.xml / mvnw / .mvn/                 # 后端（根工程）
├─ src/main/java/com/wanshi/forum/        # config / common / user / board / post / reply / tag / like / notification / report / admin / markdown
├─ src/main/resources/                     # application.yml、db/migration V1–V4、static（构建产物）
├─ src/test/java/                          # 28 个后端测试
├─ frontend/                               # Vue 3 + TS + Vite（9 个测试）
├─ scripts/                                # dev / build / demo / reset-db / acceptance
├─ settings-aliyun.xml                     # Maven 镜像（可选）
└─ docs/                                   # 过程与设计文档
```

## 角色分工（单人 Scrum 裁剪）

| 角色 | 承担者 |
|---|---|
| 产品负责人 PO | 用户（验收、排序） |
| Scrum Master | Lead（AI 代理） |
| 开发团队 | Lead（AI 代理） |

> 偏差声明见 [01 Scrum 过程定义 · 第 11 节](docs/01-Scrum过程定义.md)。

## 后续建议

PostgreSQL / 对象存储 / HTTPS / 限流审计；收藏、@提醒、草稿、全文检索；GitHub Actions、Playwright、Docker Compose。

## 变更记录

| 版本 | 日期 | 内容 |
|---|---|---|
| v1.0 | 2026-12-02 | 4 个 Sprint 完成，交付 v1.0.0 |
| v1.2 | 2026-12-02 | 选题确定为万事论坛 |
| v1.1 | 2026-12-02 | 技术栈改为 Vue 3 + Spring Boot |
| v1.0 初版 | 2026-12-02 | 初版规划 |
