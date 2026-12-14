package com.yshan.push.constants;

/**
 * 小白鸽业务常量，取值与 scripts/push.sql 注释保持一致。
 */
public final class PushBizConstants {

    private PushBizConstants() {
    }

    public static final int SYSTEM_TENANT_ID = 0;
    public static final int NOT_DELETED = 0;
    public static final int DELETED = 1;

    /** 内容源：1启用 0停用（tb_content_source） */
    public static final int SOURCE_ENABLED = 1;
    public static final int SOURCE_DISABLED = 0;
    public static final int SOURCE_OPEN = 1;

    /** 用户订阅源：0启用 1停用（tb_user_content_source） */
    public static final int USER_SOURCE_ENABLED = 0;
    public static final int USER_SOURCE_DISABLED = 1;

    /** 素材：采集任务当前写入 0；注释为 1有效 2无效。列表同时兼容 0 和 1。 */
    public static final int ASSET_PENDING = 0;
    public static final int ASSET_VALID = 1;
    public static final int ASSET_INVALID = 2;

    /** 待选池：1待选 0已丢弃（tb_ingest_assets，按租户隔离） */
    public static final int INGEST_PENDING = 1;
    public static final int INGEST_DISCARDED = 0;

    /** 草稿：0已选择 1已润色 2已确认 */
    public static final int DRAFT_GENERATED = 0;
    public static final int DRAFT_POLISHED = 1;
    public static final int DRAFT_CONFIRMED = 2;
    public static final int DRAFT_SCHEDULED = 3;
    public static final int DRAFT_PUBLISHED = 4;
    public static final int DRAFT_CANCELLED = 5;

    /** 产品约定：接口创建/提交未传 is_public 时按 1（公开）处理。库默认仍为 0，不改表。 */
    public static final int IS_PUBLIC_YES = 1;
    public static final int IS_PUBLIC_NO = 0;

    /** 发布方式：1立即 2定时 */
    public static final int PUBLISH_TYPE_NOW = 1;
    public static final int PUBLISH_TYPE_SCHEDULE = 2;

    /** 发布任务/平台：0待发布 1发布中 2成功 3失败 4已取消 5死信 */
    public static final int JOB_PENDING = 0;
    public static final int JOB_PUBLISHING = 1;
    public static final int JOB_SUCCESS = 2;
    public static final int JOB_FAILED = 3;
    public static final int JOB_CANCELLED = 4;
    public static final int JOB_DEAD = 5;

    /** 尝试结果：0成功 1失败 */
    public static final int ATTEMPT_SUCCESS = 0;
    public static final int ATTEMPT_FAILED = 1;

    /** 绑定账号：0正常 1授权失效 2已解绑 */
    public static final int CHANNEL_NORMAL = 0;
    public static final int CHANNEL_EXPIRED = 1;
    public static final int CHANNEL_UNBOUND = 2;

    /** 订阅：0试用中 1已生效 2已过期 3已取消 4已暂停 */
    public static final int SUB_TRIAL = 0;
    public static final int SUB_ACTIVE = 1;
    public static final int SUB_EXPIRED = 2;
    public static final int SUB_CANCELLED = 3;
    public static final int SUB_PAUSED = 4;

    public static final String EVENT_PUBLISH = "publish";
    public static final String EVENT_AI_GENERATE = "ai_generate";
    public static final String EVENT_ACCOUNT_BIND = "account_bind";
    public static final String EVENT_SOURCE_ADD = "source_add";

    /** 与 ChannelTypeEnum / tb_channel_platform.platform_code 对齐，比较时忽略大小写 */
    public static final String PLATFORM_X = "x";
    public static final String PLATFORM_INSTAGRAM = "instagram";
    public static final String PLATFORM_TOUTIAO = "toutiao";
    public static final String PLATFORM_DOUYIN = "douyin";
    public static final String PLATFORM_XIAOHONGSHU = "xiaohongshu";

    /** AI 模型编码 */
    public static final String AI_DEEPSEEK = "deepseek";
    public static final int AI_IMPL_READY = 0;
    public static final int AI_IMPL_PENDING = 1;

    public static final String DEFAULT_TIMEZONE = "Asia/Shanghai";
    public static final String DEFAULT_LOCALE = "zh-Hans";

    public static final int DEFAULT_MAX_RETRY = 3;

    public static int defaultIsPublic(Integer isPublic) {
        return isPublic == null ? IS_PUBLIC_YES : isPublic;
    }
}
