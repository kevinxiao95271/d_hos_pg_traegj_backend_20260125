-- 连接到数据库
USE d_hos_pinguan_traegj_20260125;

-- 清空现有数据（如果有的话）
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE review_score;
TRUNCATE TABLE review_task;
TRUNCATE TABLE project_member;
TRUNCATE TABLE project;
TRUNCATE TABLE competition_group_config;
TRUNCATE TABLE competition;
TRUNCATE TABLE sys_user;
TRUNCATE TABLE medical_institution;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入医疗机构数据
INSERT INTO `medical_institution` (`name`, `code`, `type`, `level`, `address`, `contact_person`, `contact_phone`) VALUES
('浙江大学医学院附属第二医院', 'ZJ_ZEH', '综合医院', '三甲', '杭州市上城区解放路88号', '张主任', '0571-87783777'),
('浙江省中医院', 'ZJ_TCM', '中医医院', '三甲', '杭州市西湖区邮电路54号', '李主任', '0571-87068001'),
('杭州市中医院', 'HZ_TCM', '中医医院', '三甲', '杭州市上城区体育场路453号', '王主任', '0571-85827888'),
('浙江大学医学院附属邵逸夫医院', 'ZJ_SYF', '综合医院', '三甲', '杭州市江干区庆春东路3号', '陈主任', '0571-86006000'),
('浙江省妇保医院', 'ZJ_FB', '专科医院', '三甲', '杭州市上城区学士路1号', '刘主任', '0571-87061501'),
('浙江省立同德医院', 'ZJ_TD', '综合医院', '三甲', '杭州市西湖区古翠路234号', '赵主任', '0571-89972114'),
('浙江医院', 'ZJ_YY', '综合医院', '三甲', '杭州市西湖区灵隐路12号', '孙主任', '0571-87987373'),
('浙江大学医学院附属第一医院', 'ZJ_YYH', '综合医院', '三甲', '杭州市上城区庆春路79号', '周主任', '0571-87236114'),
('浙江省人民医院', 'ZJ_RM', '综合医院', '三甲', '杭州市下城区上塘路158号', '吴主任', '0571-85893333'),
('杭州市第一人民医院', 'HZ_YY', '综合医院', '三甲', '杭州市上城区浣纱路261号', '郑主任', '0571-56005600'),
('浙江省儿童医院', 'ZJ_ET', '专科医院', '三甲', '杭州市下城区竹竿巷57号', '马主任', '0571-87061007'),
('浙江省中西医结合医院', 'ZJ_ZXYJH', '综合医院', '三甲', '杭州市红旗路208号', '胡主任', '0571-86613030'),
('宁波市第一医院', 'NB_YY', '综合医院', '三甲', '宁波市海曙区柳汀街59号', '林主任', '0574-87085588'),
('宁波市第二医院', 'NB_EY', '综合医院', '三甲', '宁波市西北街41号', '徐主任', '0574-83870999'),
('温州医科大学附属第二医院', 'WZ_EY', '综合医院', '三甲', '温州市鹿城区划龙桥路306号', '黄主任', '0577-88002222');

