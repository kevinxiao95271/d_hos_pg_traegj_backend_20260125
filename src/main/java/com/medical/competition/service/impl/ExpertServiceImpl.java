package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.competition.dto.ReviewScoreRequest;
import com.medical.competition.entity.*;
import com.medical.competition.mapper.*;
import com.medical.competition.service.ExpertService;
import com.medical.competition.vo.ReviewTaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评审专家服务实现
 */
@Service
@RequiredArgsConstructor
public class ExpertServiceImpl implements ExpertService {

    private final ReviewTaskMapper reviewTaskMapper;
    private final ReviewScoreMapper reviewScoreMapper;
    private final ProjectMapper projectMapper;
    private final MedicalInstitutionMapper institutionMapper;
    private final SysUserMapper userMapper;

    @Override
    public List<ReviewTaskVO> getMyTasks(String status) {
        // 从SecurityContext获取当前用户ID（专家ID）
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long expertId = Long.parseLong(userIdStr);

        // 查询任务列表
        LambdaQueryWrapper<ReviewTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReviewTask::getExpertId, expertId);

        if (StringUtils.hasText(status)) {
            wrapper.eq(ReviewTask::getStatus, status);
        }

        wrapper.orderByDesc(ReviewTask::getAssignTime);
        List<ReviewTask> tasks = reviewTaskMapper.selectList(wrapper);

        // 转换为VO，包含完整信息
        List<ReviewTaskVO> voList = new ArrayList<>();
        for (ReviewTask task : tasks) {
            ReviewTaskVO vo = convertToVO(task);
            voList.add(vo);
        }

        return voList;
    }

    /**
     * 将ReviewTask转换为ReviewTaskVO，包含关联的项目和机构信息
     */
    private ReviewTaskVO convertToVO(ReviewTask task) {
        ReviewTaskVO vo = new ReviewTaskVO();

        // 复制基本字段
        vo.setId(task.getId());
        vo.setCompetitionId(task.getCompetitionId());
        vo.setProjectId(task.getProjectId());
        vo.setExpertId(task.getExpertId());
        vo.setReviewType(task.getReviewType());
        vo.setStatus(task.getStatus());
        vo.setAssignTime(task.getAssignTime());
        vo.setConfirmTime(task.getConfirmTime());
        vo.setCompleteTime(task.getCompleteTime());

        // 查询项目信息
        Project project = projectMapper.selectById(task.getProjectId());
        if (project != null) {
            vo.setProjectNo(project.getProjectNo());
            vo.setProjectName(project.getProjectName());
            vo.setInstitutionId(project.getInstitutionId());
            vo.setParticipantId(project.getParticipantId());
            vo.setGroupType(project.getGroupType());
            vo.setGroupCode(project.getGroupCode());
            vo.setProjectStatus(project.getStatus());

            // 查询医疗机构信息
            if (project.getInstitutionId() != null) {
                MedicalInstitution institution = institutionMapper.selectById(project.getInstitutionId());
                if (institution != null) {
                    vo.setInstitutionName(institution.getName());
                }
            }

            // 查询参赛者信息
            if (project.getParticipantId() != null) {
                SysUser participant = userMapper.selectById(project.getParticipantId());
                if (participant != null) {
                    vo.setParticipantName(participant.getName());
                }
            }
        }

        // 查询是否已评分
        LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
        scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
        ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);
        vo.setHasScore(score != null);
        if (score != null) {
            vo.setTotalScore(score.getTotalScore() != null ? score.getTotalScore().doubleValue() : null);
        }

        return vo;
    }
    
    @Override
    @Transactional
    public void confirmTask(Long taskId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("评审任务不存在");
        }
        
        task.setStatus("confirmed");
        task.setConfirmTime(LocalDateTime.now());
        reviewTaskMapper.updateById(task);
    }
    
    @Override
    @Transactional
    public void submitScore(Long taskId, ReviewScoreRequest request) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("评审任务不存在");
        }
        
        // 计算总分
        BigDecimal totalScore = request.getPlanScore()
                .add(request.getProblemScore())
                .add(request.getActionScore())
                .add(request.getSuccessScore())
                .add(request.getReviewScore())
                .add(request.getOperationScore())
                .add(request.getMaterialScore());
        
        // 保存评分
        ReviewScore score = new ReviewScore();
        score.setTaskId(taskId);
        score.setProjectId(task.getProjectId());
        score.setExpertId(task.getExpertId());
        score.setPlanScore(request.getPlanScore());
        score.setProblemScore(request.getProblemScore());
        score.setActionScore(request.getActionScore());
        score.setSuccessScore(request.getSuccessScore());
        score.setReviewScore(request.getReviewScore());
        score.setOperationScore(request.getOperationScore());
        score.setMaterialScore(request.getMaterialScore());
        score.setTotalScore(totalScore);
        score.setHighlights(request.getHighlights());
        score.setShortcomings(request.getShortcomings());
        score.setReviewTime(LocalDateTime.now());
        
        reviewScoreMapper.insert(score);
        
        // 更新任务状态
        task.setStatus("completed");
        task.setCompleteTime(LocalDateTime.now());
        reviewTaskMapper.updateById(task);
    }
    
    @Override
    public ReviewScore getReviewDetail(Long taskId) {
        LambdaQueryWrapper<ReviewScore> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReviewScore::getTaskId, taskId);
        return reviewScoreMapper.selectOne(wrapper);
    }
    
    @Override
    public Object getExpertDashboard() {
        // 从SecurityContext获取当前用户ID（专家ID）
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long expertId = Long.parseLong(userIdStr);
        
        // 统计专家的任务数据
        LambdaQueryWrapper<ReviewTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReviewTask::getExpertId, expertId);
        
        List<ReviewTask> allTasks = reviewTaskMapper.selectList(wrapper);
        long pendingCount = allTasks.stream().filter(task -> "pending".equals(task.getStatus())).count();
        long completedCount = allTasks.stream().filter(task -> "completed".equals(task.getStatus())).count();
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalTasks", allTasks.size());
        dashboard.put("pendingTasks", pendingCount);
        dashboard.put("completedTasks", completedCount);
        dashboard.put("recentTasks", allTasks.stream().limit(5).collect(Collectors.toList()));
        
        return dashboard;
    }
    
    @Override
    public Object getTaskProjectDetail(Long taskId) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("评审任务不存在");
        }
        
        // 这里应该获取项目的详细信息，包括项目成员等
        // 暂时返回基本的任务信息
        Map<String, Object> result = new HashMap<>();
        result.put("task", task);
        result.put("projectId", task.getProjectId());
        
        return result;
    }
}