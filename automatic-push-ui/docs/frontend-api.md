# 小白鸽 App 前端 API 对齐说明（MVP 第一阶段）

本文档对应研发已完成的后端说明：`automatic-push/doc/mvp-app-api.md`。  
前端实现位于 `automatic-push-ui/src/api/xbg/`，页面请求已按此对接。  
**不要再使用或保留信号蜂巢遗留的 `/trading` 业务前缀。**

## 1. 统一约定

- 返回体：`R { code, msg, data }`。前端 `unwrap` 将 `code === 0` 或 `code === 200` 视为成功；失败抛出 `msg`，并读取 `data.errorCode`，不编造成功。
- 分页请求参数：`current`、`size`。响应为 MyBatis-Plus `Page`：`records`、`current`、`size`、`total`、`pages`。
- 列表是否还有更多：**只用本批 `records.length >= size` 判断**，不读 `total` / `pages`。交互为下拉刷新 + 触底/内容高度加载更多。
- 业务接口需登录。租户隔离由服务端按当前登录用户的 `tenant_id` 处理，前端不传 `tenant_id`。
- 字段为 Jackson camelCase（如 `assetsId`、`isPublic`、`draftId`、`publishUsed` / `publishLimit`）。
- 后端本身没有 context-path，端口 5001，Controller 在根路径（`/assets`、`/draft`、`/publish`、`/mine`、`/appuser`、`/appmobile`、`/login` 等）。业务路径不要加 `/trading`。
- **当前联调走本机网关**：`VITE_APP_BASE_URL=http://127.0.0.1:9999`，`VITE_PUSH_API_PREFIX=/push`。`/push` 是网关识别小白鸽后端的前缀，网关再转发到 `http://127.0.0.1:5001`。后端本身仍无 context-path。不要再直连 5001 作为当前生效值。
- 本机直连后端仅作备选：`VITE_APP_BASE_URL=http://127.0.0.1:5001`，且 `VITE_PUSH_API_PREFIX` 保持空。
- 业务接口（含四模块和 `/appuser`、`/appmobile`、`/login` 等）由 `src/utils/request/index.ts` 拦截器与 `apiPath()` 追加 `/push`。已带前缀的不重复添加。
- 认证令牌走独立 auth 服务：`POST /auth/oauth2/token` **不加** `/push`（`isAuthServicePath` 排除 `/auth/**`，以及遗留的 `/api/auth/**`）。不要把 `/push` 设成全局所有请求的前缀。最终完整 URL 形如 `http://127.0.0.1:9999/auth/oauth2/token`，不是 `.../push/auth/oauth2/token`。
- 登录页图形验证码等手动拼接的地址也要加 `/push`，例如 `http://127.0.0.1:9999/push/appmobile/image`。
- 「是否公开」界面默认开启；确认/提交时若未传 `isPublic`，服务端按 `1`；中间保存未传则保留原值。不要因表 DEFAULT 0 而把 UI 默认改成关闭，也不改表。
- AI 配置 / 生成与发布平台绑定已按官方文档对接；只有 `generated && body` 才写入正文，只有拿到 `authUrl` 才跳转官方授权页，**不假装成功**。环境未就绪（新表 SQL 未执行、平台 Key / OAuth 凭证未配置）时按 `data.errorCode` 与 `msg` 如实展示。
- 定时发布只入库，暂不自动调度。
- 官方实际生成模型目前是 DeepSeek；其它厂商未实现时返回 `AI_MODEL_NOT_IMPLEMENTED`。

## 2. 前端封装

| 模块 | 文件 | 对象 |
| --- | --- | --- |
| 路径前缀 | `src/api/xbg/config.ts` | `apiPath()` / `PUSH_API_PREFIX` |
| 类型 | `src/api/xbg/types.ts` | 与 Java VO/DTO 对齐 |
| 请求 | `src/api/xbg/http.ts` | `ingestApi` / `draftApi` / `publishApi` / `mineApi` / `plansApi` |
| 导出 | `src/api/xbg/index.ts` | 以上全部 |

登录、注册、改密、验证码、用户资料等认证接口写在原有 `src/api`（已去掉 `/trading` 前缀），例如：

- `POST /auth/oauth2/token`
- `POST /appuser/register`
- `PUT /appuser/edit`（改密传 `password`，改手机传 `mobile` + `mobileCode`）
- `GET /appuser/home`
- `POST /login/forgotPassword`
- `GET /appmobile/{mobile}`、`POST /appmobile/sendSms`、`GET /appmobile/image`

