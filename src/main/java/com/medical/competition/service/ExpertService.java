package com.medical.competition.service;

import com.medical.competition.dto.ReviewScoreRequest;
import com.medical.competition.entity.ReviewScore;
import com.medical.competition.vo.ReviewTaskVO;

import java.util.List;

/**
 * 评审专家服务接口
 */
public interface ExpertService {

    /**
     * 获取我的评审任务（包含完整的项目和机构信息）
     */
    List<ReviewTaskVO> getMyTasks(String status);
    
    /**
     * 确认评审任务
     */
    void confirmTask(Long taskId);
    
    /**
     * 提交评审评分
     */
    void submitScore(Long taskId, ReviewScoreRequest request);
    
    /**
     * 获取评审详情
     */
    ReviewScore getReviewDetail(Long taskId);
    
    /**
     * 获取专家仪表板数据
     */
    Object getExpertDashboard();
    
    /**
     * 获取任务关联的项目详情
     */
    Object getTaskProjectDetail(Long taskId);
}