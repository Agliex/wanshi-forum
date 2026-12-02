# 万事论坛 · 轻量社区论坛

> 用 Scrum 交付的社区论坛：**4 个 Sprint × 1 周**，**Vue 3 + Spring Boot** 前后端分离。
> 版块 · 发帖 · 回复 · 搜索 · 通知 · 举报治理，单机一条命令跑起来。

**技术栈**：Java 17 · Spring Boot 3.3 · Spring Security + JWT · JPA · H2/Flyway · commonmark + OWASP Sanitizer ｜ Vue 3 · TypeScript · Vite · Pinia · Element Plus

---

## 项目状态

| 阶段 | 计划 | 状态 |
|---|---|---|
| M0 过程规划 | 2026-12-02 | ✅ 规划文档 v1.2 |
| M1 v0.1 能看 | 2026-12-08 | 🟡 实现完成，待 PO 验收 |
| **M2 v0.2 能写** | 2026-12-15 | 🟡 **实现完成（12-02 提前），待 PO 验收** |
| M3 v0.3 能找 | 2026-12-22 | 🟡 **实现完成（12-02 提前），待 PO 验收** |
| M4 v1.0 能管 | 2026-12-29 | ⬜ 未开始 |
| M5 总结与缓冲 | 2026-12-31 | ⬜ 未开始 |

**当前版本**：v0.3 ｜ 累计实现 50 点（S1 16 + S2 18 + S3 16）
**后端**：22 个测试 · **前端**：9 个测试 · 构建与冒烟全部通过

## 已实现

| 模块 | 能力 | 版本 |
|---|---|---|
| 账号 | 注册 / 登录 / JWT / BCrypt / 401 拦截 | v0.1 |
| 版块 | 4 个种子版块、版块页分页、置顶优先 | v0.1 |
| 首页 | 版块卡片 + 最新帖子 | v0.1 |
| 帖子 | 发帖、Markdown 渲染、XSS 消毒、详情、浏览数 | v0.2 |
| 回复 | 楼层号、Markdown、删除 | v0.2 |
| 编辑 | 作者编辑/删除、非作者 403 | v0.2 |
| 标签 | 最多 3 个、自动复用 | v0.2 |
| 编辑器 | 双栏编辑 + 实时预览（服务端渲染） | v0.2 |
| 搜索 | 标题/正文关键词、分页、通配符转义 | v0.3 |
| 点赞 | 幂等、取消、详情 liked 状态 | v0.3 |
| 通知 | 被回复提醒、未读红点、全部已读 | v0.3 |
| 个人主页 | 昵称/角色/帖子数/回复数 + 我的帖子 | v0.3 |
| 版主 | 置顶 / 加精（普通用户 403） | v0.3 |
| 工程 | SPA 回退、种子数据、Flyway V1–V3 | v0.1–v0.3 |

## 快速开始

```powershell
# 环境：JDK 17+、Node 20+（Maven 由仓库内置 mvnw 提供）
.\mvnw.cmd -B clean verify          # 编译 + 17 个测试
.\mvnw.cmd spring-boot:run          # http://localhost:8080

# 前端开发（另开终端，可选）
cd frontend
npm.cmd install
npm.cmd run dev                     # http://localhost:5173，/api 代理到 8080

# 一键交付
.\scripts\build.ps1
java -jar target\wanshi-forum-0.3.0.jar --spring.profiles.active=demo
```

**演示账号**：`admin / mod / alice / bob / carol`，密码统一 `demo1234`。

> 演示数据重置：先停止服务（Ctrl+C 或结束 java 进程），删除 `data/` 后重启，Flyway 与种子数据会自动重建。
> 不要强制结束正在写库的进程，否则 H2 文件可能残留锁定状态（见 BUG-002）。

> 本机注意：`npm.ps1` 被执行策略阻止，统一用 `npm.cmd`；`mvn` 不在 PATH，统一用 `.\mvnw.cmd`。
> Maven Central 慢时可加 `-s settings-aliyun.xml`。

## 开发工具与 Git 工作流

本项目采用 **单仓库（monorepo）+ 两个 IDE** 的方式管理：

| 层 | 工具 | 打开位置 |
|---|---|---|
| 后端 / 数据库 / 文档 | IntelliJ IDEA Community（Java + Maven） | 项目根目录（含 `pom.xml`） |
| 前端 | VS Code（Vue + TypeScript） | `frontend/` 子目录 |
| 版本管理 | Git（唯一事实来源） | 根目录 |

> IDEA **Community** 版不包含 Vue/JS 支持，所以前端用 VS Code；如果使用 IDEA Ultimate 或 WebStorm，也可以只用一个 IDE 打开根目录。

### 在 IDEA 中打开后端

1. `File → Open` 选择项目根目录（识别到 `pom.xml` 后按 Maven 工程导入）；
2. `Settings → Build Tools → Maven → Maven home` 选择 **Use Maven wrapper**（即仓库内 `./mvnw`）；
3. `Project Structure → SDK` 选择 **JDK 17**；
4. 右键 `frontend/node_modules`、`frontend/dist`、`target`、`data` → **Mark Directory as → Excluded**，避免索引卡顿；
5. 运行 `WanshiForumApplication`，或 Maven 面板执行 `spring-boot:run`。

### 在 VS Code 中打开前端

