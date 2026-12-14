# Sangedian / automatic-push — Self-Media Auto Operations & Publishing

> Chinese version: [`README_ZH.md`](README_ZH.md)

## 1. Product positioning

This project is an **automated content operations tool** for self-media creators and teams. It continuously ingests material from multiple content sources, lets users select items, rewrites them with AI, then publishes to platforms such as X, Douyin, and Xiaohongshu—either in one click or via scheduled jobs.

The value is not “post without thinking.” It closes the loop on three repetitive daily tasks:

1. **Discover** — Pull hot posts and long-form pieces via RSS, official APIs, third-party search, and crawler-style channels  
2. **Create** — Select → draft → AI rewrite by style (DeepSeek and more)  
3. **Distribute** — Bind official platform accounts, submit publish jobs, and record attempts / outcomes  

The frontend package is `xiaobaige-ui`. The backend service registers as `yshan-push`. The usual API gateway prefix is `/push`.

---

## 2. End-to-end flow

```text
Content source config
    │
    ▼
Ingest engine (RSS / API / crawler channels)
    │  Optional: translate foreign text to Chinese
    ▼
Content assets library
    │
    ▼
User selection (App “Select”)
    │
    ▼
Draft creation (App “Create”)
    │  AI generate / manual edit / confirm
    ▼
Publish (App “Publish”)
    │  Choose bound accounts → submit job
    ▼
Official platform APIs
    │
    ▼
Mine: published items, quotas, bindings, plans
```

MVP conventions:

- **No auto-publish before confirm** — drafts must be confirmed before entering the publish path.  
- Use each platform’s **official OAuth and posting APIs only**. Missing credentials or token exchange failures return clear errors; never fake a successful bind.  
- Persist AI body and charge AI quota only after a successful generation. No empty “success,” no fabricated text.  
- Channel tokens and user AI keys are **encrypted at rest**. Do not commit secrets to Git or log plaintext.

---

## 3. Repository modules

Maven multi-module project (`com.yshan.push:automatic-push`, parent `fx-platform-bom`):

| Module | Role |
| --- | --- |
| `automatic-push-api` | Shared DTOs / VOs / entity contracts |
| `automatic-push-fetch` | **Ingest & translation**: provider router, RSS, X / HN / Medium / Apify implementations, translation clients |
| `automatic-push-service` | **Domain services**: selection, drafts, AI generation, publish jobs, channel binding, quotas / plans, accounts |
| `automatic-push-web` | **Runnable web app**: controllers, `bootstrap.yml`, packaged as `automatic-push-web.jar` |
| `automatic-push-ui` | **Uni-app frontend** (H5 / App / mini programs), npm package `xiaobaige-ui` |
| `scripts/` | Deploy scripts, SQL seeds and incremental scripts |
| `doc/` | API and ops notes (e.g. `mvp-app-api.md`, prompts, search operators) |

Dependency sketch:

```text
automatic-push-web
        │
        ├── automatic-push-service
        │         ├── automatic-push-api
        │         └── automatic-push-fetch
        │                   └── automatic-push-api (plus external Feign such as yctp-external-api)
        └── fx platform stack (Nacos, Security, MyBatis-Plus, Feign, …)
```

---

## 4. Content ingest (asset side)

### 4.1 Provider model

Ingest goes through `ContentProviderSerivce` + `ContentProviderRouter`: resolve the implementation by the source’s `provider`, run `fetch(ContentSource)`, obtain `FetchSnapshot` / `FetchedItem` lists, then persist as content assets.

Implemented providers (`ProviderTypeEnum`):

| Code | Description |
| --- | --- |
| `X` | X (Twitter) ingest, including official / proxy search channels (e.g. Sorsa hot-post search) |
| `HN` | Hacker News |
| `HN_ALGOLIA` | Hacker News via Algolia |
| `MEDIUM` | Medium |
| `APIFY` | Third-party crawl / Apify job results |

RSS clients and persistence also live under `automatic-push-fetch` (`rss` package and `ContentAssetsServiceImpl`) for subscription-style sources.

### 4.2 Post-fetch processing

- Source behavior is driven by `source_config` JSON (queries, language, cursors, etc.).  
- Non-Chinese items can go through the **translation pipeline** (`TranslateDispatchService` / multi-vendor clients such as Qwen and ByteDance; a self-hosted Cloudflare Worker gateway is also possible—see ops notes in the Chinese README if needed).  
- Authors can be stored for account-level operations.

### 4.3 Providers vs publish channels

- **Provider (content source)** — where material is **read** from.  
- **Channel / Platform (publish target)** — where posts are **written** (`ChannelTypeEnum`: `X`, `INSTAGRAM`, `TOUTIAO`, `DOUYIN`, `XIAOHONGSHU`, `MEDIUM`, …).  

Keep the two coding systems separate.

---

## 5. Select → Create → Publish (business side)

### 5.1 Select

Users browse the asset library / source results, pick items for remixing, and form the **source material** for later drafts (ingest / assets APIs and tables).

UI entry: `automatic-push-ui/src/pages/select/`.

### 5.2 Create & AI

- Draft CRUD, intermediate saves, and a confirm state machine.  
- `POST /draft/{id}/generate` — generate title and body with style prompts (humor / news / discuss / roast / custom).  
- MVP calls **DeepSeek** (OpenAI-compatible `chat/completions`). Catalog may list OpenAI / Gemini / Grok; unimplemented models return explicit error codes.  
- Users must save an AI selection first (platform key or own key). Secrets are encrypted with `push.channel.token-aes-key`.