图形验证码地址为 `${BASE}/appmobile/image`。

## 3. 已对接的业务接口

### 选品 `/assets`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/sources/list` | 内容源列表（只读，非分页） |
| GET | `/assets/page` | 素材分页，参数 `sourceId`；返回 `title` / `summary`、`selected`、`draftId` |
| GET | `/assets/{assetsId}` | 素材详情 |
| POST | `/assets/{assetsId}/select` | 选入作品池，创建草稿（正文可为空） |
| POST | `/assets/{assetsId}/discard` | 丢弃素材 |

### 创作 `/draft`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/draft/pool/list` | 作品池分页，参数 `status`、`uncreatedOnly` |
| GET | `/draft/{id}` | 草稿详情 |
| PUT | `/draft/{id}` | 中间保存；未传 `isPublic` 保留原值 |
| POST | `/draft/{id}/confirm` | 确认；未传 `isPublic` 按 1 |
| POST | `/draft/manual` | 手动入库，需 `title` + `body` |
| POST | `/draft/{id}/generate` | 请求体 `promptStyle`（`humor`/`news`/`discuss`/`roast`/`custom`，也兼容中文）、`prompt`、可选 `persona`。超时 120s。成功且 `generated=true` 并含 `body` 才写入正文。失败展示 `msg` 与 `data.errorCode`（含 `AI_MODEL_NOT_SELECTED` 跳转配置页）。 |
| POST | `/draft/{id}/cancel` | 取消草稿 |

创作列表页面当前按状态 0/1/2/3 筛选（柳枝已改）。下方缺口 2 仍描述接口能力缺口，本期未扩围改接口。

生成前会 `GET /mine/ai-config`，仅 `configured=true` 才请求生成；未配置则引导去配置页，不再暗中当成已选 DeepSeek。生成按钮：只有 `generated && body` 才写入正文，否则展示错误，不假装成功。确认后跳到 `/pages/publish/detail?draftId=` 进入提交态（因为未提交的确认稿不会出现在任务列表）。

### 发布 `/publish`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/publish/job/list` | 任务分页，`tab=unpublished\|published\|allPlatform\|failed\|all` |
| GET | `/publish/job/{id}` | 任务详情 |
| GET | `/publish/job/{id}/preview` | 预览，不真正发布；需要已有 job |
| POST | `/publish/submit` | 提交。字段：`draftId`，`publishType` 1立即 / 2定时，`scheduledTime`，`isPublic`，`title`，`body`，`channelAccountIds`。未确认会被拒绝；未传 `isPublic` 按 1 |
| PUT | `/publish/job/{id}` | 改任务；未传 `isPublic` 保留原值 |
| POST | `/publish/job/{id}/retry` | 重试 |
| POST | `/publish/job/{id}/cancel` | 取消任务 |
| GET | `/publish/platforms` | 官方平台目录（`code`/`name`/`bound`/`oauthConfigured`/`channelAccountId`/`bindStatus` 等，不含令牌）。请求失败时界面才降级到预置清单 |
| GET | `/publish/platforms/{platformCode}/auth-url` | 返回 `authUrl`（另有 `authorizeUrl`、`callbackUrl`、`state`）。拿到地址后再跳官方授权页。`BIND_OAUTH_NOT_CONFIGURED` 等错误如实展示，不跳虚构页 |


立即发布可能因官方凭证未配置失败，界面展示服务端 `lastErrorMsg` / `msg`，不假装成功。定时发布成功提示「已入库，当前不会自动调度」。无 job 时不能预览，会提示先提交。

### 套餐 `/plans`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/plans` | App 只读套餐目录（**已落地**）。`data` 为数组，无启用中套餐时为 `[]`。`content` 可能是已解析对象或原字符串。字段见 §4.2。不要用管理端 `/plan/page` |

