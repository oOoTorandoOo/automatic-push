# 叁个点 / automatic-push — 自媒体自动运营与推送系统

> English version: [`README.md`](README.md)

## 1. 产品定位

本项目是一套面向自媒体运营的**自动内容运营工具**：从多内容源持续拉取素材，用户筛选后经 AI 润色成稿，再一键或按任务发布到 X、抖音、小红书等平台。

核心价值不是「无脑代发」，而是把运营日常里重复的三件事串成闭环：

1. **找料**：RSS / 官方 API / 第三方检索与爬虫渠道拉取热点与长文素材
2. **成稿**：选品 → 草稿 → AI 按风格改写（DeepSeek 等）
3. **分发**：绑定各平台官方账号后提交发布，记录任务与尝试结果

---

## 2. 端到端主流程

```text
内容源配置
    │
    ▼
拉取引擎（RSS / API / 爬虫渠道）
    │  可选：外文翻译成中文
    ▼
素材库（Content Assets）
    │
    ▼
用户选品（App「选」）
    │
    ▼
草稿创作（App「创」）
    │  AI 生成 / 人工改写 / 确认
    ▼
发布（App「发」）
    │  选择已绑定账号 → 提交发布任务
    ▼
各平台官方 API 发帖
    │
    ▼
我的：已发布、配额、绑定、套餐
```

约定（MVP）：

- **确认前不自动发布**；草稿需用户确认后再进入发布链路。
- 只走各平台**官方 OAuth / 官方发帖 API**；缺凭证或换票失败时明确报错，不伪装绑定成功。
- AI 成功生成才写入正文并记配额；失败不空成功、不编造正文。
- 渠道令牌与用户 AI Key **加密落库**，不进 Git、不在日志中打印明文。

---

## 3. 仓库模块结构

Maven 多模块（父工程 `com.yshan.push:automatic-push`，继承 `fx-platform-bom`）：

| 模块                     | 说明                                                                              |
| ------------------------ | --------------------------------------------------------------------------------- |
| `automatic-push-api`     | 公共 DTO / VO / 实体约定、对外模型                                                |
| `automatic-push-fetch`   | **内容拉取与翻译**：Provider 路由、RSS、X/HN/Medium/Apify 等拉取实现、翻译客户端  |
| `automatic-push-service` | **业务域**：选品、草稿、AI 生成、发布任务、渠道绑定、配额套餐、账号等 Service     |
| `automatic-push-web`     | **可运行 Web 服务**：Controller、`bootstrap.yml`、打包为 `automatic-push-web.jar` |
| `automatic-push-ui`      | **Uni-app 前端**（H5 / App / 小程序等多端），包名 `xiaobaige-ui`                  |
| `scripts/`               | 部署脚本、SQL 种子与增量脚本                                                      |
| `doc/`                   | 接口与运营说明（如 `mvp-app-api.md`、提示词、搜索操作符等）                       |

依赖关系概览：

```text
automatic-push-web
        │
        ├── automatic-push-service
        │         ├── automatic-push-api
        │         └── automatic-push-fetch
        │                   └── automatic-push-api（及外部 Feign：yctp-external-api 等）
        └── fx 平台组件（Nacos、Security、MyBatis-Plus、Feign…）
```

---

## 4. 内容拉取（素材侧）

### 4.1 Provider 模型

拉取统一走 `ContentProviderSerivce` + `ContentProviderRouter`：按内容源上的 `provider` 找到对应实现，执行 `fetch(ContentSource)`，得到 `FetchSnapshot` / `FetchedItem` 列表，再入库为素材资产。

当前已落地的提供方（`ProviderTypeEnum`）：

| Code         | 说明                                                             |
| ------------ | ---------------------------------------------------------------- |
| `X`          | X（Twitter）相关拉取；含官方/代理检索渠道（如 Sorsa 等热帖搜索） |
| `HN`         | Hacker News                                                      |
| `HN_ALGOLIA` | Hacker News Algolia 检索                                         |
| `MEDIUM`     | Medium                                                           |
| `APIFY`      | Apify 任务结果等第三方抓取能力                                   |