1. `File → Open Folder` 选择 **`frontend/`**（不要打开根目录，避免 TypeScript 扫描后端）；
2. 首次打开按提示安装推荐扩展：**Vue - Official**、**ESLint**、**EditorConfig**（配置见 `frontend/.vscode/`）；
3. 终端命令统一用 `npm.cmd`（本机 PowerShell 执行策略禁用了 `npm.ps1`）；
4. 常用：`npm.cmd run dev` / `lint` / `typecheck` / `test:unit` / `build`。

### Git 约定

| 项 | 约定 |
|---|---|
| 主分支 | `main`，始终保持可构建、可演示 |
| 功能分支 | `feat/US-07-post-editor`、`fix/xxx`，一个故事一条分支 |
| 提交信息 | `feat(post): US-07 发帖接口与编辑器`（Conventional Commits） |
| 发布 | 每个 Sprint 评审通过后合并 `main` 并打 tag：`v0.1` / `v0.2` / `v1.0` |
| 不入库 | `target/`、`frontend/node_modules/`、`frontend/dist/`、`data/`、`static/` 构建产物、`*.log`（已在 `.gitignore`） |
| 远程备份 | 建议推到 GitHub / Gitee 私有仓库（`git remote add origin <url>`） |

```powershell
git init -b main                       # 已初始化
git add -A
git commit -m "chore: v0.2 基线"
git tag -a v0.2 -m "v0.2 能写：帖子/回复/编辑/标签"
git remote add origin <你的仓库地址>
git push -u origin main --tags
```

两个 IDE 同时打开同一份代码不会冲突：它们只是编辑器，**Git 负责版本与合并**。注意不要在两边同时修改同一个文件后互相覆盖保存。

## 验证结果（2026-12-02）

| 检查 | 结果 |
|---|---|
| 后端 `mvn test` | ✅ 22 tests（认证 4 / 版块 4 / 发帖回复 4 / 消毒 5 / 社交 5） |
| 前端 `lint / typecheck / test / build` | ✅ 9 tests，dist 构建成功 |
| Flyway | V1 → V2 → V3 迁移成功 |
| 冒烟 | 搜索命中、点赞幂等、通知未读 1→0、版主置顶、普通用户 403、SPA 刷新 200 |
| 启动 | 7.7s（含迁移与种子） |

## Sprint 一览

| Sprint | 日期 | Goal | 版本 | 点 | 状态 |
|---|---|---|---|---|---|
| S1 | 12-02 ~ 12-08 | 注册登录后浏览版块与分页帖子 | v0.1 | 16 | 🟡 待验收 |
| S2 | 12-09 ~ 12-15 | 发 Markdown 帖、回复带楼层 | v0.2 | 18 | 🟡 待验收 |
| S3 | 12-16 ~ 12-22 | 搜索、点赞、通知、置顶加精 | v0.3 | 16 | 🟡 待验收 |
| S4 | 12-23 ~ 12-29 | 举报、后台治理、统计、交付 | v1.0 | 14 | ⬜ |

## 文档地图

| 文档 | 内容 |
|---|---|
| [00 项目章程](docs/00-项目章程.md) | 背景、愿景、范围、成功标准 |
| [01 Scrum 过程定义](docs/01-Scrum过程定义.md) | 角色、事件、工件、DoR/DoD、度量 |
| [02 发布计划与 Sprint 路线图](docs/02-发布计划与Sprint路线图.md) | 4 个 Sprint、26 条待办 |
| [03 质量与测试策略](docs/03-质量与测试策略.md) | 测试金字塔、XSS/越权用例、门禁 |
| [04 风险管理](docs/04-风险管理.md) | 20 条风险与预案 |
| [05 交付物与仓库结构](docs/05-交付物清单与仓库结构.md) | 交付物、目录、演示脚本 |
| [06 记录模板](docs/06-记录模板.md) | 站会/评审/回顾/ADR 模板 |
| [07 架构设计](docs/07-架构设计.md) | 模块、数据模型、API、ADR |
| [08 度量记录](docs/度量记录.md) | 速度、燃尽、缺陷 |
| [变更日志](docs/变更日志.md) | 规划变更 |
| Sprint 记录 | [S1](docs/sprints/sprint-1/计划.md) · [S2](docs/sprints/sprint-2/计划.md) |

## 仓库结构

```
项目/
├─ pom.xml / mvnw / .mvn/                 # 后端（根工程）
├─ src/main/java/com/wanshi/forum/        # config / common / user / board / post / reply / tag / markdown
├─ src/main/resources/                     # application.yml、db/migration(V1,V2)、static
├─ src/test/java/                          # 17 个后端测试
├─ frontend/                               # Vue 3 + TS + Vite（9 个测试）
├─ scripts/                                # dev / build / demo / reset-db
├─ settings-aliyun.xml                     # Maven 镜像（可选）
└─ docs/                                   # 过程与设计文档
```

## 下一步（Sprint 4，12-23 起）

1. 举报（原因、后台待处理）
2. 管理后台（版块 CRUD、禁言/解禁、举报处理）
3. 站点统计（今日帖、总帖、热帖 Top5）
4. 种子扩充、用户手册、20 条验收用例、v1.0 交付包

## 变更记录

| 版本 | 日期 | 内容 |
|---|---|---|
| v1.2 | 2026-12-02 | 选题确定为万事论坛 |
| v1.1 | 2026-12-02 | 技术栈改为 Vue 3 + Spring Boot |
| v1.0 | 2026-12-02 | 初版规划 |