### 我的 `/mine`

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/mine/profile` | 个人资料（含订阅、配额摘要） |
| GET | `/mine/subscription` | **会员订阅**，不是内容源 |
| GET | `/mine/quota` | 配额 |
| GET | `/mine/pool/page` | 作品池（「我的」快捷入口仍跳到创作页） |
| GET | `/mine/published/page` | 已发布（快捷入口跳到发布列表） |
| GET | `/mine/bindings` | 绑定账号列表，**不含 token**。`status`：0 可勾选，1 失效，2 已解绑。`platformCode` 小写 |
| GET | `/mine/ai-config` | 当前 AI 配置。字段：`configured`、`provider`、`keySource`、`keyMasked`、`recommendedProvider`（仅展示，未保存时 `configured=false`，不把推荐当成已选）。前端走主路径，不用别名 `GET /ai/config` |
| PUT | `/mine/ai-config` | 保存 AI 配置。入参 `provider`、`keySource`，仅 `keySource=user` 时传 `apiKey`（只写不读）。保存成功后再 GET 刷新。不回显完整 key。不用别名 `POST /ai/config` |


内容源列表走 `GET /source/list`，只读。发布详情的「绑定」已对接 `GET /publish/platforms/{platformCode}/auth-url`；「我的」绑定页的解绑等操作本期未扩围。会员订阅页（`pages/mine/plans`）会请求 `GET /plans` 目录，并继续用 `GET /mine/subscription` / `GET /mine/quota` 展示当前状态；支付/下单尚未对接，订阅按钮不会假装成功。设置页的语言、时区只保存在本机。消息页为诚实空态。

## 4. 缺口清单（请转研发，前端未invent接口）

第 16 条已按柳枝更正后的联调方式配置（本机网关 9999 + `/push`），第 17 条结论不变，见下表「已确认」说明。A1–A5 已按最新 `doc/mvp-app-api.md` 对接（见 §4.1）。其余缺口（1–15、18）仍待柳枝定范围后再补，本期未扩围；**不会假装尚未补的能力已经可用**（例如内容源管理、二次创作筛选、套餐目录下单、locale/timezone 写入、解绑、X 发布在官方凭证未就绪时的成功等）。

| # | 路径 / 范围 | 缺什么 | 前端为何需要 |
| --- | --- | --- | --- |
| 1 | `GET /draft/pool/list` | 无「二次创作」筛选参数 | 视觉稿有「二次创作」Tab。当前只提示不支持，未假装过滤。 |
| 2 | `GET /draft/pool/list` | 无「仅已创作」参数（已有正文 / `generated`） | `uncreatedOnly` 只覆盖未创作。「已创作」只能在当前批次客户端过滤，翻页不完整。 |
| 3 | `/source/list` | 仅 GET 列表，无新增 / 编辑 / 启停 / 手动采集 | 视觉稿「我的订阅」要管理内容源。当前页面只读。 |
| 4 | `GET /mine/subscription` | 该路径是会员订阅，不是内容源 | 与视觉稿「我的订阅」（内容源）同名不同义。前端入口已改指向内容源只读列表，但命名需产品与接口对齐。 |
| 5 | `GET /mine/bindings` | 「我的」绑定页仍只读（解绑等未做）。发布详情已可用官方授权 URL 发起绑定，回调由后端 `GET /bind/{platform}/callback` 完成换票 | 提交发布仍走 `channelAccountIds`。授权完成后需返回 App 再刷新列表。 |
| 6 | 用户 / 租户设置 | 无 locale、timezone 写入接口（`PUT /appuser/edit` 只覆盖资料 / 密码 / 手机） | 设置页只能把语言和时区存在本机，无法与账号同步。 |
| 7 | 套餐目录 / 下单 | **`GET /plans` 已落地。** 支付/下单仍未实现。不要用管理端 `GET /plan/page`。 | 会员订阅页以服务端目录渲染三档月/年卡；`data=[]` 时诚实空态，不写死种子价。当前订阅与配额仍走 `/mine/subscription`、`/mine/quota`。订阅按钮不假装支付成功。详见 §4.2。 |
| 8 | 消息 / 公告 / 反馈 | 本服务无对应 App 控制器 | 消息页诚实空态。反馈入口仍指向遗留 `packages/pages/feedback`，不能当作已通。 |
| 9 | `GET /publish/job/{id}/preview` | 必须已有 job，不能对「已确认未提交」的草稿预览 | 视觉稿在发布前要预览。当前无 job 时提示先提交；预览本身不会发布。 |
| 10 | `GET /publish/job/list` | 只返回已提交的任务，已确认但未 `POST /publish/submit` 的草稿不会出现 | 「未发布」Tab 容易被理解成包含已确认待提交。前端在确认后跳到发布详情的 `draftId` 提交态。建议提供待提交列表，或让 unpublished 包含已确认未提交草稿。 |
| 11 | `POST /assets/{assetsId}/select` 与 discard | 丢弃后不能再选入（后端拒绝「该素材已被丢弃，不能再选入作品池」） | 若产品允许反悔，需要恢复接口或允许重新 select。 |
| 12 | `POST /draft/manual` | 必须同时传 `title` 和 `body`，不接受只填出处 URL | 原规则/视觉稿可按标题 + 出处入库。前端已按现接口要求标题和正文，并说明限制。 |
| 13 | `GET /publish/job/list?tab=allPlatform` | 若服务端先分页再内存过滤，本批条数可能不足 `size`，前端会误判没有更多 | 列表加载规则只用本批条数。需要服务端「先过滤再分页」或明确分页语义。 |
| 14 | `POST /draft/{id}/generate` | **前端已按官方文档对接。** 若库表 SQL 未执行或平台/用户 Key 未配置，会返回相应 `errorCode`，界面如实展示，不假装成功。 | 视觉稿有「根据源素材生成」。只有 `generated && body` 才写入正文。 |
| 15 | 发布执行 | X 官方发布仍为骨架；定时任务只入库不调度 | 立即发布失败需返回并展示 `lastErrorMsg`。前端已按失败/仅入库处理，不会假成功。 |
| 16 | 网关前缀 | **已确认（柳枝更正）。** 后端本身仍无 context-path，端口 5001，Controller 在根路径。 | 当前联调走本机网关：`VITE_APP_BASE_URL=http://127.0.0.1:9999`，`VITE_PUSH_API_PREFIX=/push`。`/push` 是网关识别前缀，网关转发到 `http://127.0.0.1:5001`。业务接口加 `/push`；`POST /auth/oauth2/token` 不加 `/push`。不要再直连 5001。业务 API 不要走 `/trading`。 |
| 17 | `GET /appuser/home` 与 `GET /mine/profile` | **已确认。** 「我的」资料以 `GET /mine/profile` 为准。 | 首页已使用 `/mine/profile`，保持不变。`GET /appuser/home` 只适合登录后取认证侧基本资料，不要改成「我的」主接口，也不要在「我的」首页改用它。 |
| 18 | 遗留 `src/api` 模块 | `feedback`、`message`、`news`、`contract`、`order`、`ai`、文件上传、微信、version、`/login/oaCodeUrl`、`/appuser/cp/*` 等已去掉 `/trading`，但未必属于本服务 | 四模块未再调用它们。请确认哪些仍有效，避免误打到错误服务。 |

