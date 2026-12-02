# 08 · API 摘要（v1.0）

> 完整 OpenAPI 可在运行时访问 `/v3/api-docs` 或 `/swagger-ui.html`。
> 统一错误体：`{ "code": "...", "message": "...", "details": {...} }`。

## 认证与用户

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| POST | `/api/auth/register` | 否 | 注册并返回 token |
| POST | `/api/auth/login` | 否 | 登录 |
| GET | `/api/auth/me` | 是 | 当前用户 |
| GET | `/api/users/{username}` | 否 | 个人主页（昵称/角色/统计） |
| GET | `/api/users/{username}/posts` | 否 | TA 的帖子（分页） |

## 版块与帖子

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/api/boards` | 否 | 版块列表（含帖子数） |
| GET | `/api/boards/{id}` | 否 | 版块详情 |
| GET | `/api/boards/{id}/posts` | 否 | 版块帖子分页 |
| GET | `/api/posts` | 否 | 全站最新帖子 |
| GET | `/api/posts/{id}` | 否 | 详情（含 `contentHtml`、`liked`） |
| POST | `/api/posts` | 是 | 发帖 |
| PATCH | `/api/posts/{id}` | 是（作者/管理员） | 编辑 |
| DELETE | `/api/posts/{id}` | 是（作者/管理员） | 软删除 |
| PATCH | `/api/posts/{id}/pin` | 是（版主/管理员） | 置顶 |
| PATCH | `/api/posts/{id}/feature` | 是（版主/管理员） | 加精 |
| POST | `/api/markdown/preview` | 是 | Markdown 预览（消毒后 HTML） |

## 回复与互动

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/api/posts/{id}/replies` | 否 | 回复分页（楼层升序） |
| POST | `/api/posts/{id}/replies` | 是 | 回复（自动楼层 + 通知） |
| DELETE | `/api/replies/{id}` | 是（作者/管理员） | 删除回复 |
| POST | `/api/posts/{id}/like` | 是 | 点赞（幂等） |
| DELETE | `/api/posts/{id}/like` | 是 | 取消点赞 |
| GET | `/api/search?q=` | 否 | 搜索标题/正文 |
| GET | `/api/stats` | 否 | 站点统计与热帖 |

## 通知

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| GET | `/api/notifications` | 是 | 通知分页 + 未读数 |
| GET | `/api/notifications/unread-count` | 是 | 未读数 |
| POST | `/api/notifications/read-all` | 是 | 全部已读 |
| POST | `/api/notifications/{id}/read` | 是 | 单条已读 |

## 举报与管理

| 方法 | 路径 | 鉴权 | 说明 |
|---|---|---|---|
| POST | `/api/reports` | 是 | 举报帖子/回复 |
| GET | `/api/admin/reports?status=` | 管理员 | 举报列表 |
| POST | `/api/admin/reports/{id}/handle` | 管理员 | 处理（RESOLVED/REJECTED） |
| POST | `/api/admin/boards` | 管理员 | 新增版块 |
| PATCH | `/api/admin/boards/{id}` | 管理员 | 编辑版块 |
| DELETE | `/api/admin/boards/{id}` | 管理员 | 删除版块（有帖不可删） |
| GET | `/api/admin/users` | 管理员 | 用户列表 |
| POST | `/api/admin/users/{id}/mute` | 管理员 | 禁言/解禁 |

## 错误码

| code | HTTP | 含义 |
|---|---|---|
| VALIDATION_ERROR | 400 | 参数校验失败 |
| UNAUTHORIZED | 401 | 未登录/令牌无效 |
| BAD_CREDENTIALS | 401 | 用户名或密码错误 |
| FORBIDDEN | 403 | 无权限 |
| USER_MUTED | 403 | 账号被禁言 |
| NOT_FOUND | 404 | 资源不存在 |
| USERNAME_TAKEN | 409 | 用户名占用 |
| INTERNAL_ERROR | 500 | 服务端异常 |