-- 插入用户数据（密码为123456的BCrypt加密）
INSERT INTO `sys_user` (`phone`, `password`, `name`, `title`, `organization`, `role`, `status`) VALUES
('13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '张医生', '主任医师', '浙江大学医学院附属第二医院', 'participant', 1),
('13800138002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '李医生', '副主任医师', '浙江省中医院', 'participant', 1),
('13800138003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '王医生', '主治医师', '杭州市中医院', 'participant', 1),
('13800138004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '陈医生', '主任医师', '浙江大学医学院附属邵逸夫医院', 'participant', 1),
('13800138005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '刘医生', '副主任医师', '浙江省妇保医院', 'participant', 1),
('13800138006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '赵医生', '主治医师', '浙江省立同德医院', 'participant', 1),
('13800138007', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '孙医生', '主任医师', '浙江医院', 'participant', 1),
('13800138008', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '周医生', '副主任医师', '浙江大学医学院附属第一医院', 'participant', 1),
('13800138009', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '吴医生', '主治医师', '浙江省人民医院', 'participant', 1),
('13800138010', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '郑医生', '主任医师', '杭州市第一人民医院', 'participant', 1),
('13800138011', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '马医生', '副主任医师', '浙江省儿童医院', 'participant', 1),
('13800138012', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '胡医生', '主治医师', '浙江省中西医结合医院', 'participant', 1),
('13800138013', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '林医生', '主任医师', '宁波市第一医院', 'participant', 1),
('13800138014', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '徐医生', '副主任医师', '宁波市第二医院', 'participant', 1),
('13800138015', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '黄医生', '主治医师', '温州医科大学附属第二医院', 'participant', 1),
('13900139001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '专家1', '教授', '浙江大学医学院', 'expert', 1),
('13900139002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '专家2', '主任医师', '浙江省卫健委', 'expert', 1),
('13900139003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '专家3', '教授', '浙江中医药大学', 'expert', 1),
('13900139004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '专家4', '主任医师', '浙江省医学会', 'expert', 1),
('13900139005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '专家5', '教授', '温州医科大学', 'expert', 1),
('18000180001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '组委会管理员', '主任', '浙江省医院协会', 'organizer', 1),
('19000190001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.', '系统管理员', '管理员', '系统', 'admin', 1);

-- 插入竞赛数据
INSERT INTO `competition` (`name`, `description`, `status`, `registration_start_time`, `registration_end_time`, `review_start_time`, `review_end_time`, `interview_start_time`, `interview_end_time`, `final_start_time`, `final_end_time`, `organizer_id`) VALUES
('2025年浙江省医疗品管竞赛', '提升医疗质量，改善患者体验，推动医疗服务持续改进', 'registration', '2025-01-01 00:00:00', '2025-03-31 23:59:59', '2025-04-01 00:00:00', '2025-04-30 23:59:59', '2025-05-01 00:00:00', '2025-05-31 23:59:59', '2025-06-01 00:00:00', '2025-06-30 23:59:59', 21),
('2025年浙江省护理品管竞赛', '提升护理质量，改善护理服务，推动护理持续改进', 'registration', '2025-02-01 00:00:00', '2025-04-30 23:59:59', '2025-05-01 00:00:00', '2025-05-31 23:59:59', '2025-06-01 00:00:00', '2025-06-30 23:59:59', '2025-07-01 00:00:00', '2025-07-31 23:59:59', 21);

-- 插入竞赛分组配置
INSERT INTO `competition_group_config` (`competition_id`, `group_type`, `group_code`, `group_name`, `max_projects`) VALUES
(1, 'basic', 'A1', '基层组A1', 50),
(1, 'basic', 'A2', '基层组A2', 50),
(1, 'basic', 'A3', '基层组A3', 50),
(1, 'comprehensive', 'B1', '综合组B1', 30),
(1, 'comprehensive', 'B2', '综合组B2', 30),
(1, 'comprehensive', 'B3', '综合组B3', 30);

-- 插入项目数据
INSERT INTO `project` (`competition_id`, `project_no`, `project_name`, `institution_id`, `participant_id`, `group_type`, `group_code`, `status`, `registration_time`) VALUES
(1, 'ZJ2025001', '品管圈在降低住院患者跌倒发生率中的应用', 1, 1, 'basic', 'A1', 'submitted', '2025-01-20 10:00:00'),
(1, 'ZJ2025002', '品管圈在提高护理文书书写质量中的应用', 2, 2, 'basic', 'A1', 'submitted', '2025-01-20 11:00:00'),
(1, 'ZJ2025003', '品管圈在提升病房环境管理质量中的应用', 3, 3, 'basic', 'A2', 'submitted', '2025-01-20 12:00:00'),
(1, 'ZJ2025004', '品管圈在降低医院感染率中的应用', 4, 4, 'basic', 'A2', 'reviewed', '2025-01-20 13:00:00'),
(1, 'ZJ2025005', '品管圈在提高儿科护理安全中的应用', 5, 5, 'basic', 'A3', 'advanced', '2025-01-20 14:00:00'),
(1, 'ZJ2025006', '基于品管圈的手术室感染控制质量改进项目', 6, 6, 'comprehensive', 'B1', 'submitted', '2025-01-20 15:00:00'),
(1, 'ZJ2025007', '运用PDCA循环提升门诊患者满意度', 7, 7, 'comprehensive', 'B1', 'reviewed', '2025-01-20 16:00:00'),
(1, 'ZJ2025008', '六西格玛管理在缩短急诊等待时间中的应用', 8, 8, 'comprehensive', 'B2', 'advanced', '2025-01-20 17:00:00'),
(1, 'ZJ2025009', '运用失效模式分析降低用药错误发生率', 9, 9, 'comprehensive', 'B2', 'submitted', '2025-01-20 18:00:00'),
(1, 'ZJ2025010', '循证护理在预防压疮发生中的应用研究', 10, 10, 'comprehensive', 'B3', 'reviewed', '2025-01-20 19:00:00'),
(1, 'ZJ2025011', '品管圈在提升手术安全管理中的应用', 11, 11, 'basic', 'A1', 'submitted', '2025-01-21 09:00:00'),
(1, 'ZJ2025012', '品管圈在改善患者满意度中的应用', 12, 12, 'basic', 'A2', 'submitted', '2025-01-21 10:00:00'),
(1, 'ZJ2025013', '品管圈在降低药物不良反应中的应用', 13, 13, 'basic', 'A3', 'reviewed', '2025-01-21 11:00:00'),
(1, 'ZJ2025014', '品管圈在提升急诊科服务质量中的应用', 14, 14, 'comprehensive', 'B1', 'submitted', '2025-01-21 12:00:00'),
(1, 'ZJ2025015', '品管圈在改善医患沟通质量中的应用', 15, 15, 'comprehensive', 'B2', 'advanced', '2025-01-21 13:00:00');

-- 插入项目成员数据
INSERT INTO `project_member` (`project_id`, `name`, `title`, `department`, `member_type`, `sort_order`) VALUES
(1, '张三', '主治医师', '内科', 'participant', 1),
(1, '李四', '护师', '内科', 'participant', 2),
(1, '王五', '主任医师', '医务科', 'tutor', 1),
(2, '赵六', '副主任医师', '外科', 'participant', 1),
(2, '钱七', '主管护师', '外科', 'participant', 2),
(2, '孙八', '主任医师', '医务科', 'tutor', 1),
(3, '周九', '主治医师', '儿科', 'participant', 1),
(3, '吴十', '护师', '儿科', 'participant', 2),
(3, '郑一', '副主任医师', '医务科', 'tutor', 1);

-- 插入评审任务数据
INSERT INTO `review_task` (`competition_id`, `project_id`, `expert_id`, `review_type`, `status`, `assign_time`, `confirm_time`, `complete_time`) VALUES
(1, 1, 16, 'review', 'completed', '2025-01-22 09:00:00', '2025-01-22 10:00:00', '2025-01-23 14:00:00'),
(1, 1, 17, 'review', 'completed', '2025-01-22 09:30:00', '2025-01-22 10:30:00', '2025-01-23 15:00:00'),
(1, 2, 16, 'review', 'pending', '2025-01-22 10:00:00', NULL, NULL),
(1, 2, 18, 'review', 'confirmed', '2025-01-22 10:30:00', '2025-01-22 11:30:00', NULL),
(1, 3, 17, 'review', 'pending', '2025-01-22 11:00:00', NULL, NULL),
(1, 4, 19, 'interview', 'pending', '2025-01-22 11:30:00', NULL, NULL),
(1, 5, 20, 'interview', 'confirmed', '2025-01-22 12:00:00', '2025-01-22 13:00:00', NULL),
(1, 6, 16, 'review', 'completed', '2025-01-22 12:30:00', '2025-01-22 13:30:00', '2025-01-23 16:00:00'),
(1, 7, 17, 'review', 'pending', '2025-01-22 13:00:00', NULL, NULL),
(1, 8, 18, 'interview', 'confirmed', '2025-01-22 13:30:00', '2025-01-22 14:30:00', NULL);

-- 插入评审评分数据
INSERT INTO `review_score` (`task_id`, `project_id`, `expert_id`, `plan_score`, `problem_score`, `action_score`, `success_score`, `review_score`, `operation_score`, `material_score`, `total_score`, `highlights`, `shortcomings`, `review_time`) VALUES
(1, 1, 16, 85.0, 88.0, 82.0, 90.0, 87.0, 85.0, 83.0, 600.0, '项目设计合理，实施效果显著，数据分析充分，改进措施得当', '部分细节描述不够详细，建议加强过程管控和数据收集', '2025-01-23 14:00:00'),
(2, 1, 17, 88.0, 85.0, 86.0, 92.0, 89.0, 87.0, 85.0, 612.0, '项目创新性强，团队协作良好，成果显著', '数据统计方法可以进一步优化', '2025-01-23 15:00:00'),
(8, 6, 16, 90.0, 87.0, 89.0, 93.0, 91.0, 88.0, 87.0, 625.0, '项目具有很强的实用性和推广价值，效果明显', '建议增加长期跟踪数据', '2025-01-23 16:00:00');

-- 查看插入的数据
SELECT '医疗机构数据' as table_name, COUNT(*) as count FROM medical_institution
UNION ALL
SELECT '用户数据', COUNT(*) FROM sys_user
UNION ALL
SELECT '竞赛数据', COUNT(*) FROM competition
UNION ALL
SELECT '项目数据', COUNT(*) FROM project
UNION ALL
SELECT '评审任务数据', COUNT(*) FROM review_task
UNION ALL
SELECT '评审评分数据', COUNT(*) FROM review_score;