另有 RSS 相关客户端与入库逻辑（见 `automatic-push-fetch` 下 `rss` 包及 `ContentAssetsServiceImpl`），用于订阅类源。

### 4.2 拉取后处理

- 按源配置（`source_config` JSON）控制查询词、语言、分页游标等。
- 非中文素材可走**翻译管线**（`TranslateDispatchService` / 多厂商客户端，如通义、字节等；亦可用自建 Cloudflare Worker 翻译网关，见文末运维备注）。
- 作者信息可沉淀到内容作者表，便于按账号维度运营。

### 4.3 与「发布渠道」的区别

- **Provider（内容源）**：从哪里「读」素材。
- **Channel / Platform（发布平台）**：往哪里「写」帖子（`ChannelTypeEnum`：`X`、`INSTAGRAM`、`TOUTIAO`、`DOUYIN`、`XIAOHONGSHU`、`MEDIUM` 等）。

两边编码体系分开，避免混用。

---

## 5. 选品 → 创作 → 发布（业务侧）

### 5.1 选品

用户浏览素材库 / 内容源结果，勾选要二创的条目，形成后续草稿的**源素材**（ingest / assets 相关接口与表）。

前端主入口：`automatic-push-ui/src/pages/select/`。

### 5.2 创作与 AI

- 草稿 CRUD、中间保存、确认状态机。
- `POST /draft/{id}/generate`：按风格提示词（幽默 / 新闻 / 讨论 / 吐槽 / 自定义）调用 AI 生成标题与正文。
- MVP 实际对接 **DeepSeek**（OpenAI 兼容 `chat/completions`）；平台目录中可预留 OpenAI / Gemini / Grok，未对接的会返回明确错误码。
- 用户需先保存 AI 选型（平台 Key 或自备 Key）；密钥经 `push.channel.token-aes-key` 加密存储。

前端主入口：`automatic-push-ui/src/pages/create/`。

### 5.3 发布与绑定

- 平台目录：`GET /publish/platforms`（小写 code：`x`、`instagram`、`toutiao`、`douyin`、`xiaohongshu`）。
- 官方授权：`GET /publish/platforms/{code}/auth-url` → 用户跳转平台 → 回调换票 → 令牌加密写入 `tb_channel_account`。
- X 已完整落地 OAuth 2.0 + PKCE + 发帖；其余平台具备授权/换票框架，需配置各自 client id/secret。
- 提交发布任务后记录 Job / Attempt，失败可追踪，不静默成功。

前端主入口：`automatic-push-ui/src/pages/publish/`。

### 5.4 我的与商业化

- 个人资料、订阅、配额（账号数 / 月发布 / 月 AI / 源数量等）。
- 套餐只读目录 `GET /plans`；绑定列表不含 token。
- 支付相关控制器存在（如 `DoPayController`），以实际环境配置为准。

---

## 6. 前端（automatic-push-ui）

- 技术栈：Uni-app 3 + Vue，支持 H5 / App / 各厂商小程序。
- 业务页大致对应运营漏斗：**选（select）→ 创（create）→ 发（publish）→ 我的（mine）**。
- 开发与构建：见 `automatic-push-ui/package.json`（如 `npm run dev:h5`、`npm run build:h5`）。
- 本地环境变量：`automatic-push-ui/.env`（API 基址、网关等，勿提交密钥）。

联调约定（详见 `doc/mvp-app-api.md`）：

- 经网关访问时业务 API 前缀为 `/push`。
- 登录发 token 走 `/auth/oauth2/token`（不加 `/push`）。
- 统一响应：`R { code, msg, data }`；稳定业务错误码在 `data.errorCode`。

---

## 7. 后端运行与配置

### 7.1 启动入口

可运行包为 `automatic-push-web`（默认端口见 `bootstrap.yml`，当前示例为 `6001`；文档中联调示例可能为经网关映射后的端口，以实际 Nacos / 网关配置为准）。

