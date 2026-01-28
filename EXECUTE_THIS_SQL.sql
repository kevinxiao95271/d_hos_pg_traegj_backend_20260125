-- ===================================================================
-- SQL执行指南 - 评审任务API增强
-- ===================================================================
-- 请按顺序执行以下两个SQL块
-- ===================================================================

-- ===================================================================
-- 第一步: 添加award字段
-- ===================================================================
USE d_hos_pinguan_traegj_20260125;

-- 1. 添加award字段到project表
ALTER TABLE `project`
ADD COLUMN `award` varchar(50) DEFAULT NULL
COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
AFTER `status`;

-- 2. 为award字段创建索引
CREATE INDEX `idx_award` ON `project`(`award`);

-- 3. 更新review_task表的字段注释
ALTER TABLE `review_task`
MODIFY COLUMN `review_type` varchar(20) NOT NULL
COMMENT '评审类型：review-书审，interview-面谈，final-决赛';

-- 验证第一步是否成功
SELECT 'Step 1 Complete: award field added' AS Status;
DESC project;  -- 应该能看到award字段

-- ===================================================================
-- 第二步: 更新专家姓名
-- ===================================================================

-- 将"专家1-5"改为真实的中文姓名
UPDATE `sys_user` SET `name` = '李明' WHERE `phone` = '13900139001';
UPDATE `sys_user` SET `name` = '王芳' WHERE `phone` = '13900139002';
UPDATE `sys_user` SET `name` = '张伟' WHERE `phone` = '13900139003';
UPDATE `sys_user` SET `name` = '陈静' WHERE `phone` = '13900139004';
UPDATE `sys_user` SET `name` = '刘强' WHERE `phone` = '13900139005';

-- 验证第二步是否成功
SELECT 'Step 2 Complete: expert names updated' AS Status;

SELECT
    phone AS '手机号',
    name AS '姓名',
    title AS '职称',
    organization AS '单位'
FROM sys_user
WHERE role = 'expert'
ORDER BY phone;

-- ===================================================================
-- 最终验证
-- ===================================================================

-- 检查是否还有"专家X"这样的名字
SELECT COUNT(*) AS '仍使用测试名称的专家数'
FROM sys_user
WHERE role = 'expert' AND name LIKE '专家%';
-- 如果返回0，说明全部更新成功

SELECT '===== SQL执行完成！ =====' AS Message;
SELECT '现在可以重启应用或运行测试脚本验证API' AS 'Next Step';
