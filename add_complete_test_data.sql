-- 补充完整测试数据 - 覆盖各种状态和分组
-- 执行日期: 2026-01-26
-- 说明: 此脚本会添加更多测试项目，覆盖所有状态

USE d_hos_pinguan_traegj_20260125;

-- ============================================
-- 1. 补充更多参赛项目（覆盖所有状态）
-- ============================================

-- 当前已有15个项目，继续添加项目16-30
INSERT INTO `project` (`competition_id`, `project_no`, `project_name`, `institution_id`, `participant_id`, `group_type`, `group_code`, `status`, `registration_time`) VALUES
-- 草稿状态 (draft) - 2个
(1, 'ZJ2025016', '品管圈在提升ICU护理质量中的应用', 1, 1, NULL, NULL, 'draft', '2025-01-22 09:00:00'),
(1, 'ZJ2025017', '品管圈在改善门诊流程中的应用', 2, 2, NULL, NULL, 'draft', '2025-01-22 10:00:00'),

-- 已提交状态 (submitted) - 3个
(1, 'ZJ2025018', '品管圈在降低患者投诉率中的应用', 3, 3, 'basic', 'A1', 'submitted', '2025-01-22 11:00:00'),
(1, 'ZJ2025019', '品管圈在提升手术室管理质量中的应用', 4, 4, 'basic', 'A2', 'submitted', '2025-01-22 12:00:00'),
(1, 'ZJ2025020', '品管圈在改善患者住院体验中的应用', 5, 5, 'comprehensive', 'B1', 'submitted', '2025-01-22 13:00:00'),

-- 评审中状态 (reviewing) - 3个
(1, 'ZJ2025021', '品管圈在提升药品管理质量中的应用', 6, 6, 'basic', 'A3', 'reviewing', '2025-01-22 14:00:00'),
(1, 'ZJ2025022', '品管圈在降低医疗纠纷中的应用', 7, 7, 'comprehensive', 'B2', 'reviewing', '2025-01-22 15:00:00'),
(1, 'ZJ2025023', '品管圈在改善检验科服务质量中的应用', 8, 8, 'basic', 'A1', 'reviewing', '2025-01-22 16:00:00'),

-- 已评审状态 (reviewed) - 2个
(1, 'ZJ2025024', '品管圈在提升放射科服务效率中的应用', 9, 9, 'comprehensive', 'B3', 'reviewed', '2025-01-22 17:00:00'),
(1, 'ZJ2025025', '品管圈在降低院内感染率中的应用', 10, 10, 'basic', 'A2', 'reviewed', '2025-01-22 18:00:00'),

-- 淘汰状态 (eliminated) - 2个
(1, 'ZJ2025026', '品管圈在提升后勤保障质量中的应用', 11, 11, 'basic', 'A3', 'eliminated', '2025-01-22 19:00:00'),
(1, 'ZJ2025027', '品管圈在改善设备维护管理中的应用', 12, 12, 'comprehensive', 'B1', 'eliminated', '2025-01-22 20:00:00'),

-- 入围状态 (advanced) - 已设置面谈分组 - 3个
(1, 'ZJ2025028', '品管圈在提升重症监护质量中的应用', 13, 13, 'interview', 'I1', 'advanced', '2025-01-23 09:00:00'),
(1, 'ZJ2025029', '品管圈在改善康复科服务质量中的应用', 14, 14, 'interview', 'I1', 'advanced', '2025-01-23 10:00:00'),
(1, 'ZJ2025030', '品管圈在提升儿科护理安全中的应用', 15, 15, 'interview', 'I2', 'advanced', '2025-01-23 11:00:00'),

-- 入围状态 (advanced) - 已设置决赛分组和奖项 - 3个
(1, 'ZJ2025031', '品管圈在降低手术并发症中的应用', 1, 1, 'final', 'F1', 'advanced', '2025-01-23 12:00:00'),
(1, 'ZJ2025032', '品管圈在提升急诊救治效率中的应用', 2, 2, 'final', 'F1', 'advanced', '2025-01-23 13:00:00'),
(1, 'ZJ2025033', '品管圈在改善慢病管理质量中的应用', 3, 3, 'final', 'F2', 'advanced', '2025-01-23 14:00:00');

-- ============================================
-- 2. 为决赛项目设置奖项（需要先执行add_award_field.sql）
-- ============================================

-- 注意：只有在执行了add_award_field.sql之后才能执行以下语句
UPDATE `project` SET `award` = 'first' WHERE `project_no` = 'ZJ2025031';
UPDATE `project` SET `award` = 'first' WHERE `project_no` = 'ZJ2025032';
UPDATE `project` SET `award` = 'second' WHERE `project_no` = 'ZJ2025033';

-- 为之前的入围项目(id=5,8,15)也设置奖项和决赛分组
UPDATE `project` SET `group_type` = 'final', `group_code` = 'F1', `award` = 'third' WHERE `id` = 5;
UPDATE `project` SET `group_type` = 'final', `group_code` = 'F2', `award` = 'third' WHERE `id` = 8;
UPDATE `project` SET `group_type` = 'final', `group_code` = 'F2', `award` = 'excellence' WHERE `id` = 15;

-- ============================================
-- 3. 补充评审任务数据（书评、面谈、决赛）
-- ============================================

-- 为新项目分配评审任务
INSERT INTO `review_task` (`competition_id`, `project_id`, `expert_id`, `review_type`, `status`, `assign_time`, `confirm_time`, `complete_time`) VALUES
-- 书评任务 (review)
(1, 18, 16, 'review', 'pending', '2025-01-23 09:00:00', NULL, NULL),
(1, 18, 17, 'review', 'pending', '2025-01-23 09:30:00', NULL, NULL),
(1, 19, 18, 'review', 'confirmed', '2025-01-23 10:00:00', '2025-01-23 11:00:00', NULL),
(1, 20, 16, 'review', 'completed', '2025-01-23 10:30:00', '2025-01-23 11:30:00', '2025-01-24 14:00:00'),

