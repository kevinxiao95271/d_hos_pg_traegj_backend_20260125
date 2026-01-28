-- 补充入围管理和分组调整测试数据
-- 执行日期: 2026-01-26
-- 说明: 补充评分数据，支持入围比例计算和分组调整测试

USE d_hos_pinguan_traegj_20260125;

-- ============================================
-- 1. 补充更多书评评分数据（建立分数梯度）
-- ============================================

-- 为所有已完成的书评任务添加评分
-- 注意：这些任务ID需要根据实际的review_task表调整

-- 高分项目组 (600-650分) - 适合入围
INSERT INTO `review_score` (`task_id`, `project_id`, `expert_id`, `plan_score`, `problem_score`, `action_score`, `success_score`, `review_score`, `operation_score`, `material_score`, `total_score`, `highlights`, `shortcomings`, `review_time`) VALUES
-- 项目1的第二位专家评分（已有id=1和id=2）
-- 项目6的评分（task_id=8）已存在

-- 项目11的书评评分（假设task_id为新增的）
((SELECT MAX(id) + 1 FROM review_task), 11, 16, 88.0, 87.0, 89.0, 91.0, 88.0, 89.0, 87.0, 619.0, '项目执行到位，效果良好', '建议加强数据分析深度', NOW()),

-- 项目12的书评评分
((SELECT MAX(id) + 2 FROM review_task), 12, 17, 85.0, 86.0, 84.0, 88.0, 85.0, 86.0, 84.0, 598.0, '方法得当，团队配合好', '成果展示可以更详细', NOW()),

-- 项目14的书评评分
((SELECT MAX(id) + 3 FROM review_task), 14, 18, 92.0, 91.0, 93.0, 95.0, 92.0, 93.0, 91.0, 647.0, '项目创新性强，实施效果卓越', '已经非常优秀', NOW()),

-- 项目9的书评评分
((SELECT MAX(id) + 4 FROM review_task), 9, 16, 89.0, 88.0, 90.0, 92.0, 89.0, 90.0, 88.0, 626.0, '整体质量高，值得推广', '可适当增加案例对比', NOW());

-- 中分项目组 (550-599分) - 可能入围
INSERT INTO `review_score` (`task_id`, `project_id`, `expert_id`, `plan_score`, `problem_score`, `action_score`, `success_score`, `review_score`, `operation_score`, `material_score`, `total_score`, `highlights`, `shortcomings`, `review_time`) VALUES
-- 项目3的书评评分
((SELECT MAX(id) + 5 FROM review_task), 3, 16, 82.0, 83.0, 81.0, 85.0, 82.0, 83.0, 81.0, 577.0, '项目基础扎实', '创新性有待提升', NOW()),

-- 项目7的书评评分
((SELECT MAX(id) + 6 FROM review_task), 7, 17, 83.0, 84.0, 82.0, 86.0, 83.0, 84.0, 82.0, 584.0, '实施规范，记录完整', '效果评估可以更量化', NOW()),

-- 项目13的书评评分
((SELECT MAX(id) + 7 FROM review_task), 13, 18, 84.0, 85.0, 83.0, 87.0, 84.0, 85.0, 83.0, 591.0, '思路清晰，执行有力', '推广价值需要进一步验证', NOW());

-- 低分项目组 (500-549分) - 不入围
INSERT INTO `review_score` (`task_id`, `project_id`, `expert_id`, `plan_score`, `problem_score`, `action_score`, `success_score`, `review_score`, `operation_score`, `material_score`, `total_score`, `highlights`, `shortcomings`, `review_time`) VALUES
-- 项目21的书评评分
((SELECT MAX(id) + 8 FROM review_task), 21, 16, 75.0, 76.0, 74.0, 78.0, 75.0, 76.0, 74.0, 528.0, '基本完成任务要求', '多项指标未达标，需要改进', NOW()),

-- 项目22的书评评分
((SELECT MAX(id) + 9 FROM review_task), 22, 17, 76.0, 77.0, 75.0, 79.0, 76.0, 77.0, 75.0, 535.0, '有一定成效', '实施过程不够系统', NOW()),

-- 项目23的书评评分
((SELECT MAX(id) + 10 FROM review_task), 23, 18, 78.0, 79.0, 77.0, 81.0, 78.0, 79.0, 77.0, 549.0, '完成度尚可', '缺乏创新性，效果一般', NOW());

-- ============================================
-- 2. 为新的评分数据添加对应的评审任务
-- ============================================

-- 为还没有任务的项目添加书评任务
INSERT INTO `review_task` (`competition_id`, `project_id`, `expert_id`, `review_type`, `status`, `assign_time`, `confirm_time`, `complete_time`) VALUES
-- 项目11、12、13、14的书评任务
(1, 11, 16, 'review', 'completed', '2025-01-23 15:00:00', '2025-01-23 16:00:00', '2025-01-24 10:00:00'),
(1, 12, 17, 'review', 'completed', '2025-01-23 15:30:00', '2025-01-23 16:30:00', '2025-01-24 11:00:00'),
(1, 14, 18, 'review', 'completed', '2025-01-23 16:00:00', '2025-01-23 17:00:00', '2025-01-24 12:00:00'),
(1, 9, 16, 'review', 'completed', '2025-01-23 16:30:00', '2025-01-23 17:30:00', '2025-01-24 13:00:00'),