配置来源：

- 本地：`automatic-push-web/src/main/resources/bootstrap.yml`
- 远程：Nacos `application-{profile}.yml` 与 `yshan-push-{profile}.yml`

父 BOM：`fx-platform-bom`（Spring Boot 2.7.x / Spring Cloud Alibaba 等）。

### 7.2 关键配置项（只列名称，勿把密钥写入仓库）

| 配置                                                     | 用途                                                         |
| -------------------------------------------------------- | ------------------------------------------------------------ |
| `push.channel.token-aes-key`                             | 渠道令牌与用户 AI Key 的 AES 密钥                            |
| `push.ai.deepseek.api-key` 或环境变量 `DEEPSEEK_API_KEY` | 平台 DeepSeek Key                                            |
| `push.bind.{platform}.client-id` / `client-secret`       | 各平台 OAuth 应用凭证（亦可落库按租户/用户读取，以实现为准） |
| `push.bind.callback-base`                                | OAuth 回调基址                                               |

生产日志中文若变成问号：多为非交互 SSH 启动时 locale / `file.encoding` 非 UTF-8。`scripts/deploy.sh` 已在远端启动前设置 `LANG=C.UTF-8` 与 `-Dfile.encoding=UTF-8`；建议 `logback` encoder 也显式 `<charset>UTF-8</charset>`。

### 7.3 外网访问说明

本机 Java 访问 X / DeepSeek 等外网时：

- 先开系统 VPN（全局代理）再启动 JVM，通常可直连；
- 若先启动 Java 再开 VPN，进程可能仍走直连，需在请求层配置 SOCKS/HTTP 代理，或重启进程。

国内服务器部署时，访问 `api.x.com` 等往往需要服务器侧可通外网（代理或专线），与浏览器能否打开 `x.com` 不是同一条链路。

---

## 8. 数据与脚本

- 全量建表参考：`scripts/push.sql`（注意旧表语句未必带 `IF NOT EXISTS`，勿对已有库盲目重跑）。
- AI / 绑定相关增量：`scripts/push-ai-bind.sql`（`CREATE TABLE IF NOT EXISTS` + 条件插入种子）。
- 重要业务表概念：内容源、素材资产、草稿、发布任务与尝试、渠道账号、AI 模型与用户选型、套餐与配额用量等。

---

## 9. 本地开发与部署

### 后端

```bash
# 需本机 Maven 指向含 fx-platform-bom 的仓库，并配置 Nacos 可连
mvn -pl automatic-push-web -am clean package -DskipTests
```

### 前端

```bash
cd automatic-push-ui
npm install
npm run dev:h5
```

### 一键部署后端 JAR

```bash
./scripts/deploy.sh
# 或指定主机：
./scripts/deploy.sh -h <server_ip>
```

默认上传 `automatic-push-web/target/automatic-push-web.jar` 到远端 `/opt/push`，并调用 `/opt/push/server_start.sh` 启动。可用环境变量覆盖用户、目录、是否跳过打包（`SKIP_BUILD`）等，详见脚本头部注释。

---

## 10. 设计原则（实现时请遵守）

1. **官方优先**：绑定与发帖走官方 API，失败要可解释。
2. **密钥不出库明文**：AES 配置缺失则拒绝保存令牌 / 用户 Key。
3. **配额可计量**：AI 与发布成功路径才扣减，避免虚报。
4. **前后端契约稳定**：网关 `/push` 前缀、小写平台 code、`R` 与 `errorCode` 约定见文档。
5. **拉取与发布解耦**：内容 Provider 与发布 Channel 分枚举、分模块演进。

---

如需扩展新内容源：在 `automatic-push-fetch` 实现新的 `ContentProviderSerivce` 并注册到路由。  
如需扩展新发布平台：补齐 `tb_channel_platform` 种子、OAuth 凭证与 `ChannelService` 实现，再在前端平台目录展示。
