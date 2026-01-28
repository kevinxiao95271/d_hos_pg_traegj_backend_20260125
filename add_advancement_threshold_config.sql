-- 补充系统配置（如果init_data.sql中没有）
-- 入围分数阈值：百分制80分，对应700分制为 80*7=560分
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `description`) VALUES
('advancement_score_threshold', '80', 'score', '入围分数阈值（百分制，满分100）')
ON DUPLICATE KEY UPDATE `config_value` = '80';

-- 说明：
-- advancement_score_threshold = 80 表示平均分（百分制）≥ 80分才能入围
-- 计算方式：总分 / 7 = 百分制平均分
-- 例如：总分 560 / 7 = 80分（达标）
--       总分 553 / 7 = 79分（未达标）