说明：`.env` 里 `VITE_QUOTE_WS_URL` 仍指向 `/trading/ws/info`，这是行情 WebSocket 基础设施，不是四模块业务 API 前缀，本期仍未改其路径。业务 API 不要走 `/trading`。

## 4.1 A1–A5 已按官方文档对接（2026-11-26）

以下以最新 `doc/mvp-app-api.md` 为准。前端走主路径，不用别名。环境未就绪（`scripts/push-ai-bind.sql` 尚未由柳枝执行、平台 DeepSeek Key 或各平台 OAuth 凭证未配置）时，页面按 `data.errorCode` 与 `msg` 如实提示，**不假装生成或绑定成功**。

| # | 官方路径与字段 | 前端行为 |
| --- | --- | --- |
| A1 | `POST /draft/{id}/generate`，请求体 `promptStyle` / `prompt` / 可选 `persona`。成功返回草稿 VO 且 `generated=true`，含 `title`/`body`。文档另有兼容字段 `stylePrompt`/`customPrompt`，前端发送官方字段名。 | 创作页提交风格与提示词；仅 `generated && body` 写入正文。`AI_MODEL_NOT_SELECTED` 提示并跳转 AI 配置页。其它码展示 i18n 文案（可叠加服务端 `msg`）。 |
| A2 | 主路径 `GET /mine/ai-config`：`configured`、`provider`、`keySource`、`keyMasked`，另有文档字段 `recommendedProvider`（仅展示）。未保存选型时 `configured=false`。别名 `GET /ai/config` 不用。 | 进入创作生成流和 AI 配置页都会拉取。只用真实 `configured` 判断，不把推荐/DeepSeek 暗当成已配置。已存 key 只显示 `keyMasked`。 |
| A3 | 主路径 `PUT /mine/ai-config`：`provider`、`keySource`，仅 `keySource=user` 时传 `apiKey`。别名 `POST /ai/config` 不用。 | 配置页真实保存；成功后再 GET 刷新，清空刚输入的完整 key。失败如实提示（如 `AI_USER_KEY_MISSING`、`AI_CIPHER_MISSING`）。 |
| A4 | `GET /publish/platforms`：官方目录 VO，含 `code`/`name`、`bound`、`oauthConfigured`、`channelAccountId`、`bindStatus` 等绑定展示字段，不含令牌。`code` 小写：`x` / `instagram` / `toutiao` / `douyin` / `xiaohongshu`。 | 发布页「选择平台」以该目录为主；仅请求失败时降级预置清单并提示。目录外的 `GET /mine/bindings` 账号仍会显示。可勾选条件：绑定且状态 0。 |
| A5 | `GET /publish/platforms/{platformCode}/auth-url` 返回 `authUrl`（另有 `authorizeUrl`、`callbackUrl`、`state`）。回调是后端 `GET /bind/{platform}/callback`（成功为简单 HTML「绑定成功，请返回 App」）。状态仍用 `GET /mine/bindings`（0 可勾选，1 失效，2 已解绑）。 | 拿到 `authUrl` 后再用系统浏览器/外链打开官方授权页，不自造授权页。`BIND_OAUTH_NOT_CONFIGURED` 等错误如实展示。跳转前不改成已绑定；从授权页返回后 `onShow` 刷新目录与绑定，也可手动点「刷新绑定」。提交仍走 `POST /publish/submit` 的 `channelAccountIds`。 |