-- 项目3、7、13的书评任务
(1, 3, 16, 'review', 'completed', '2025-01-23 17:00:00', '2025-01-23 18:00:00', '2025-01-24 14:00:00'),
(1, 7, 17, 'review', 'completed', '2025-01-23 17:30:00', '2025-01-23 18:30:00', '2025-01-24 15:00:00'),
(1, 13, 18, 'review', 'completed', '2025-01-23 18:00:00', '2025-01-23 19:00:00', '2025-01-24 16:00:00'),

-- 项目21、22、23的书评任务
(1, 21, 16, 'review', 'completed', '2025-01-23 18:30:00', '2025-01-23 19:30:00', '2025-01-24 17:00:00'),
(1, 22, 17, 'review', 'completed', '2025-01-23 19:00:00', '2025-01-23 20:00:00', '2025-01-24 18:00:00'),
(1, 23, 18, 'review', 'completed', '2025-01-23 19:30:00', '2025-01-23 20:30:00', '2025-01-24 19:00:00');

-- ============================================
-- 3. 更新项目状态（基于评分结果）
-- ============================================

-- 将已完成书评且高分的项目更新为reviewed状态
UPDATE `project` SET `status` = 'reviewed'
WHERE `id` IN (11, 12, 14, 9) AND `status` != 'advanced';

-- 将中分项目更新为reviewed状态
UPDATE `project` SET `status` = 'reviewed'
WHERE `id` IN (3, 7, 13) AND `status` != 'advanced';

-- 将低分项目更新为eliminated状态
UPDATE `project` SET `status` = 'eliminated'
WHERE `id` IN (21, 22, 23);

-- ============================================
-- 4. 创建入围阈值配置数据（用于自动计算入围）
-- ============================================

-- 假设我们有一个入围规则：书评平均分≥600分可以入围
-- 根据评分自动设置入围状态

-- 方案1: 按分数线入围（≥600分）
-- 高分项目（已有评分≥600分）自动晋级
UPDATE `project` p
SET p.`status` = 'advanced'
WHERE p.`id` IN (
    SELECT rs.`project_id`
    FROM `review_score` rs
    WHERE rs.`total_score` >= 600
    GROUP BY rs.`project_id`
)
AND p.`status` = 'reviewed';

-- 方案2: 按比例入围（前40%）
-- 这个通过应用层实现更合适

-- ============================================
-- 5. 补充可以调整分组的项目
-- ============================================

-- 为入围项目设置初始面谈分组（但允许调整）
-- 已在前面的SQL中设置

-- 创建一些待分组的入围项目（status=advanced但group_type为NULL）
UPDATE `project` SET `group_type` = NULL, `group_code` = NULL
WHERE `id` IN (5, 8, 15) AND `status` = 'advanced';

-- ============================================
-- 6. 创建分组调整历史记录表（可选）
-- ============================================

-- 如果需要记录分组调整历史，可以创建此表
CREATE TABLE IF NOT EXISTS `project_group_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `old_group_type` varchar(50) DEFAULT NULL COMMENT '原分组类型',
  `old_group_code` varchar(20) DEFAULT NULL COMMENT '原分组编码',
  `new_group_type` varchar(50) DEFAULT NULL COMMENT '新分组类型',
  `new_group_code` varchar(20) DEFAULT NULL COMMENT '新分组编码',
  `operator_id` bigint DEFAULT NULL COMMENT '操作人ID',
  `change_reason` varchar(500) DEFAULT NULL COMMENT '调整原因',
  `change_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '调整时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目分组调整历史';

-- ============================================
-- 7. 查看数据分布（用于验证）
-- ============================================

-- 7.1 查看评分分布
SELECT
    '评分分布' AS '统计项';

SELECT
    CASE
        WHEN rs.total_score >= 600 THEN '高分段(≥600)'
        WHEN rs.total_score >= 550 THEN '中分段(550-599)'
        WHEN rs.total_score >= 500 THEN '低分段(500-549)'
        ELSE '较低分段(<500)'
    END AS '分数段',
    COUNT(*) AS '项目数',
    ROUND(AVG(rs.total_score), 2) AS '平均分',
    MIN(rs.total_score) AS '最低分',
    MAX(rs.total_score) AS '最高分'
FROM review_score rs
GROUP BY
    CASE
        WHEN rs.total_score >= 600 THEN '高分段(≥600)'
        WHEN rs.total_score >= 550 THEN '中分段(550-599)'
        WHEN rs.total_score >= 500 THEN '低分段(500-549)'
        ELSE '较低分段(<500)'
    END
ORDER BY MIN(rs.total_score) DESC;

