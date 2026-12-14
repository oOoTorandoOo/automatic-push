


-- ----------------------------
-- Table structure for tb_translate_usage
-- ----------------------------
DROP TABLE IF EXISTS `tb_translate_usage`;
CREATE TABLE `tb_translate_usage` (
    `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '唯一主键',
    `config_id` int(4) NOT NULL COMMENT '翻译配置表 ID',
    `code` varchar(32) NOT NULL COMMENT '翻译提供商对应的编码',
    `period_key` varchar(10) NOT NULL COMMENT '统计周期，格式：2026-12',
    `used_amount` int(10) NOT NULL DEFAULT '0' COMMENT '当前使用量',
    `exhausted` int(1) NOT NULL DEFAULT '0' COMMENT '是否用完免费额度，0 未用完，1 用完',
    `created_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `delete_mark` int(1) NOT NULL DEFAULT '0' COMMENT '删除标识，0未删除1删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_translate_usage` (`config_id`, `period_key`),
    KEY `idx_translate_usage_ctime` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=0 DEFAULT CHARSET=utf8mb4 COMMENT='翻译额度使用量记录表';

alter table tb_translate_config add COLUMN  `quota_unit` varchar(10) NOT NULL DEFAULT '' COMMENT '额度单位，char字符，token' after free_quota;

alter table tb_translate_config add COLUMN  `bill_after_free` int(1) NOT NULL DEFAULT '0' COMMENT '免费用完后，是否还允许这家按收费继续用。1 可以，0 本月停用这家' after quota_unit;
  
