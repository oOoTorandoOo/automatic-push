-- 小白鸽 tb_plan 套餐初始化（增量脚本）
-- 依据已确认会员体系（2026-11-24，见会员与定价方案 Page）：
--   试用：5 次发送 + 5 次 AI（周期内总量），建议 14 天上限、先到为准；可绑 1 个账号；公开源 + 1 个自有源；不开放定时发布
--   创作者：¥69 / ¥690；每月发送 300、AI 450；绑定账号 3；内容源 10；开放定时发布
--   专业：¥129 / ¥1,290；每月发送 600、AI 900；绑定账号 8；内容源 30；开放定时发布
--   工作室：¥199 / ¥1,990；每月发送 1,200、AI 1,800；绑定账号 20；内容源 80；开放定时发布
--   年付按 10 个月计费（相当于送 2 个月）；年卡的月度配额与对应月卡相同，按月统筹、不按日清零
--   预警阈值 30%、50%；多平台统一收费，不按平台加价；预付月卡/年卡，自动续费默认关闭（订阅表，不在本脚本）
--
-- 使用说明：
--   1. 只初始化 tb_plan 数据，不改表结构，不写全量 push.sql。
--   2. 请确认是开发库后再执行；可重复执行，已存在相同 plan_code 的行不会被覆盖。
--   3. ipa_code（苹果支付）尚未确定商品编码，先留空，避免写入未上架的 SKU。
--   4. content 为 utf8mb4 下 varchar(400)，本脚本每条 CHAR_LENGTH 均不超过 400。
--
-- content JSON 约定（供套餐页展示；配额与售价以列值为准，不在 JSON 里重复数字）：
--   tier                  档位：trial / creator / pro / studio；月卡与年卡共用同一档，便于前端切换周期
--   tagline               一句话定位
--   features              权益说明列表
--   scheduledPublish      是否开放定时发布
--   quotaScope            month=按月统筹；period=本套餐周期内总量（试用）
--   publicSourcesIncluded 是否可使用平台公开源（试用额外可订 1 个自有源，见 quota_source）
--   expireRule            first=满额或到期先到为准（仅试用）
--   warnPercent           用量预警百分比（付费档）
--   yearPayMonths         年付按几个月计费（仅年卡，已确认为 10）
--
-- 示例（开发库）：
--   mysql -h 127.0.0.1 -P 3306 -u <user> -p <dbname> < scripts/push-plan-init.sql

SET NAMES utf8mb4;

-- 试用（trial），content 字符数 223
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'trial', '试用', 0, 0, 14, 1, 5, 5, 1, '0.00', '', '{"tier":"trial","tagline":"验证主流程，5次生成","features":["注册后自动开始","发送与AI均为周期内5次总量，满额或14天先到为准","公开源+1个自有源","不开放定时发布","到期未付费按已过期处理"],"scheduledPublish":false,"quotaScope":"period","publicSourcesIncluded":true,"expireRule":"first"}', 'CNY', 10, 0, '已确认会员体系：试用5次生成，建议14天上限、先到为准', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'trial'
);

-- 创作者月卡（creator_month），content 字符数 180
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'creator_month', '创作者月卡', 1, 1, 1, 3, 300, 450, 10, '69.00', '', '{"tier":"creator","tagline":"个人入门，日均10条发送","features":["开放定时发布","多平台统一收费，不按平台加价","配额按月统筹，不按日清零","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50]}', 'CNY', 20, 0, '已确认：月付69元；发送300/AI450；年付另见创作者年卡', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'creator_month'
);

-- 创作者年卡（creator_year），content 字符数 220
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'creator_year', '创作者年卡', 1, 2, 1, 3, 300, 450, 10, '690.00', '', '{"tier":"creator","tagline":"个人入门，日均10条发送","features":["开放定时发布","多平台统一收费，不按平台加价","配额仍按月统筹，不按日清零","年付按10个月计费，相当于送2个月","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50],"yearPayMonths":10}', 'CNY', 21, 0, '已确认：年付按10个月计费，690元；月度配额与月卡相同', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'creator_year'
);

-- 专业月卡（pro_month），content 字符数 174
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'pro_month', '专业月卡', 1, 1, 1, 8, 600, 900, 30, '129.00', '', '{"tier":"pro","tagline":"稳定更新或小规模多号","features":["开放定时发布","多平台统一收费，不按平台加价","配额按月统筹，不按日清零","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50]}', 'CNY', 30, 0, '已确认：月付129元；发送600/AI900', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'pro_month'
);

-- 专业年卡（pro_year），content 字符数 214
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'pro_year', '专业年卡', 1, 2, 1, 8, 600, 900, 30, '1290.00', '', '{"tier":"pro","tagline":"稳定更新或小规模多号","features":["开放定时发布","多平台统一收费，不按平台加价","配额仍按月统筹，不按日清零","年付按10个月计费，相当于送2个月","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50],"yearPayMonths":10}', 'CNY', 31, 0, '已确认：年付按10个月计费，1290元；月度配额与月卡相同', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'pro_year'
);

-- 工作室月卡（studio_month），content 字符数 176
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'studio_month', '工作室月卡', 1, 1, 1, 20, 1200, 1800, 80, '199.00', '', '{"tier":"studio","tagline":"小团队或多账号运营","features":["开放定时发布","多平台统一收费，不按平台加价","配额按月统筹，不按日清零","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50]}', 'CNY', 40, 0, '已确认：月付199元；发送1200/AI1800', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'studio_month'
);

-- 工作室年卡（studio_year），content 字符数 216
INSERT INTO `tb_plan` (`plan_code`, `plan_name`, `plan_type`, `period_type`, `period_value`, `quota_account`, `quota_publish_month`, `quota_ai_month`, `quota_source`, `price_amount`, `ipa_code`, `content`, `currency`, `sort_order`, `status`, `remark`, `delete_mark`)
SELECT 'studio_year', '工作室年卡', 1, 2, 1, 20, 1200, 1800, 80, '1990.00', '', '{"tier":"studio","tagline":"小团队或多账号运营","features":["开放定时发布","多平台统一收费，不按平台加价","配额仍按月统筹，不按日清零","年付按10个月计费，相当于送2个月","用量达30%与50%时预警"],"scheduledPublish":true,"quotaScope":"month","warnPercent":[30,50],"yearPayMonths":10}', 'CNY', 41, 0, '已确认：年付按10个月计费，1990元；月度配额与月卡相同', 0
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `tb_plan` WHERE `plan_code` = 'studio_year'
);

-- 核对写入结果与 content 长度（应 <= 400）
SELECT
    `id`,
    `plan_code`,
    `plan_name`,
    `plan_type`,
    `period_type`,
    `period_value`,
    `quota_account`,
    `quota_publish_month`,
    `quota_ai_month`,
    `quota_source`,
    `price_amount`,
    `ipa_code`,
    CHAR_LENGTH(`content`) AS content_chars,
    `currency`,
    `sort_order`,
    `status`,
    `content`
FROM `tb_plan`
WHERE `plan_code` IN (
    'trial',
    'creator_month',
    'creator_year',
    'pro_month',
    'pro_year',
    'studio_month',
    'studio_year'
)
ORDER BY `sort_order`, `id`;
