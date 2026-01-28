-- 添加项目奖项字段和更新评审类型注释
-- 执行日期: 2026-01-26

USE d_hos_pinguan_traegj_20260125;

-- 1. 为project表添加award字段
ALTER TABLE `project`
ADD COLUMN `award` varchar(50) DEFAULT NULL
COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
AFTER `status`;

-- 2. 为award字段创建索引
CREATE INDEX `idx_award` ON `project`(`award`);

-- 3. 更新review_task表的review_type字段注释（支持final类型）
ALTER TABLE `review_task`
MODIFY COLUMN `review_type` varchar(20) NOT NULL
COMMENT '评审类型：review-书审，interview-面谈，final-决赛';

-- 4. 验证修改
SHOW COLUMNS FROM `project` WHERE Field = 'award';
SHOW COLUMNS FROM `review_task` WHERE Field = 'review_type';

SELECT 'award字段添加成功' as result;
