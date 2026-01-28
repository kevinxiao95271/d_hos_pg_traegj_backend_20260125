package com.medical.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medical.competition.dto.ProjectRegistrationRequest;
import com.medical.competition.entity.Project;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {
    
    /**
     * 项目报名
     */
    Project registerProject(ProjectRegistrationRequest request);
    
    /**
     * 获取用户的项目
     */
    Project getUserProject(Long userId, Long competitionId);
    
    /**
     * 获取项目详情（包含成员信息）
     */
    Project getProjectDetail(Long projectId);
    
    /**
     * 获取用户所有项目
     */
    List<Project> getUserProjects(Long userId);
    
    /**
     * 更新项目信息
     */
    Project updateProject(Long projectId, ProjectRegistrationRequest request);
}