UI entry: `automatic-push-ui/src/pages/create/`.

### 5.3 Publish & binding

- Platform catalog: `GET /publish/platforms` (lowercase codes: `x`, `instagram`, `toutiao`, `douyin`, `xiaohongshu`).  
- Official auth: `GET /publish/platforms/{code}/auth-url` → user authorizes → callback exchanges tokens → encrypted storage in `tb_channel_account`.  
- X has full OAuth 2.0 + PKCE + posting. Other platforms share the auth / token-exchange framework and need their own client id/secret.  
- Publish jobs and attempts are recorded; failures are traceable (no silent success).

UI entry: `automatic-push-ui/src/pages/publish/`.

### 5.4 Mine & monetization

- Profile, subscription, quotas (accounts / monthly publishes / monthly AI / source count, etc.).  
- Read-only plan catalog `GET /plans`. Binding lists never return tokens.  
- Payment controllers exist (e.g. `DoPayController`); follow environment-specific config.

---

## 6. Frontend (`automatic-push-ui`)

- Stack: Uni-app 3 + Vue (H5 / App / vendor mini programs).  
- Main funnel pages: **Select → Create → Publish → Mine**.  
- Scripts: see `automatic-push-ui/package.json` (`npm run dev:h5`, `npm run build:h5`, …).  
- Local env: `automatic-push-ui/.env` (API base URL, gateway, …—never commit secrets).

Integration notes (see `doc/mvp-app-api.md`):

- Business APIs behind the gateway use the `/push` prefix.  
- Token issuance uses `/auth/oauth2/token` (**without** `/push`).  
- Response envelope: `R { code, msg, data }`; stable business codes live in `data.errorCode`.

---

## 7. Backend runtime & configuration

### 7.1 Entry point

Runnable artifact: `automatic-push-web` (port from `bootstrap.yml`, currently illustrated as `6001`; docs may show gateway-mapped ports—follow Nacos / gateway for the environment).

Config sources:

- Local: `automatic-push-web/src/main/resources/bootstrap.yml`  
- Remote: Nacos `application-{profile}.yml` and `yshan-push-{profile}.yml`  

Parent BOM: `fx-platform-bom` (Spring Boot 2.7.x / Spring Cloud Alibaba, etc.).

### 7.2 Important settings (names only—do not put secrets in the repo)

| Setting | Purpose |
| --- | --- |
| `push.channel.token-aes-key` | AES key for channel tokens and user AI keys |
| `push.ai.deepseek.api-key` or env `DEEPSEEK_API_KEY` | Platform DeepSeek key |
| `push.bind.{platform}.client-id` / `client-secret` | Platform OAuth app credentials (may also be loaded from DB by tenant/user—follow implementation) |
| `push.bind.callback-base` | OAuth callback base URL |

If production logs show Chinese as `?`, the usual cause is a non-interactive SSH start without UTF-8 locale / `file.encoding`. `scripts/deploy.sh` already exports `LANG=C.UTF-8` and `-Dfile.encoding=UTF-8` before remote start; prefer explicit `<charset>UTF-8</charset>` on Logback encoders as well.

### 7.3 Outbound network notes

For local Java calling X / DeepSeek / similar:

- Start the system VPN (global proxy) **before** the JVM when possible.  
- If the JVM started before the VPN, it may still use direct routes—configure SOCKS/HTTP proxy in the client code or restart the process.  

On servers in mainland China, reaching `api.x.com` usually requires server-side egress (proxy or dedicated link). Browser access to `x.com` is not the same path.

---

## 8. Data & scripts

- Full schema reference: `scripts/push.sql` (older `CREATE TABLE` statements may lack `IF NOT EXISTS`—do not blindly re-run on an existing DB).  
- AI / binding incremental script: `scripts/push-ai-bind.sql` (`CREATE TABLE IF NOT EXISTS` + conditional seed inserts).  
- Core concepts: content sources, assets, drafts, publish jobs / attempts, channel accounts, AI models & user selections, plans & usage quotas.

---

## 9. Local development & deploy

### Backend

```bash
# Maven must resolve fx-platform-bom; Nacos must be reachable
mvn -pl automatic-push-web -am clean package -DskipTests
```

### Frontend

```bash
cd automatic-push-ui
npm install
npm run dev:h5
```

### One-click backend JAR deploy

```bash
./scripts/deploy.sh
# or a specific host:
./scripts/deploy.sh -h <server_ip>
```

By default this uploads `automatic-push-web/target/automatic-push-web.jar` to `/opt/push` and runs `/opt/push/server_start.sh`. Override user, directories, and `SKIP_BUILD` via env vars—see the script header.

---

## 10. Design principles

1. **Official APIs first** — binding and posting must fail loudly and explainably.  
2. **No plaintext secrets in the DB path** — refuse to save tokens / user keys if the AES key is missing.  
3. **Measurable quotas** — deduct AI / publish quota only on real success paths.  
4. **Stable contracts** — gateway `/push` prefix, lowercase platform codes, `R` + `errorCode` as documented.  
5. **Ingest ≠ publish** — evolve Providers and Channels as separate enums and modules.

---

To add a content source: implement a new `ContentProviderSerivce` in `automatic-push-fetch` and register it with the router.  
To add a publish platform: seed `tb_channel_platform`, supply OAuth credentials and a `ChannelService` implementation, then expose it in the frontend catalog.