-- 面谈任务 (interview)
(1, 28, 16, 'interview', 'pending', '2025-01-24 09:00:00', NULL, NULL),
(1, 28, 17, 'interview', 'confirmed', '2025-01-24 09:30:00', '2025-01-24 10:00:00', NULL),
(1, 29, 18, 'interview', 'completed', '2025-01-24 10:00:00', '2025-01-24 10:30:00', '2025-01-25 15:00:00'),
(1, 30, 16, 'interview', 'completed', '2025-01-24 10:30:00', '2025-01-24 11:00:00', '2025-01-25 16:00:00'),

-- 决赛任务 (final)
(1, 31, 17, 'final', 'pending', '2025-01-25 09:00:00', NULL, NULL),
(1, 31, 18, 'final', 'confirmed', '2025-01-25 09:30:00', '2025-01-25 10:00:00', NULL),
(1, 32, 16, 'final', 'completed', '2025-01-25 10:00:00', '2025-01-25 10:30:00', '2025-01-26 11:00:00'),
(1, 33, 17, 'final', 'completed', '2025-01-25 10:30:00', '2025-01-25 11:00:00', '2025-01-26 12:00:00');

-- ============================================
-- 4. 补充评审评分数据
-- ============================================

-- 为已完成的评审任务添加评分
INSERT INTO `review_score` (`task_id`, `project_id`, `expert_id`, `plan_score`, `problem_score`, `action_score`, `success_score`, `review_score`, `operation_score`, `material_score`, `total_score`, `highlights`, `shortcomings`, `review_time`) VALUES
-- 项目20的书评评分
(14, 20, 16, 87.0, 85.0, 88.0, 90.0, 86.0, 87.0, 85.0, 608.0, '项目整体设计良好，实施过程清晰', '部分数据分析需要加强', '2025-01-24 14:00:00'),

-- 项目29的面谈评分
(17, 29, 18, 90.0, 88.0, 89.0, 92.0, 90.0, 89.0, 88.0, 626.0, '团队协作优秀，创新性强', '建议增加长期跟踪数据', '2025-01-25 15:00:00'),

-- 项目30的面谈评分
(18, 30, 16, 88.0, 87.0, 86.0, 91.0, 88.0, 87.0, 86.0, 613.0, '实施效果显著，数据充分', '资料呈现可以更规范', '2025-01-25 16:00:00'),

-- 项目32的决赛评分
(21, 32, 16, 92.0, 90.0, 91.0, 94.0, 92.0, 91.0, 90.0, 640.0, '项目具有极高的推广价值，团队表现出色', '建议进一步优化成本效益分析', '2025-01-26 11:00:00'),

-- 项目33的决赛评分
(22, 33, 17, 89.0, 88.0, 87.0, 92.0, 90.0, 88.0, 87.0, 621.0, '项目实施规范，效果明显', '部分创新点可以进一步深化', '2025-01-26 12:00:00');

-- ============================================
-- 5. 更新原有项目的状态（使数据更真实）
-- ============================================

-- 将部分submitted项目更新为reviewing
UPDATE `project` SET `status` = 'reviewing' WHERE `id` IN (1, 2, 6);

-- 将部分reviewed项目更新为advanced并设置面谈分组
UPDATE `project` SET `status` = 'advanced', `group_type` = 'interview', `group_code` = 'I1' WHERE `id` IN (4);
UPDATE `project` SET `status` = 'advanced', `group_type` = 'interview', `group_code` = 'I2' WHERE `id` IN (7, 10);

-- ============================================
-- 6. 验证数据
-- ============================================

-- 查看项目状态分布
SELECT
    status AS '状态',
    COUNT(*) AS '项目数'
FROM project
WHERE competition_id = 1
GROUP BY status
ORDER BY status;

-- 查看分组类型分布
SELECT
    COALESCE(group_type, '未分组') AS '分组类型',
    COUNT(*) AS '项目数'
FROM project
WHERE competition_id = 1
GROUP BY group_type
ORDER BY group_type;

-- 查看评审任务类型分布
SELECT
    review_type AS '评审类型',
    status AS '任务状态',
    COUNT(*) AS '任务数'
FROM review_task
WHERE competition_id = 1
GROUP BY review_type, status
ORDER BY review_type, status;

-- 查看决赛项目及奖项设置情况
SELECT
    id AS '项目ID',
    project_no AS '项目编号',
    project_name AS '项目名称',
    group_code AS '决赛组别',
    COALESCE(award, '未设置') AS '奖项',
    status AS '状态'
FROM project
WHERE competition_id = 1 AND group_type = 'final'
ORDER BY id;

-- 统计总览
SELECT '测试数据统计' AS '说明';
SELECT
    '项目总数' AS '指标',
    COUNT(*) AS '数值'
FROM project WHERE competition_id = 1
UNION ALL
SELECT
    '评审任务总数',
    COUNT(*)
FROM review_task WHERE competition_id = 1
UNION ALL
SELECT
    '评分记录总数',
    COUNT(*)
FROM review_score
UNION ALL
SELECT
    '决赛项目数',
    COUNT(*)
FROM project WHERE competition_id = 1 AND group_type = 'final'
UNION ALL
SELECT
    '已设置奖项的项目数',
    COUNT(*)
FROM project WHERE competition_id = 1 AND award IS NOT NULL;

SELECT '✅ 测试数据补充完成！' AS '结果';
