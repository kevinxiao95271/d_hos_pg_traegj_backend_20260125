package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.competition.dto.ReviewTaskAssignRequest;
import com.medical.competition.entity.*;
import com.medical.competition.mapper.*;
import com.medical.competition.service.AdminService;
import com.medical.competition.vo.AdvancementCandidateVO;
import com.medical.competition.vo.ReviewTaskVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final ProjectMapper projectMapper;
    private final ReviewTaskMapper reviewTaskMapper;
    private final CompetitionMapper competitionMapper;
    private final ReviewScoreMapper reviewScoreMapper;
    private final SysUserMapper sysUserMapper;
    private final MedicalInstitutionMapper medicalInstitutionMapper;
    private final SysConfigMapper sysConfigMapper;

    @Override
    public List<Project> getProjects(Long competitionId, String groupType, String groupCode, String institutionName, String projectName) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getCompetitionId, competitionId);
        
        if (StringUtils.hasText(groupType)) {
            wrapper.eq(Project::getGroupType, groupType);
        }
        if (StringUtils.hasText(groupCode)) {
            wrapper.eq(Project::getGroupCode, groupCode);
        }
        if (StringUtils.hasText(projectName)) {
            wrapper.like(Project::getProjectName, projectName);
        }
        
        wrapper.orderByDesc(Project::getRegistrationTime);
        return projectMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional
    public void updateProjectGroup(Long projectId, String groupType, String groupCode) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        project.setGroupType(groupType);
        project.setGroupCode(groupCode);
        projectMapper.updateById(project);
    }
    
    @Override
    @Transactional
    public void assignReviewTask(ReviewTaskAssignRequest request) {
        ReviewTask task = new ReviewTask();
        task.setCompetitionId(request.getCompetitionId());
        task.setProjectId(request.getProjectId());
        task.setExpertId(request.getExpertId());
        task.setReviewType(request.getReviewType());
        task.setStatus("pending");
        task.setAssignTime(LocalDateTime.now());
        
        reviewTaskMapper.insert(task);
    }
    
    @Override
    public List<ReviewTaskVO> getReviewTasks(Long competitionId, String reviewType, String status) {
        // 1. 查询评审任务
        LambdaQueryWrapper<ReviewTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReviewTask::getCompetitionId, competitionId);

        if (StringUtils.hasText(reviewType)) {
            wrapper.eq(ReviewTask::getReviewType, reviewType);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(ReviewTask::getStatus, status);
        }

        wrapper.orderByDesc(ReviewTask::getAssignTime);
        List<ReviewTask> tasks = reviewTaskMapper.selectList(wrapper);

        // 2. 转换为VO并填充关联信息
        return tasks.stream().map(task -> {
            ReviewTaskVO vo = new ReviewTaskVO();

            // 复制基本信息
            vo.setId(task.getId());
            vo.setCompetitionId(task.getCompetitionId());
            vo.setProjectId(task.getProjectId());
            vo.setExpertId(task.getExpertId());
            vo.setReviewType(task.getReviewType());
            vo.setStatus(task.getStatus());
            vo.setAssignTime(task.getAssignTime());
            vo.setConfirmTime(task.getConfirmTime());
            vo.setCompleteTime(task.getCompleteTime());

            // 3. 查询并填充专家信息
            SysUser expert = sysUserMapper.selectById(task.getExpertId());
            if (expert != null) {
                vo.setExpertName(expert.getName());
                vo.setExpertTitle(expert.getTitle());
                vo.setExpertOrganization(expert.getOrganization());
            }

            // 4. 查询并填充项目信息
            Project project = projectMapper.selectById(task.getProjectId());
            if (project != null) {
                vo.setProjectNo(project.getProjectNo());
                vo.setProjectName(project.getProjectName());
                vo.setInstitutionId(project.getInstitutionId());
                vo.setParticipantId(project.getParticipantId());
                vo.setGroupType(project.getGroupType());
                vo.setGroupCode(project.getGroupCode());
                vo.setProjectStatus(project.getStatus());

                // 5. 查询并填充医疗机构信息
                if (project.getInstitutionId() != null) {
                    MedicalInstitution institution = medicalInstitutionMapper.selectById(project.getInstitutionId());
                    if (institution != null) {
                        vo.setInstitutionName(institution.getName());
                    }
                }

                // 6. 查询并填充参赛者信息
                if (project.getParticipantId() != null) {
                    SysUser participant = sysUserMapper.selectById(project.getParticipantId());
                    if (participant != null) {
                        vo.setParticipantName(participant.getName());
                    }
                }
            }

            // 7. 查询评分信息
            LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
            scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
            ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);
            if (score != null) {
                vo.setHasScore(true);
                vo.setTotalScore(score.getTotalScore() != null ? score.getTotalScore().doubleValue() : null);

                // 设置细分分值
                vo.setPlanScore(score.getPlanScore() != null ? score.getPlanScore().doubleValue() : null);
                vo.setProblemScore(score.getProblemScore() != null ? score.getProblemScore().doubleValue() : null);
                vo.setActionScore(score.getActionScore() != null ? score.getActionScore().doubleValue() : null);
                vo.setSuccessScore(score.getSuccessScore() != null ? score.getSuccessScore().doubleValue() : null);
                vo.setReviewScore(score.getReviewScore() != null ? score.getReviewScore().doubleValue() : null);
                vo.setOperationScore(score.getOperationScore() != null ? score.getOperationScore().doubleValue() : null);
                vo.setMaterialScore(score.getMaterialScore() != null ? score.getMaterialScore().doubleValue() : null);

                // 设置文字评价
                vo.setHighlights(score.getHighlights());
                vo.setShortcomings(score.getShortcomings());
                vo.setReviewTime(score.getReviewTime());
            } else {
                vo.setHasScore(false);
            }

            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void rejectProject(Long projectId, String reason) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        project.setStatus("rejected");
        projectMapper.updateById(project);
        
        // TODO: 发送驳回通知
    }
    
    @Override
    @Transactional
    public void rejectReview(Long taskId, String reason) {
        ReviewTask task = reviewTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("评审任务不存在");
        }
        
        task.setStatus("rejected");
        reviewTaskMapper.updateById(task);
        
        // TODO: 发送驳回通知
    }

    @Override
    public Object getAdvancementCandidates(Long competitionId) {
        // 1. 查询竞赛下所有书审阶段的项目（submitted或reviewed状态）
        LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
        projectWrapper.eq(Project::getCompetitionId, competitionId)
                .in(Project::getStatus, Arrays.asList("submitted", "reviewed"))
                .orderBy(true, false, Project::getGroupType, Project::getGroupCode);
        List<Project> projects = projectMapper.selectList(projectWrapper);

        // 2. 对每个项目查询评审情况并计算平均分
        List<AdvancementCandidateVO> candidates = projects.stream()
                .map(project -> {
                    AdvancementCandidateVO vo = new AdvancementCandidateVO();
                    vo.setProjectId(project.getId());
                    vo.setProjectNo(project.getProjectNo());
                    vo.setProjectName(project.getProjectName());
                    vo.setGroupType(project.getGroupType());
                    vo.setGroupCode(project.getGroupCode());
                    vo.setStatus(project.getStatus());

                    // 查询医疗机构名称
                    if (project.getInstitutionId() != null) {
                        MedicalInstitution institution = medicalInstitutionMapper.selectById(project.getInstitutionId());
                        if (institution != null) {
                            vo.setInstitutionName(institution.getName());
                        }
                    }

                    // 查询参赛者姓名
                    if (project.getParticipantId() != null) {
                        SysUser participant = sysUserMapper.selectById(project.getParticipantId());
                        if (participant != null) {
                            vo.setParticipantName(participant.getName());
                        }
                    }

                    // 查询该项目的所有书审任务
                    LambdaQueryWrapper<ReviewTask> taskWrapper = new LambdaQueryWrapper<>();
                    taskWrapper.eq(ReviewTask::getProjectId, project.getId())
                            .eq(ReviewTask::getReviewType, "review");
                    List<ReviewTask> tasks = reviewTaskMapper.selectList(taskWrapper);

                    vo.setTotalReviewCount(tasks.size());

                    // 查找项目的评分（通常每个项目只有一个评委实际打分）
                    // 如果有多个评分记录，取最新的一个
                    int completedCount = 0;
                    ReviewScore projectScore = null;

                    for (ReviewTask task : tasks) {
                        if ("completed".equals(task.getStatus())) {
                            completedCount++;
                            // 查询评分
                            LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
                            scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
                            ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);

                            if (score != null && score.getTotalScore() != null) {
                                // 如果是第一个评分，或者这个评分更新时间更晚，则使用这个评分
                                if (projectScore == null ||
                                    (score.getReviewTime() != null && projectScore.getReviewTime() != null &&
                                     score.getReviewTime().isAfter(projectScore.getReviewTime()))) {
                                    projectScore = score;
                                }
                            }
                        }
                    }

                    vo.setCompletedReviewCount(completedCount);
                    vo.setReviewCompleted(completedCount == vo.getTotalReviewCount() && vo.getTotalReviewCount() > 0);

                    // 设置项目得分（单一分数，不是平均分）
                    if (projectScore != null && projectScore.getTotalScore() != null) {
                        vo.setAverageScore(projectScore.getTotalScore().doubleValue());
                    }

                    return vo;
                })
                // 3. 只保留有评分的项目（有实际打分数据的项目）
                .filter(vo -> vo.getAverageScore() != null)
                .collect(Collectors.toList());

        // 4. 读取入围分数阈值（百分制）
        Double thresholdScore = 80.0; // 默认值
        try {
            LambdaQueryWrapper<SysConfig> configWrapper = new LambdaQueryWrapper<>();
            configWrapper.eq(SysConfig::getConfigKey, "advancement_score_threshold");
            SysConfig config = sysConfigMapper.selectOne(configWrapper);
            if (config != null && StringUtils.hasText(config.getConfigValue())) {
                thresholdScore = Double.parseDouble(config.getConfigValue());
            }
        } catch (Exception e) {
            // 使用默认值
        }

        // 5. 判定每个项目是否达标（得分 / 7 >= 阈值）
        Double finalThreshold = thresholdScore;
        candidates.forEach(vo -> {
            if (vo.getAverageScore() != null) {
                double percentScore = vo.getAverageScore() / 7.0; // 转换为百分制
                vo.setQualified(percentScore >= finalThreshold);
            } else {
                vo.setQualified(false);
            }
        });

        // 6. 统计达标和未达标项目数
        long qualifiedCount = candidates.stream().filter(AdvancementCandidateVO::getQualified).count();
        long unqualifiedCount = candidates.size() - qualifiedCount;

        // 7. 按分组分组，并在每组内按得分降序排序
        Map<String, List<AdvancementCandidateVO>> groupedCandidates = candidates.stream()
                .collect(Collectors.groupingBy(
                        vo -> vo.getGroupType() + "-" + vo.getGroupCode(),
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparing(AdvancementCandidateVO::getAverageScore).reversed())
                                        .collect(Collectors.toList())
                        )
                ));

        // 8. 构造返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("thresholdScore", thresholdScore * 7); // 返回700分制的阈值
        result.put("thresholdPercentScore", thresholdScore); // 返回百分制阈值
        result.put("totalCount", candidates.size());
        result.put("qualifiedCount", qualifiedCount);
        result.put("unqualifiedCount", unqualifiedCount);
        result.put("groupedCandidates", groupedCandidates);
        result.put("allCandidates", candidates.stream()
                .sorted(Comparator.comparing(AdvancementCandidateVO::getAverageScore).reversed())
                .collect(Collectors.toList()));

        return result;
    }

    @Override
    @Transactional
    public void publishAdvancement(Long competitionId) {
        // 1. 读取入围分数阈值
        Double thresholdScore = 80.0; // 默认值（百分制）
        try {
            LambdaQueryWrapper<SysConfig> configWrapper = new LambdaQueryWrapper<>();
            configWrapper.eq(SysConfig::getConfigKey, "advancement_score_threshold");
            SysConfig config = sysConfigMapper.selectOne(configWrapper);
            if (config != null && StringUtils.hasText(config.getConfigValue())) {
                thresholdScore = Double.parseDouble(config.getConfigValue());
            }
        } catch (Exception e) {
            // 使用默认值
        }

        // 2. 查询所有书审阶段的项目
        LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
        projectWrapper.eq(Project::getCompetitionId, competitionId)
                .in(Project::getStatus, Arrays.asList("submitted", "reviewed"));
        List<Project> projects = projectMapper.selectList(projectWrapper);

        int advancedCount = 0;
        int eliminatedCount = 0;

        // 3. 对每个项目查找评分并判定入围
        for (Project project : projects) {
            // 查询该项目的所有已完成的书审任务
            LambdaQueryWrapper<ReviewTask> taskWrapper = new LambdaQueryWrapper<>();
            taskWrapper.eq(ReviewTask::getProjectId, project.getId())
                    .eq(ReviewTask::getReviewType, "review")
                    .eq(ReviewTask::getStatus, "completed");
            List<ReviewTask> tasks = reviewTaskMapper.selectList(taskWrapper);

            // 查找项目的评分（通常每个项目只有一个评委实际打分）
            // 如果有多个评分记录，取最新的一个
            ReviewScore projectScore = null;
            for (ReviewTask task : tasks) {
                LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
                scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
                ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);

                if (score != null && score.getTotalScore() != null) {
                    // 如果是第一个评分，或者这个评分更新时间更晚，则使用这个评分
                    if (projectScore == null ||
                        (score.getReviewTime() != null && projectScore.getReviewTime() != null &&
                         score.getReviewTime().isAfter(projectScore.getReviewTime()))) {
                        projectScore = score;
                    }
                }
            }

            // 如果没有评分，跳过该项目
            if (projectScore == null || projectScore.getTotalScore() == null) {
                continue;
            }

            // 获取项目得分（700分制）
            double totalScore = projectScore.getTotalScore().doubleValue();

            // 转换为百分制
            double percentScore = totalScore / 7.0;

            // 判定入围
            if (percentScore >= thresholdScore) {
                project.setStatus("advanced");
                advancedCount++;
            } else {
                project.setStatus("eliminated");
                eliminatedCount++;
            }

            projectMapper.updateById(project);
        }

        System.out.println(String.format("入围名单发布完成: 竞赛ID=%d, 入围=%d, 淘汰=%d, 阈值=%.1f分(百分制)",
                competitionId, advancedCount, eliminatedCount, thresholdScore));

        // TODO: 发送入围通知
    }
    
    @Override
    public List<Project> getAdvancementList(Long competitionId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getCompetitionId, competitionId)
                .eq(Project::getStatus, "advanced")
                .orderByDesc(Project::getRegistrationTime);
        
        return projectMapper.selectList(wrapper);
    }
    
    @Override
    @Transactional
    public void adjustAdvancement(Long competitionId, Long projectId, Boolean isAdvanced) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        project.setStatus(isAdvanced ? "advanced" : "eliminated");
        projectMapper.updateById(project);
    }
    
    @Override
    public Object getDashboardData() {
        // 统计管理员仪表板数据
        LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
        List<Project> allProjects = projectMapper.selectList(projectWrapper);
        
        LambdaQueryWrapper<ReviewTask> taskWrapper = new LambdaQueryWrapper<>();
        List<ReviewTask> allTasks = reviewTaskMapper.selectList(taskWrapper);
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalProjects", allProjects.size());
        dashboard.put("totalTasks", allTasks.size());
        dashboard.put("pendingTasks", allTasks.stream().filter(task -> "pending".equals(task.getStatus())).count());
        dashboard.put("completedTasks", allTasks.stream().filter(task -> "completed".equals(task.getStatus())).count());
        
        return dashboard;
    }
    
    @Override
    public Object getCompetitionStatistics(Long competitionId) {
        // 获取竞赛统计数据
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getCompetitionId, competitionId);
        List<Project> projects = projectMapper.selectList(wrapper);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalProjects", projects.size());
        statistics.put("draftProjects", projects.stream().filter(p -> "draft".equals(p.getStatus())).count());
        statistics.put("submittedProjects", projects.stream().filter(p -> "submitted".equals(p.getStatus())).count());
        statistics.put("advancedProjects", projects.stream().filter(p -> "advanced".equals(p.getStatus())).count());

        return statistics;
    }

    @Override
    @Transactional
    public void updateProjectAward(Long projectId, String award) {
        // 1. 校验项目是否存在
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }

        // 2. 校验奖项是否合法
        List<String> validAwards = Arrays.asList("first", "second", "third", "excellence");
        if (!validAwards.contains(award)) {
            throw new RuntimeException("无效的奖项类型，可选值：first, second, third, excellence");
        }

        // 3. 更新奖项
        project.setAward(award);
        projectMapper.updateById(project);
    }

    @Override
    @Transactional
    public void publishFinalResults(Long competitionId) {
        // 1. 校验竞赛是否存在
        Competition competition = competitionMapper.selectById(competitionId);
        if (competition == null) {
            throw new RuntimeException("竞赛不存在");
        }

        // 2. 获取所有决赛项目
        LambdaQueryWrapper<Project> finalWrapper = new LambdaQueryWrapper<>();
        finalWrapper.eq(Project::getCompetitionId, competitionId);
        finalWrapper.eq(Project::getGroupType, "final");
        List<Project> finalProjects = projectMapper.selectList(finalWrapper);

        if (finalProjects.isEmpty()) {
            throw new RuntimeException("该竞赛暂无决赛项目");
        }

        // 3. 校验是否所有决赛项目都已设置奖项
        long unsetAwardCount = finalProjects.stream()
                .filter(p -> !StringUtils.hasText(p.getAward()))
                .count();

        if (unsetAwardCount > 0) {
            throw new RuntimeException("还有 " + unsetAwardCount + " 个决赛项目未设置奖项，请先完成奖项设置");
        }

        // 4. 更新竞赛状态为已完成
        competition.setStatus("completed");
        competitionMapper.updateById(competition);

        // 5. TODO: 发送获奖通知给参赛者（如果实现了通知功能）
        // notificationService.sendAwardNotifications(competitionId);
    }

    @Override
    public Object getInterviewStatistics(Long competitionId) {
        // 1. 获取面谈评审任务
        LambdaQueryWrapper<ReviewTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(ReviewTask::getCompetitionId, competitionId);
        taskWrapper.eq(ReviewTask::getReviewType, "interview");
        List<ReviewTask> interviewTasks = reviewTaskMapper.selectList(taskWrapper);

        // 2. 统计各状态数量
        long totalTasks = interviewTasks.size();
        long completedTasks = interviewTasks.stream()
                .filter(task -> "completed".equals(task.getStatus()))
                .count();
        long pendingTasks = interviewTasks.stream()
                .filter(task -> "pending".equals(task.getStatus()))
                .count();
        long confirmedTasks = interviewTasks.stream()
                .filter(task -> "confirmed".equals(task.getStatus()))
                .count();

        // 3. 计算平均分（只统计已完成的）
        Double averageScore = null;
        if (completedTasks > 0) {
            LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
            scoreWrapper.in(ReviewScore::getTaskId,
                    interviewTasks.stream()
                            .filter(task -> "completed".equals(task.getStatus()))
                            .map(ReviewTask::getId)
                            .toArray());
            List<ReviewScore> scores = reviewScoreMapper.selectList(scoreWrapper);

            if (!scores.isEmpty()) {
                double totalScore = scores.stream()
                        .filter(s -> s.getTotalScore() != null)
                        .mapToDouble(s -> s.getTotalScore().doubleValue())
                        .sum();
                averageScore = totalScore / scores.size();
            }
        }

        // 4. 统计有面谈任务的项目数
        long interviewProjects = interviewTasks.stream()
                .map(ReviewTask::getProjectId)
                .distinct()
                .count();

        // 5. 组装返回数据
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalInterviewTasks", totalTasks);
        statistics.put("completedInterviews", completedTasks);
        statistics.put("pendingInterviews", pendingTasks);
        statistics.put("confirmedInterviews", confirmedTasks);
        statistics.put("averageScore", averageScore);
        statistics.put("interviewProjects", interviewProjects);

        return statistics;
    }
}