-- 7.2 查看入围项目分布
SELECT
    '入围项目分析' AS '统计项';

SELECT
    p.status AS '项目状态',
    COALESCE(p.group_type, '未分组') AS '分组类型',
    COUNT(*) AS '项目数',
    GROUP_CONCAT(p.id ORDER BY p.id SEPARATOR ',') AS '项目ID列表'
FROM project p
WHERE p.competition_id = 1 AND p.status IN ('reviewed', 'advanced')
GROUP BY p.status, p.group_type
ORDER BY p.status, p.group_type;

-- 7.3 查看可调整分组的项目
SELECT
    '可调整分组的项目' AS '统计项';

SELECT
    p.id AS '项目ID',
    p.project_no AS '项目编号',
    LEFT(p.project_name, 30) AS '项目名称',
    p.status AS '状态',
    COALESCE(p.group_type, '未分组') AS '当前分组',
    COALESCE(p.group_code, '-') AS '当前组别',
    COALESCE(ROUND(AVG(rs.total_score), 2), 0) AS '平均分'
FROM project p
LEFT JOIN review_score rs ON p.id = rs.project_id
WHERE p.competition_id = 1
  AND p.status IN ('reviewed', 'advanced')
GROUP BY p.id, p.project_no, p.project_name, p.status, p.group_type, p.group_code
ORDER BY AVG(rs.total_score) DESC;

-- 7.4 查看入围比例
SELECT
    '入围比例分析' AS '统计项';

SELECT
    '总项目数' AS '指标',
    COUNT(*) AS '数值',
    '100%' AS '占比'
FROM project
WHERE competition_id = 1 AND status != 'draft'

UNION ALL

SELECT
    '已评审项目' AS '指标',
    COUNT(*) AS '数值',
    CONCAT(ROUND(COUNT(*) * 100.0 / (
        SELECT COUNT(*) FROM project
        WHERE competition_id = 1 AND status != 'draft'
    ), 2), '%') AS '占比'
FROM project
WHERE competition_id = 1 AND status = 'reviewed'

UNION ALL

SELECT
    '入围项目' AS '指标',
    COUNT(*) AS '数值',
    CONCAT(ROUND(COUNT(*) * 100.0 / (
        SELECT COUNT(*) FROM project
        WHERE competition_id = 1 AND status != 'draft'
    ), 2), '%') AS '占比'
FROM project
WHERE competition_id = 1 AND status = 'advanced'

UNION ALL

SELECT
    '淘汰项目' AS '指标',
    COUNT(*) AS '数值',
    CONCAT(ROUND(COUNT(*) * 100.0 / (
        SELECT COUNT(*) FROM project
        WHERE competition_id = 1 AND status != 'draft'
    ), 2), '%') AS '占比'
FROM project
WHERE competition_id = 1 AND status = 'eliminated';

-- 7.5 推荐入围名单（基于分数）
SELECT
    '推荐入围名单（按分数）' AS '统计项';

SELECT
    p.id AS '项目ID',
    p.project_no AS '项目编号',
    LEFT(p.project_name, 40) AS '项目名称',
    ROUND(AVG(rs.total_score), 2) AS '平均分',
    COUNT(rs.id) AS '评审次数',
    CASE
        WHEN AVG(rs.total_score) >= 620 THEN '强烈推荐'
        WHEN AVG(rs.total_score) >= 600 THEN '推荐'
        WHEN AVG(rs.total_score) >= 580 THEN '考虑'
        ELSE '不推荐'
    END AS '推荐等级'
FROM project p
INNER JOIN review_score rs ON p.id = rs.project_id
WHERE p.competition_id = 1
  AND p.status = 'reviewed'
GROUP BY p.id, p.project_no, p.project_name
HAVING AVG(rs.total_score) >= 550
ORDER BY AVG(rs.total_score) DESC;

-- ============================================
-- 8. 验证数据完整性
-- ============================================

SELECT '✅ 入围管理测试数据补充完成！' AS '结果';

SELECT
    '数据统计总览' AS '说明',
    '指标' AS '类别',
    '数值' AS '计数';

SELECT
    '总项目数' AS '说明',
    '' AS '类别',
    COUNT(*) AS '计数'
FROM project WHERE competition_id = 1

UNION ALL

SELECT
    '已评分项目数' AS '说明',
    '' AS '类别',
    COUNT(DISTINCT project_id) AS '计数'
FROM review_score

UNION ALL

SELECT
    '评分记录总数' AS '说明',
    '' AS '类别',
    COUNT(*) AS '计数'
FROM review_score

UNION ALL

SELECT
    '入围项目数' AS '说明',
    '' AS '类别',
    COUNT(*) AS '计数'
FROM project WHERE competition_id = 1 AND status = 'advanced'

UNION ALL

SELECT
    '待分组入围项目' AS '说明',
    '' AS '类别',
    COUNT(*) AS '计数'
FROM project WHERE competition_id = 1 AND status = 'advanced' AND group_type IS NULL;
