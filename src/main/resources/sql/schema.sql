-- 医疗品管竞赛系统数据库表结构

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `password` varchar(255) DEFAULT NULL COMMENT '密码',
  `name` varchar(100) DEFAULT NULL COMMENT '姓名',
  `title` varchar(100) DEFAULT NULL COMMENT '职称',
  `organization` varchar(200) DEFAULT NULL COMMENT '所属机构',
  `role` varchar(20) NOT NULL COMMENT '角色：participant-参赛者，expert-评审专家，organizer-组委会，admin-管理员',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 医疗机构表
CREATE TABLE `medical_institution` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '机构ID',
  `name` varchar(200) NOT NULL COMMENT '机构名称',
  `code` varchar(50) DEFAULT NULL COMMENT '机构编码',
  `type` varchar(50) DEFAULT NULL COMMENT '机构类型',
  `level` varchar(50) DEFAULT NULL COMMENT '机构级别',
  `address` varchar(500) DEFAULT NULL COMMENT '机构地址',
  `contact_person` varchar(100) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医疗机构表';

-- 竞赛表
CREATE TABLE `competition` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '竞赛ID',
  `name` varchar(200) NOT NULL COMMENT '竞赛名称',
  `description` text COMMENT '竞赛描述',
  `status` varchar(20) DEFAULT 'registration' COMMENT '竞赛状态',
  `registration_start_time` datetime DEFAULT NULL COMMENT '报名开始时间',
  `registration_end_time` datetime DEFAULT NULL COMMENT '报名结束时间',
  `review_start_time` datetime DEFAULT NULL COMMENT '书审开始时间',
  `review_end_time` datetime DEFAULT NULL COMMENT '书审结束时间',
  `interview_start_time` datetime DEFAULT NULL COMMENT '面谈开始时间',
  `interview_end_time` datetime DEFAULT NULL COMMENT '面谈结束时间',
  `final_start_time` datetime DEFAULT NULL COMMENT '决赛开始时间',
  `final_end_time` datetime DEFAULT NULL COMMENT '决赛结束时间',
  `organizer_id` bigint DEFAULT NULL COMMENT '组织者ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞赛表';

