package com.medical.competition.service;

import com.medical.competition.dto.ReviewTaskAssignRequest;
import com.medical.competition.entity.Project;
import com.medical.competition.vo.ReviewTaskVO;

import java.util.List;

/**
 * 管理员服务接口
 */
public interface AdminService {
    
    /**
     * 获取项目列表
     */
    List<Project> getProjects(Long competitionId, String groupType, String groupCode, String institutionName, String projectName);
    
    /**
     * 更新项目分组
     */
    void updateProjectGroup(Long projectId, String groupType, String groupCode);
    
    /**
     * 分配评审任务
     */
    void assignReviewTask(ReviewTaskAssignRequest request);
    
    /**
     * 获取评审任务列表（包含专家和项目详细信息）
     */
    List<ReviewTaskVO> getReviewTasks(Long competitionId, String reviewType, String status);
    
    /**
     * 驳回项目
     */
    void rejectProject(Long projectId, String reason);
    
    /**
     * 驳回评审
     */
    void rejectReview(Long taskId, String reason);
    
    /**
     * 获取入围候选项目列表（已完成评分的项目，用于入围管理）
     */
    Object getAdvancementCandidates(Long competitionId);

    /**
     * 公布入围名单
     */
    void publishAdvancement(Long competitionId);

    /**
     * 获取入围名单（已入围的项目）
     */
    List<Project> getAdvancementList(Long competitionId);
    
    /**
     * 调整入围名单
     */
    void adjustAdvancement(Long competitionId, Long projectId, Boolean isAdvanced);
    
    /**
     * 获取管理员仪表板数据
     */
    Object getDashboardData();
    
    /**
     * 获取竞赛统计数据
     */
    Object getCompetitionStatistics(Long competitionId);

    /**
     * 设置项目奖项
     */
    void updateProjectAward(Long projectId, String award);

    /**
     * 发布最终结果
     */
    void publishFinalResults(Long competitionId);

    /**
     * 获取面谈统计数据
     */
    Object getInterviewStatistics(Long competitionId);
}