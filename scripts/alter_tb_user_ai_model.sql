-- 已有库执行一次：允许多个提供商，并补上 Claude。
ALTER TABLE `tb_user_ai_model` DROP INDEX `uk_user_ai_current`;
ALTER TABLE `tb_user_ai_model` ADD UNIQUE KEY `uk_user_ai_provider` (`tenant_id`,`user_id`,`model_id`);

INSERT INTO `tb_ai_model` (`tenant_id`,`model_code`,`model_name`,`provider`,`api_url`,`api_key_enc`,`model_id`,`is_default`,`impl_status`,`sort_order`,`status`,`remark`,`delete_mark`)
SELECT 0,'claude','Claude','anthropic','https://api.anthropic.com','','claude-sonnet-4-5',0,0,50,0,'Anthropic Messages API',0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `tb_ai_model` WHERE `model_code`='claude');

UPDATE `tb_ai_model` SET `impl_status`=0, `status`=0 WHERE `model_code` IN ('deepseek','openai','gemini','grok','claude') AND `delete_mark`=0;
