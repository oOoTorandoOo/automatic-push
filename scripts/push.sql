
-- -----------------------------------------------------------------------------
-- 「自媒体自动推送」MVP 业务表
-- 设计日期：2026-11-23（Asia/Shanghai）
-- 约定：
-- 1. 共享库，业务表带 user_id；MVP 一个注册用户对应一个租户（见 tb_tenant.owner_user_id）
-- 2. 不修改 tb_user_info 既有字段；订阅与配额以本段新表为准，不复用 member_type / balance
-- 3. 平台账号以 platform_code 区分（如 x），可扩展其他官方 API，不写死单一平台
-- 4. 发布前必须人工确认（tb_draft.confirmed_time）；不为全自动转发或批量搬运建模
-- 5. 无外键，约束由服务层保证（与现有用户表风格一致）
-- 6. 本脚本仅用于建表，请勿直接在线上库执行
-- -----------------------------------------------------------------------------

-- ----------------------------
-- Table structure for tb_ai_model
-- ----------------------------
DROP TABLE IF EXISTS `tb_ai_model`;
CREATE TABLE `tb_ai_model` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL DEFAULT '0' COMMENT '租户ID，平台级枚举为0',
  `parent_id` int(10) NOT NULL DEFAULT '0' COMMENT '父ID，公司级为0',
  `model_code` varchar(32) NOT NULL DEFAULT '' COMMENT '模型编码，如 deepseek/openai/gemini/grok',
  `model_name` varchar(60) NOT NULL DEFAULT '' COMMENT '展示名称',
  `provider` varchar(32) NOT NULL DEFAULT '' COMMENT '厂商编码',
  `api_url` varchar(512) NOT NULL DEFAULT '' COMMENT '官方 API 地址',
  `api_key_enc` varchar(2048) NOT NULL DEFAULT '' COMMENT '平台 API key 密文，种子为空，由配置或运营写入',
  `model_id` varchar(128) NOT NULL DEFAULT '' COMMENT '调用时的模型名称，如 deepseek-chat',
  `is_default` int(1) NOT NULL DEFAULT '0' COMMENT '是否平台推荐默认，1是0否；推荐不等于用户已选型',
  `impl_status` int(1) NOT NULL DEFAULT '0' COMMENT '对接状态，0已对接1尚未对接',
  `sort_order` int(4) NOT NULL DEFAULT '0' COMMENT '排序，值小靠前',
  `iconfont` varchar(20) NOT NULL DEFAULT '' COMMENT 'icon图标',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0启用1停用',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_model_code` (`model_code`),
  KEY `idx_ai_model_status` (`status`,`delete_mark`,`sort_order`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='平台支持的AI模型枚举表';

-- ----------------------------
-- Table structure for tb_audit_log
-- ----------------------------
DROP TABLE IF EXISTS `tb_audit_log`;
CREATE TABLE `tb_audit_log` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `user_id` int(10) NOT NULL DEFAULT '0' COMMENT '操作用户ID',
  `action_type` varchar(64) NOT NULL DEFAULT '' COMMENT '动作类型，如 bind_account/confirm_draft/pay_callback/admin_ban',
  `target_type` varchar(32) NOT NULL DEFAULT '' COMMENT '对象类型',
  `target_id` int(10) NOT NULL DEFAULT '0' COMMENT '对象ID',
  `ip` varchar(64) NOT NULL DEFAULT '' COMMENT '操作IP',
  `detail` varchar(1024) NOT NULL DEFAULT '' COMMENT '操作摘要，禁止写入令牌或密钥',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_audit_tenant_time` (`tenant_id`,`created_time`),
  KEY `idx_audit_user` (`user_id`,`created_time`),
  KEY `idx_audit_action` (`action_type`,`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='审计日志表';

-- ----------------------------
-- Table structure for tb_channel_account
-- ----------------------------
DROP TABLE IF EXISTS `tb_channel_account`;
CREATE TABLE `tb_channel_account` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `user_id` int(10) NOT NULL COMMENT '用户ID',
  `platform_code` varchar(32) NOT NULL DEFAULT '' COMMENT '平台编码，如 x，可扩展其他官方 API，不写死单一平台',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0正常1授权失效2已解绑',
  `platform_user_id` varchar(128) NOT NULL DEFAULT '' COMMENT '平台侧用户ID',
  `platform_nickname` varchar(128) NOT NULL DEFAULT '' COMMENT '平台用户展示名',
  `platform_username` varchar(128) NOT NULL DEFAULT '' COMMENT '平台用户名或展示名',
  `avatar_url` varchar(512) NOT NULL DEFAULT '' COMMENT '平台头像地址',
  `auth_type` varchar(32) NOT NULL DEFAULT 'oauth2' COMMENT '授权方式，默认oauth2',
  `client_id` varchar(100) NOT NULL DEFAULT '' COMMENT '第三方客户端ID',
  `client_secret` varchar(100) NOT NULL DEFAULT '' COMMENT '第三方客户端密钥',
  `access_token_enc` varchar(2048) NOT NULL DEFAULT '' COMMENT '访问令牌密文，仅服务端加密存储，不下发前端',
  `refresh_token_enc` varchar(2048) NOT NULL DEFAULT '' COMMENT '刷新令牌密文，仅服务端加密存储，不下发前端',
  `token_expire_time` datetime DEFAULT NULL COMMENT '访问令牌过期时间',
  `scope` varchar(256) NOT NULL DEFAULT '' COMMENT '授权范围',
  `authorized_time` datetime DEFAULT NULL COMMENT '最近一次成功授权时间',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_channel_platform_uid` (`tenant_id`,`platform_code`,`platform_user_id`),
  KEY `idx_channel_tenant_status` (`tenant_id`,`platform_code`,`status`),
  KEY `idx_channel_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='平台账号绑定表';

-- ----------------------------
-- Table structure for tb_channel_platform
-- ----------------------------
DROP TABLE IF EXISTS `tb_channel_platform`;
CREATE TABLE `tb_channel_platform` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL DEFAULT '0' COMMENT '租户ID，平台级枚举为0',
  `platform_code` varchar(32) NOT NULL DEFAULT '' COMMENT '平台编码，与 tb_channel_account.platform_code、ChannelTypeEnum 对齐，如 x/instagram/toutiao/douyin/xiaohongshu（大小写不敏感，接口统一回小写）',
  `platform_name` varchar(60) NOT NULL DEFAULT '' COMMENT '平台名称',
  `auth_type` varchar(32) NOT NULL DEFAULT 'oauth2' COMMENT '授权方式，默认oauth2',
  `authorize_url` varchar(512) NOT NULL DEFAULT '' COMMENT '官方授权地址',
  `token_url` varchar(512) NOT NULL DEFAULT '' COMMENT '官方换票地址',
  `revoke_url` varchar(512) NOT NULL DEFAULT '' COMMENT '官方解除授权地址，可空',
  `scope` varchar(256) NOT NULL DEFAULT '' COMMENT '默认申请的授权范围',
  `pkce_required` int(1) NOT NULL DEFAULT '0' COMMENT '是否必须 PKCE，1是0否；X 为1',
  `impl_status` int(1) NOT NULL DEFAULT '0' COMMENT '对接状态，0授权框架已落地1仅登记',
  `sort_order` int(4) NOT NULL DEFAULT '0' COMMENT '排序，值小靠前',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0启用1停用',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_channel_platform_code` (`platform_code`),
  KEY `idx_channel_platform_status` (`status`,`delete_mark`,`sort_order`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='平台支持的发布平台枚举表，与 tb_channel_account 通过 platform_code 对齐';

-- ----------------------------
-- Table structure for tb_content_assets
-- ----------------------------
DROP TABLE IF EXISTS `tb_content_assets`;
CREATE TABLE `tb_content_assets` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `source_id` int(10) NOT NULL DEFAULT '0' COMMENT '内容源ID，对应tb_content_source表id，如果为0，表示用户自己创建的素材',
  `item_uid` varchar(128) NOT NULL DEFAULT '' COMMENT '源内唯一标识，如RSS guid或原文URL摘要',
  `content_hash` varchar(64) NOT NULL DEFAULT '' COMMENT '正文指纹，用于租户内去重',
  `title` varchar(256) NOT NULL DEFAULT '' COMMENT '标题',
  `summary` varchar(1024) NOT NULL DEFAULT '' COMMENT '摘要',
  `content` mediumtext COMMENT '原文正文，仅作观点依据，不用于原文转发',
  `source_url` varchar(512) NOT NULL DEFAULT '' COMMENT '原文链接，必须保留出处',
  `author_name` varchar(120) NOT NULL DEFAULT '' COMMENT '原文作者或来源名称',
  `language` varchar(16) NOT NULL DEFAULT '' COMMENT '原文语种',
  `tags` varchar(256) NOT NULL DEFAULT '' COMMENT '标签，逗号分隔，MVP 简易存储',
  `like_count` int(6) NOT NULL DEFAULT '0' COMMENT '点赞数',
  `reply_count` int(6) NOT NULL DEFAULT '0' COMMENT '回复数',
  `retweet_count` int(6) NOT NULL DEFAULT '0' COMMENT '转发数',
  `content_type` varchar(20) NOT NULL DEFAULT '' COMMENT '内容类型, markdown,rich,html,sound,video,RSS等等',
  `published_time` datetime DEFAULT NULL COMMENT '原文发布时间，用于时效过滤',
  `fetched_time` datetime DEFAULT NULL COMMENT '采集入库时间',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，1有效2无效',
  `orginl` mediumtext COMMENT '翻译后的正文',
  `tenant_id` int(10) NOT NULL DEFAULT '0' COMMENT '创建素材的租户ID',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  `author_id` varchar(60) NOT NULL DEFAULT '' COMMENT '原文作者ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_content_item_sid` (`source_id`,`item_uid`),
  KEY `idx_content_item_hash` (`source_id`,`content_hash`),
  KEY `idx_content_item_ctime` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1740 DEFAULT CHARSET=utf8mb4 COMMENT='文章素材表';

-- ----------------------------
-- Table structure for tb_content_lineage
-- ----------------------------
DROP TABLE IF EXISTS `tb_content_lineage`;
CREATE TABLE `tb_content_lineage` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `draft_id` int(10) NOT NULL DEFAULT '0' COMMENT '草稿ID',
  `ingest_item_id` int(10) NOT NULL DEFAULT '0' COMMENT '素材ID快照，无素材为0',
  `source_url` varchar(512) NOT NULL DEFAULT '' COMMENT '素材出处链接快照',
  `source_title` varchar(256) NOT NULL DEFAULT '' COMMENT '素材标题快照',
  `prompt_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '提示词摘要快照',
  `ai_model` varchar(64) NOT NULL DEFAULT '' COMMENT '所用模型快照',
  `confirmed_by` int(10) NOT NULL DEFAULT '0' COMMENT '确认人用户ID',
  `confirmed_time` datetime DEFAULT NULL COMMENT '确认时间',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lineage_draft` (`draft_id`),
  KEY `idx_lineage_tenant` (`tenant_id`),
  KEY `idx_lineage_item` (`ingest_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容溯源表';

-- ----------------------------
-- Table structure for tb_content_source
-- ----------------------------
DROP TABLE IF EXISTS `tb_content_source`;
CREATE TABLE `tb_content_source` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `source_name` varchar(120) NOT NULL DEFAULT '' COMMENT '内容源名称',
  `source_type` int(1) NOT NULL DEFAULT '1' COMMENT '来源类型，1RSS,2官方API,3爬虫',
  `provider` varchar(30) NOT NULL DEFAULT '' COMMENT '第三方提供者, X, 黑客新闻、medium等等',
  `status` int(1) NOT NULL DEFAULT '1' COMMENT '状态，默认1启用 0停用',
  `source_config` varchar(400) NOT NULL DEFAULT '' COMMENT '第三方提供者配置,JSON格式',
  `source_url` varchar(512) NOT NULL DEFAULT '' COMMENT '源地址',
  `is_proxy` int(1) NOT NULL DEFAULT '0' COMMENT '是否需要外网代理，默认0否，1是',
  `fetch_interval_min` int(10) NOT NULL DEFAULT '30' COMMENT '采集间隔（分钟）',
  `fetch_cursor` varchar(256) NOT NULL DEFAULT '' COMMENT '增量游标，如ETag或Last-Modified',
  `last_fetch_time` datetime DEFAULT NULL COMMENT '最近一次采集时间',
  `last_fetch_status` int(1) NOT NULL DEFAULT '0' COMMENT '最近采集结果，0未采集1成功2失败',
  `last_error_msg` varchar(512) NOT NULL DEFAULT '' COMMENT '最近一次失败原因',
  `is_open` int(1) NOT NULL DEFAULT '0' COMMENT '是否公开，默认0不公开，1公开',
  `sort_order` int(4) NOT NULL DEFAULT '0' COMMENT '排序，倒叙',
  `tenant_id` int(10) NOT NULL DEFAULT '0' COMMENT '创建源地址的租户ID',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  `is_system` int(1) NOT NULL DEFAULT '0' COMMENT '是否为系统公开的源',
  PRIMARY KEY (`id`),
  KEY `idx_source_tenant_status` (`tenant_id`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COMMENT='RSS源表,包括公共源和用户自己订阅的源';

-- ----------------------------
-- Table structure for tb_ingest_assets
-- ----------------------------
DROP TABLE IF EXISTS `tb_ingest_assets`;
CREATE TABLE `tb_ingest_assets` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL DEFAULT '0' COMMENT '租户ID',
  `assets_id` int(10) NOT NULL DEFAULT '0' COMMENT '素材ID,对应tb_content_assets表的id',
  `status` int(1) NOT NULL DEFAULT '1' COMMENT '状态默认1待选，0已丢弃',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_ingest_assets_tid` (`tenant_id`),
  KEY `idx_ingest_assets_ctime` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='待选素材池';

-- ----------------------------
-- Table structure for tb_order
-- ----------------------------
DROP TABLE IF EXISTS `tb_order`;
CREATE TABLE `tb_order` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `user_id` int(10) NOT NULL COMMENT '用户ID',
  `plan_id` int(10) NOT NULL DEFAULT '0' COMMENT '购买的套餐ID',
  `subscription_id` int(10) NOT NULL DEFAULT '0' COMMENT '关联订阅ID，支付成功后回写，未支付为0',
  `order_no` varchar(64) NOT NULL DEFAULT '' COMMENT '订单号',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '应付金额',
  `currency` varchar(8) NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `transaction_id` varchar(64) NOT NULL DEFAULT '' COMMENT '第三方支付流水号(微信/支付宝)',
  `channel_order_no` varchar(64) NOT NULL DEFAULT '' COMMENT '渠道订单号',
  `pay_channel` int(1) NOT NULL DEFAULT '1' COMMENT '支付渠道，1微信支付2支付宝；MVP 只落地其中一种',
  `client_type` varchar(24) NOT NULL DEFAULT '' COMMENT '客户端类型，h5，app, 小程序等',
  `pay_status` int(1) NOT NULL DEFAULT '0' COMMENT '支付状态，0待支付1已支付2已关闭3已退款',
  `paid_succ_time` datetime DEFAULT NULL COMMENT '支付成功时间',
  `period_start` datetime DEFAULT NULL COMMENT '本订单覆盖的权益开始时间',
  `period_end` datetime DEFAULT NULL COMMENT '本订单覆盖的权益结束时间',
  `expire_time` datetime DEFAULT NULL COMMENT '订单失效时间',
  `extra` varchar(2000) NOT NULL DEFAULT '' COMMENT '附加信息',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_order_tenant_status` (`tenant_id`,`pay_status`),
  KEY `idx_order_uid` (`user_id`),
  KEY `idx_order_trade_no` (`channel_order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- Table structure for tb_plan
-- ----------------------------
DROP TABLE IF EXISTS `tb_plan`;
CREATE TABLE `tb_plan` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `plan_code` varchar(32) NOT NULL DEFAULT '' COMMENT '套餐编码',
  `plan_name` varchar(60) NOT NULL DEFAULT '' COMMENT '套餐名称',
  `plan_type` int(1) NOT NULL DEFAULT '0' COMMENT '套餐类型，0试用1付费',
  `period_type` int(1) NOT NULL DEFAULT '0' COMMENT '周期类型，0按天1按月2按年',
  `period_value` int(4) NOT NULL DEFAULT '1' COMMENT '周期长度，与周期类型配合，如试用7天则类型0且值为7',
  `quota_account` int(10) NOT NULL DEFAULT '0' COMMENT '可绑定平台账号数配额',
  `quota_publish_month` int(10) NOT NULL DEFAULT '0' COMMENT '每月可发布条数配额',
  `quota_ai_month` int(10) NOT NULL DEFAULT '0' COMMENT '每月AI生成次数配额',
  `quota_source` int(10) NOT NULL DEFAULT '0' COMMENT '可订阅内容源数配额',
  `price_amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '售价，价格由运营配置，本表不预设业务定价',
  `ipa_code` varchar(60) NOT NULL DEFAULT '' COMMENT '苹果支付code',
  `content` varchar(400) NOT NULL DEFAULT '' COMMENT '套餐说明内容，json格式',
  `currency` varchar(8) NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `sort_order` int(4) NOT NULL DEFAULT '0' COMMENT '排序，值小靠前',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0启用1停用',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_code` (`plan_code`),
  KEY `idx_plan_status` (`status`,`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='套餐表';

-- ----------------------------
-- Table structure for tb_publish_attempt
-- ----------------------------
DROP TABLE IF EXISTS `tb_publish_attempt`;
CREATE TABLE `tb_publish_attempt` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `job_id` int(10) NOT NULL DEFAULT '0' COMMENT '发布任务ID',
  `platform_code` varchar(32) NOT NULL DEFAULT '' COMMENT '平台编码',
  `attempt_no` int(4) NOT NULL DEFAULT '1' COMMENT '尝试序号，从1开始',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '结果，0成功1失败',
  `result_code` varchar(64) NOT NULL DEFAULT '' COMMENT '平台或内部结果码',
  `error_message` varchar(512) NOT NULL DEFAULT '' COMMENT '失败原因',
  `response_summary` varchar(1024) NOT NULL DEFAULT '' COMMENT '响应摘要，不含密钥',
  `started_time` datetime DEFAULT NULL COMMENT '本次尝试开始时间',
  `finished_time` datetime DEFAULT NULL COMMENT '本次尝试结束时间',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_attempt_job` (`job_id`,`attempt_no`),
  KEY `idx_attempt_pcode` (`platform_code`),
  KEY `idx_attempt_tenant` (`tenant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COMMENT='发布尝试表';

-- ----------------------------
-- Table structure for tb_publish_job
-- ----------------------------
DROP TABLE IF EXISTS `tb_publish_job`;
CREATE TABLE `tb_publish_job` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `draft_id` int(10) NOT NULL DEFAULT '0' COMMENT '草稿ID',
  `platform_code` varchar(32) NOT NULL DEFAULT '' COMMENT '平台编码，冗余便于查询',
  `content_snapshot` mediumtext COMMENT '实际发送正文快照',
  `content_hash` varchar(64) NOT NULL DEFAULT '' COMMENT '发送正文指纹，用于发布前近似查重',
  `publish_type` int(1) NOT NULL DEFAULT '1' COMMENT '发布方式，1立即2定时',
  `scheduled_time` datetime DEFAULT NULL COMMENT '计划发布时间，库内使用UTC，展示按租户时区',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0待发布1发布中2成功3失败4已取消5死信',
  `retry_count` int(4) NOT NULL DEFAULT '0' COMMENT '已重试次数',
  `max_retry` int(4) NOT NULL DEFAULT '3' COMMENT '最大重试次数',
  `published_time` datetime DEFAULT NULL COMMENT '实际发布成功时间',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_job_tenant_sched` (`tenant_id`,`status`,`scheduled_time`),
  KEY `idx_job_draft` (`draft_id`),
  KEY `idx_job_ctime` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='发布任务表';

-- ----------------------------
-- Table structure for tb_publish_platform
-- ----------------------------
DROP TABLE IF EXISTS `tb_publish_platform`;
CREATE TABLE `tb_publish_platform` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `job_id` int(10) NOT NULL COMMENT 'job ID',
  `draft_id` int(10) NOT NULL DEFAULT '0' COMMENT '草稿ID',
  `platform_code` varchar(32) NOT NULL DEFAULT '' COMMENT '平台编码',
  `channel_account_id` int(10) NOT NULL DEFAULT '0' COMMENT '发布目标平台账号ID，同一草稿可对应多条任务以支持多账号',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0待发布1发布中2成功3失败4已取消5死信',
  `last_error_msg` varchar(512) NOT NULL DEFAULT '' COMMENT '最近一次失败原因，供用户查看',
  `published_time` datetime DEFAULT NULL COMMENT '实际发布成功时间',
  `platform_post_id` varchar(128) NOT NULL DEFAULT '' COMMENT '平台返回的帖子ID',
  `platform_post_url` varchar(512) NOT NULL DEFAULT '' COMMENT '平台帖子链接',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_publish_platformt_sched` (`job_id`),
  KEY `idx_publish_platform_did` (`draft_id`),
  KEY `idx_publish_platform_pcode` (`platform_code`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='任务发布的平台表，一对多';

-- ----------------------------
-- Table structure for tb_sequence
-- ----------------------------
DROP TABLE IF EXISTS `tb_sequence`;
CREATE TABLE `tb_sequence` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `value` bigint(20) NOT NULL,
  `name` varchar(64) NOT NULL,
  `gmt_create` datetime NOT NULL,
  `gmt_modified` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------
-- Table structure for tb_social_details
-- ----------------------------
DROP TABLE IF EXISTS `tb_social_details`;
CREATE TABLE `tb_social_details` (
  `id` bigint(20) NOT NULL COMMENT '主键',
  `type` varchar(16) DEFAULT NULL COMMENT '社交类型',
  `remark` varchar(64) DEFAULT NULL COMMENT '备注',
  `app_id` varchar(64) DEFAULT NULL COMMENT '应用ID',
  `app_secret` varchar(64) DEFAULT NULL COMMENT '应用密钥',
  `redirect_url` varchar(128) DEFAULT NULL COMMENT '重定向URL',
  `ext` varchar(255) DEFAULT NULL COMMENT '拓展字段',
  `create_by` varchar(64) NOT NULL DEFAULT ' ' COMMENT '创建人',
  `update_by` varchar(64) NOT NULL DEFAULT ' ' COMMENT '修改人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志',
  `tenant_id` int(4) NOT NULL DEFAULT '1' COMMENT '租户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统社交登录账号表';

-- ----------------------------
-- Table structure for tb_tenant
-- ----------------------------
DROP TABLE IF EXISTS `tb_tenant`;
CREATE TABLE `tb_tenant` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_name` varchar(60) NOT NULL DEFAULT '' COMMENT '租户/工作区名称',
  `owner_user_id` int(10) NOT NULL DEFAULT '0' COMMENT '业主用户ID，对应 tb_user_info.id；MVP 一用户一租户',
  `timezone` varchar(64) NOT NULL DEFAULT 'Asia/Shanghai' COMMENT '租户时区，用于排期展示与计量周期',
  `locale` varchar(16) NOT NULL DEFAULT 'zh-Hans' COMMENT '界面默认语言，与草稿目标语种分开',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0正常1冻结2关闭',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_owner` (`owner_user_id`),
  KEY `idx_tenant_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='租户表';

-- ----------------------------
-- Table structure for tb_translate_config
-- ----------------------------
DROP TABLE IF EXISTS `tb_translate_config`;
CREATE TABLE `tb_translate_config` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `code` varchar(32) NOT NULL COMMENT '编码',
  `name` varchar(60) NOT NULL DEFAULT '' COMMENT '名称',
  `type` int(1) NOT NULL DEFAULT '1' COMMENT '翻译类型，1常规翻译，2AI翻译',
  `ai_model` varchar(100) NOT NULL DEFAULT '' COMMENT '使用的ai模型',
  `api_key` varchar(200) NOT NULL DEFAULT '' COMMENT '第三方的apiKey',
  `request_url` varchar(200) NOT NULL DEFAULT '' COMMENT '请求地址',
  `sort_order` int(4) NOT NULL DEFAULT '0' COMMENT '排序，值大靠前',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，1启用0停用',
  `is_proxy` int(1) NOT NULL DEFAULT '0' COMMENT '是否启动代理，默认0不启用，1启用',
  `is_free` int(1) NOT NULL DEFAULT '0' COMMENT '是否免费，默认0收费，1免费',
  `free_quota` int(8) NOT NULL DEFAULT '0' COMMENT '免费额度',
  `client_id` varchar(100) NOT NULL DEFAULT '' COMMENT '第三方客户端ID',
  `client_secret` varchar(100) NOT NULL DEFAULT '' COMMENT '第三方客户端密钥',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_translate_config_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='翻译配置表';

-- ----------------------------
-- Table structure for tb_usage_event
-- ----------------------------
DROP TABLE IF EXISTS `tb_usage_event`;
CREATE TABLE `tb_usage_event` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `user_id` int(10) NOT NULL DEFAULT '0' COMMENT '用户ID',
  `event_type` varchar(32) NOT NULL DEFAULT '' COMMENT '事件类型，account_bind/publish/ai_generate/source_add',
  `quantity` int(10) NOT NULL DEFAULT '1' COMMENT '计量数量，默认1',
  `period_key` varchar(7) NOT NULL DEFAULT '' COMMENT '计量账期，格式YYYY-MM，按租户时区归账',
  `related_type` varchar(32) NOT NULL DEFAULT '' COMMENT '关联对象类型，如 draft/job/source/channel_account',
  `related_id` int(10) NOT NULL DEFAULT '0' COMMENT '关联对象ID',
  `token_count` int(10) NOT NULL DEFAULT '0' COMMENT 'AI消耗token数，非AI事件为0',
  `cost_amount` decimal(10,4) NOT NULL DEFAULT '0.0000' COMMENT '预估成本，用于核对套餐是否覆盖模型与平台API费用',
  `occur_time` datetime DEFAULT NULL COMMENT '事件发生时间',
  `remark` varchar(256) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_usage_tenant_type_period` (`tenant_id`,`event_type`,`period_key`),
  KEY `idx_usage_occur` (`tenant_id`,`occur_time`),
  KEY `idx_usage_related` (`related_type`,`related_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COMMENT='用量事件表';

-- ----------------------------
-- Table structure for tb_user_ai_model
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_ai_model`;
CREATE TABLE `tb_user_ai_model` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `user_id` int(10) NOT NULL COMMENT '用户ID',
  `model_id` int(10) NOT NULL COMMENT '选用的模型ID，对应 tb_ai_model.id',
  `model_code` varchar(32) NOT NULL DEFAULT '' COMMENT '模型编码冗余，便于查询',
  `use_own_key` int(1) NOT NULL DEFAULT '0' COMMENT '0使用平台Key 1使用用户自己的Key',
  `api_key_enc` varchar(2048) NOT NULL DEFAULT '' COMMENT '用户自己的 API key 密文，不下发明文',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '0当前选用1非当前',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_ai_provider` (`tenant_id`,`user_id`,`model_id`),
  KEY `idx_user_ai_model` (`model_id`),
  KEY `idx_user_ai_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='用户与AI模型关系表，记录选型与可选自有Key';

-- ----------------------------
-- Table structure for tb_user_content_source
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_content_source`;
CREATE TABLE `tb_user_content_source` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `source_id` int(10) NOT NULL COMMENT '内容源ID，对应tb_content_source表id',
  `source_name` varchar(120) NOT NULL DEFAULT '' COMMENT '内容源名称',
  `source_url` varchar(512) NOT NULL DEFAULT '' COMMENT '源地址',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0启用1停用',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_content_tid` (`tenant_id`),
  KEY `idx_user_content_sid` (`source_id`),
  KEY `idx_user_content_ctime` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户订阅的RSS源关系表';

-- ----------------------------
-- Table structure for tb_user_draft
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_draft`;
CREATE TABLE `tb_user_draft` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `assets_id` int(10) NOT NULL DEFAULT '0' COMMENT '素材ID,对应tb_content_assets表的id',
  `title` varchar(256) NOT NULL DEFAULT '' COMMENT '草稿标题',
  `body` mediumtext COMMENT '草稿正文，须为原创表述，禁止原文贴上',
  `content_hash` varchar(64) NOT NULL DEFAULT '' COMMENT '正文指纹，用于近似查重',
  `target_lang` varchar(16) NOT NULL DEFAULT '' COMMENT '目标语种，与界面语言分开',
  `persona` varchar(256) NOT NULL DEFAULT '' COMMENT '人设/口吻，MVP 用字段预留，模板表二期再拆',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0已生成1已润色2已确认3已排期4已发布5已取消',
  `ai_prompt_summary` varchar(512) NOT NULL DEFAULT '' COMMENT '生成提示词摘要，供合规留痕',
  `ai_model` varchar(64) NOT NULL DEFAULT '' COMMENT '生成所用模型标识',
  `confirmed_by` int(10) NOT NULL DEFAULT '0' COMMENT '人工确认人用户ID，未确认为0',
  `confirmed_time` datetime DEFAULT NULL COMMENT '人工确认时间，未确认不得进入发布队列',
  `is_public` int(1) NOT NULL DEFAULT '1' COMMENT '是否公开，默认0否，1是',
  `created_by` int(10) NOT NULL DEFAULT '0' COMMENT '创建人用户ID',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_draft_tenant_status` (`tenant_id`,`status`),
  KEY `idx_draft_item` (`assets_id`),
  KEY `idx_draft_hash` (`tenant_id`,`content_hash`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COMMENT='用户草稿表';

-- ----------------------------
-- Table structure for tb_user_info
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_info`;
CREATE TABLE `tb_user_info` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '订阅人用户ID，系统预置源为0',
  `username` varchar(60) NOT NULL DEFAULT '' COMMENT '用户登陆名',
  `account_no` varchar(50) NOT NULL DEFAULT '' COMMENT '客户账号',
  `mobile` varchar(11) NOT NULL DEFAULT '' COMMENT '手机号',
  `unionId` varchar(256) NOT NULL DEFAULT '' COMMENT '微信唯一 ID',
  `openid` varchar(256) NOT NULL DEFAULT '' COMMENT '微信openid',
  `nickname` varchar(60) NOT NULL DEFAULT '' COMMENT '昵称',
  `password` varchar(60) NOT NULL DEFAULT '' COMMENT '密码',
  `salt` varchar(60) NOT NULL DEFAULT '' COMMENT '密码加盐',
  `member_type` int(1) NOT NULL DEFAULT '0' COMMENT '会员类型，默认0非会员，1标准会员，2专业会员',
  `member_expire_time` datetime DEFAULT NULL COMMENT '会员到期时间',
  `login_type` varchar(60) NOT NULL DEFAULT '' COMMENT '登录类型',
  `points` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '积分',
  `balance` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '余额',
  `unbalance` decimal(6,2) NOT NULL DEFAULT '0.00' COMMENT '冻结金额',
  `source_id` int(2) NOT NULL DEFAULT '1' COMMENT '用户来源，1小程序2手机APP3公众号4pc5后台6邀请注册9自动注册',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '会员状态，0未激活1已激活2已冻结',
  `cid` varchar(60) NOT NULL DEFAULT '' COMMENT '用户设备ID',
  `sex` int(1) NOT NULL DEFAULT '0' COMMENT '性别，默认0男1女',
  `age` int(3) NOT NULL DEFAULT '0' COMMENT '年龄',
  `birthdy` datetime DEFAULT NULL COMMENT '生日',
  `email` varchar(60) NOT NULL DEFAULT '' COMMENT '邮箱',
  `avatar` varchar(512) NOT NULL DEFAULT '' COMMENT '头像地址',
  `qr_code` varchar(200) NOT NULL DEFAULT '' COMMENT '用户二维码地址',
  `registerip` varchar(20) NOT NULL DEFAULT '' COMMENT '注册IP',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识;删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_uname` (`username`),
  KEY `idx_user_tenant_id` (`tenant_id`),
  KEY `idx_user_mobile` (`mobile`),
  KEY `idx_user_openid` (`openid`),
  KEY `idx_user_ctime` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- Table structure for tb_user_subscription
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_subscription`;
CREATE TABLE `tb_user_subscription` (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
  `tenant_id` int(10) NOT NULL COMMENT '租户ID',
  `plan_id` int(10) NOT NULL COMMENT '套餐ID',
  `status` int(1) NOT NULL DEFAULT '0' COMMENT '状态，0试用中1已生效2已过期3已取消4已暂停',
  `start_time` datetime DEFAULT NULL COMMENT '生效开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '到期时间，试用必须有明确截止点',
  `auto_renew` int(1) NOT NULL DEFAULT '0' COMMENT '是否自动续费，0否1是；MVP 先走预付月卡/年卡，默认关闭',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  KEY `idx_sub_tenant_status` (`tenant_id`,`status`,`end_time`),
  KEY `idx_sub_plan` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订阅表';

-- ----------------------------
-- Table structure for tb_variable_config
-- ----------------------------
DROP TABLE IF EXISTS `tb_variable_config`;
CREATE TABLE `tb_variable_config` (
  `id` int(5) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `pid` int(4) NOT NULL DEFAULT '0' COMMENT '父id',
  `code` varchar(50) NOT NULL DEFAULT '' COMMENT '变量编码，唯一',
  `content` varchar(2000) NOT NULL DEFAULT '' COMMENT '变量内容',
  `memo` varchar(255) NOT NULL DEFAULT '' COMMENT '配置描述',
  `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识;删除标识，0未删除1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_variable_config` (`code`) USING BTREE,
  KEY `idx_variable_config_ctime` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='变量配置表';


CREATE TABLE `tb_content_source_logs` (
     `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
     `source_id` int(4) NOT NULL COMMENT '内容源ID',
     `source_name` varchar(60) NOT NULL DEFAULT '' COMMENT '内容源名称',
     `source_type` varchar(30) NOT NULL DEFAULT '' COMMENT '来源类型，RSS,API,spider',
     `source_config` varchar(400) NOT NULL DEFAULT '' COMMENT '第三方提供者配置,JSON格式',
     `source_url` varchar(512) NOT NULL DEFAULT '' COMMENT '源地址',
     `fetch_interval_min` int(4) NOT NULL DEFAULT '30' COMMENT '采集间隔（分钟）',
     `fetch_used_time` int(6) NOT NULL DEFAULT '0' COMMENT '采集消耗间隔, 单位秒',
     `total_count` int(4) NOT NULL DEFAULT '0' COMMENT '采集总数量',
     `success_count` int(4) NOT NULL DEFAULT '0' COMMENT '采集成功数量',
     `failure_count` int(4) NOT NULL DEFAULT '0' COMMENT '采集失败数量',
     `erroe_msg` varchar(512) NOT NULL DEFAULT '' COMMENT '失败原因',
     `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
     `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
     PRIMARY KEY (`id`),
     KEY `idx_source_logs_source_id` (`source_id`)
) ENGINE=InnoDB AUTO_INCREMENT=32 DEFAULT CHARSET=utf8mb4 COMMENT='内容源拉取日志，记录每次源拉取的情况';