回调回到 App 受限于后端返回的简单 HTML（无 App 深链自动拉回）。H5 用新窗口打开授权页时，可能不会触发页面 `onShow`，需手动刷新绑定。

## 4.2 会员套餐目录（`GET /plans`，已落地）

前端会员订阅页路径：`pages/mine/plans`（「我的」配额区已跳到此处）。官方说明见 `doc/mvp-app-api.md` §3.4。**不要**复用遗留 `packages2/pages/membership/subscribe`，**不要**调用管理端 `GET /plan/page` / `GET /plan/{id}`。

| 项 | 约定 |
| --- | --- |
| 主路径 | `GET /plans`（需登录，经网关为 `/push/plans`）。Controller：`PlanAppController`。返回启用中套餐：`status=0` 且 `delete_mark=0`，按 `sort_order` 升序，其次 `id`。含试用和付费档；前端自行把试用从月/年付费卡中筛掉 |
| 返回 | `R { code, msg, data }`，`data` 为套餐**数组**（不是分页）。无启用中套餐（含库里尚无种子）时返回 `[]`，不编造目录 |
| 字段 | 与 `PlanCatalogVO` 对齐：`id`、`planCode`、`planName`、`planType`（0试用 1付费）、`periodType`（0天 1月 2年）、`periodValue`、`quotaAccount`、`quotaPublishMonth`、`quotaAiMonth`、`quotaSource`、`priceAmount`、`currency`、`sortOrder`、`content`。不返回 `ipaCode`、`remark`、`status`、时间等管理端字段 |
| `content` | 列值为合法 JSON 对象/数组时返回**已解析对象**，否则返回原字符串。约定键：`tier`（trial/creator/pro/studio）、`tagline`、`features[]`、`scheduledPublish`、`quotaScope`、`publicSourcesIncluded`、`expireRule`、`warnPercent`、`yearPayMonths`。前端须兼容对象与字符串两种形态（对象直接用；字符串先安全 parse，失败则忽略 JSON 派生字段）。**售价与配额以列值为准**，不用 JSON 数字覆盖。月卡/年卡同一 `tier` 切换周期 |
| 当前状态 | 仍用现有 `GET /mine/subscription`、`GET /mine/quota` |
| 支付 | **尚未对接**。订阅按钮只提示支付未就绪，不改套餐状态 |
| 前端现状 | 已请求 `GET /plans` 并用返回数组渲染三档月/年卡。请求失败展示错误；`data=[]` 或没有对应周期的付费档时诚实空态，不写死种子价格。试用不进入月/年付费档切换。仍可看到当前订阅与配额 |



## 5. 明确未做的事

- 未改任何表结构、未执行任何 SQL（包括未跑 `scripts/push-ai-bind.sql`），未改后端 Java。
- 未改联调环境变量：仍是 `VITE_APP_BASE_URL=http://127.0.0.1:9999`，`VITE_PUSH_API_PREFIX=/push`，登录令牌不加 `/push`。
- 未覆盖柳枝已改好的选品 / 创作列表 / 编辑器提交 / 作品池筛选等页面逻辑。
- 未把自拟 mock 接口当成已通；未 invent 文档没有的接口或字段。
- 未提交 git。