-- 竞赛分组配置表
CREATE TABLE `competition_group_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `competition_id` bigint NOT NULL COMMENT '竞赛ID',
  `group_type` varchar(50) NOT NULL COMMENT '组别类型：basic-基层组，comprehensive-综合组',
  `group_code` varchar(20) NOT NULL COMMENT '分组编码：A1,A2,B1,B2等',
  `group_name` varchar(100) NOT NULL COMMENT '分组名称',
  `max_participants` int DEFAULT NULL COMMENT '最大参赛数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_competition_id` (`competition_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞赛分组配置表';

-- 参赛项目表
CREATE TABLE `project` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `competition_id` bigint NOT NULL COMMENT '竞赛ID',
  `project_no` varchar(50) DEFAULT NULL COMMENT '项目编号',
  `project_name` varchar(200) NOT NULL COMMENT '项目名称',
  `institution_id` bigint NOT NULL COMMENT '参赛机构ID',
  `participant_id` bigint NOT NULL COMMENT '参赛者ID（项目负责人）',
  `group_type` varchar(50) DEFAULT NULL COMMENT '竞赛组别：basic-基层组，comprehensive-综合组',
  `group_code` varchar(20) DEFAULT NULL COMMENT '分组编码',
  `status` varchar(20) DEFAULT 'draft' COMMENT '项目状态：draft-草稿，submitted-已提交，reviewing-评审中，reviewed-已评审',
  `registration_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_competition_id` (`competition_id`),
  KEY `idx_participant_id` (`participant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参赛项目表';

-- 项目参与人员表
CREATE TABLE `project_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `name` varchar(100) NOT NULL COMMENT '姓名',
  `title` varchar(100) DEFAULT NULL COMMENT '职称',
  `department` varchar(200) DEFAULT NULL COMMENT '科室',
  `member_type` varchar(20) NOT NULL COMMENT '成员类型：participant-参与人员，tutor-辅导员',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目参与人员表';

-- 项目活动说明表
CREATE TABLE `project_activity` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `activity_theme` varchar(500) DEFAULT NULL COMMENT '活动主题',
  `keywords` varchar(500) DEFAULT NULL COMMENT '关键词',
  `main_type` varchar(100) DEFAULT NULL COMMENT '主体类型',
  `method_type` varchar(100) DEFAULT NULL COMMENT '运用手法',
  `improvement_type` varchar(100) DEFAULT NULL COMMENT '改善就医感受类型',
  `quality_theme` varchar(100) DEFAULT NULL COMMENT '医疗质量安全相关主题',
  `other_description` text COMMENT '其他说明',
  `avg_salary` decimal(10,2) DEFAULT NULL COMMENT '平均工作年薪',
  `avg_age` decimal(5,2) DEFAULT NULL COMMENT '平均年龄',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目活动说明表';

-- 项目摘要内容表
CREATE TABLE `project_summary` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `plan_content` text COMMENT '计划内容',
  `problem_analysis` text COMMENT '问题结构与对策措施探讨',
  `action_process` text COMMENT '对策行动过程',
  `success_performance` text COMMENT '成功表现',
  `discussion_summary` text COMMENT '讨论总结',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目摘要内容表';

-- 项目材料表
CREATE TABLE `project_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `material_type` varchar(50) NOT NULL COMMENT '材料类型：registration-报名表，report-成果汇报书，evidence-佐证材料',
  `file_name` varchar(200) NOT NULL COMMENT '文件名称',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小',
  `upload_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目材料表';

-- 评审任务表
CREATE TABLE `review_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `competition_id` bigint NOT NULL COMMENT '竞赛ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `expert_id` bigint NOT NULL COMMENT '评审专家ID',
  `review_type` varchar(20) NOT NULL COMMENT '评审类型：review-书审，interview-面谈',
  `status` varchar(20) DEFAULT 'pending' COMMENT '状态：pending-待评审，confirmed-已确认，completed-已完成',
  `assign_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '分配时间',
  `confirm_time` datetime DEFAULT NULL COMMENT '确认时间',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_expert_id` (`expert_id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审任务表';

-- 评审评分表
CREATE TABLE `review_score` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `task_id` bigint NOT NULL COMMENT '评审任务ID',
  `project_id` bigint NOT NULL COMMENT '项目ID',
  `expert_id` bigint NOT NULL COMMENT '评审专家ID',
  `plan_score` decimal(5,2) DEFAULT NULL COMMENT '计划得分',
  `problem_score` decimal(5,2) DEFAULT NULL COMMENT '问题结构与对策措施探讨得分',
  `action_score` decimal(5,2) DEFAULT NULL COMMENT '对策实施得分',
  `success_score` decimal(5,2) DEFAULT NULL COMMENT '成功表现得分',
  `review_score` decimal(5,2) DEFAULT NULL COMMENT '检讨得分',
  `operation_score` decimal(5,2) DEFAULT NULL COMMENT '整体运作得分',
  `material_score` decimal(5,2) DEFAULT NULL COMMENT '资料呈现得分',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '总分',
  `highlights` text COMMENT '亮点',
  `shortcomings` text COMMENT '不足之处',
  `review_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '评审时间',
  PRIMARY KEY (`id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_project_id` (`project_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评审评分表';

-- 系统配置表
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `config_type` varchar(50) DEFAULT NULL COMMENT '配置类型',
  `description` varchar(500) DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 数据字典表
CREATE TABLE `sys_dict` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `dict_type` varchar(100) NOT NULL COMMENT '字典类型',
  `dict_label` varchar(200) NOT NULL COMMENT '字典标签',
  `dict_value` varchar(200) NOT NULL COMMENT '字典值',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典表';