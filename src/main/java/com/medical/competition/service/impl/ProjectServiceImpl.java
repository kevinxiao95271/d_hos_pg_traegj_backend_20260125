package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medical.competition.dto.ProjectRegistrationRequest;
import com.medical.competition.entity.Project;
import com.medical.competition.entity.ProjectMember;
import com.medical.competition.mapper.ProjectMapper;
import com.medical.competition.mapper.ProjectMemberMapper;
import com.medical.competition.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目服务实现
 */
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {
    
    private final ProjectMemberMapper projectMemberMapper;
    
    @Override
    @Transactional
    public Project registerProject(ProjectRegistrationRequest request) {
        // 创建项目
        Project project = new Project();
        project.setCompetitionId(request.getCompetitionId());
        project.setProjectName(request.getProjectName());
        
        // 从SecurityContext获取当前用户ID
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        project.setParticipantId(userId);
        
        // TODO: 从用户信息获取机构ID，暂时使用默认值
        project.setInstitutionId(1L);
        project.setStatus("draft");
        project.setRegistrationTime(LocalDateTime.now());
        
        save(project);
        
        // 保存参与人员
        if (request.getParticipants() != null) {
            for (int i = 0; i < request.getParticipants().size(); i++) {
                ProjectRegistrationRequest.ProjectMemberDto memberDto = request.getParticipants().get(i);
                ProjectMember member = new ProjectMember();
                member.setProjectId(project.getId());
                member.setName(memberDto.getName());
                member.setTitle(memberDto.getTitle());
                member.setDepartment(memberDto.getDepartment());
                member.setMemberType("participant");
                member.setSortOrder(i + 1);
                projectMemberMapper.insert(member);
            }
        }
        
        // 保存辅导员
        if (request.getTutors() != null) {
            for (int i = 0; i < request.getTutors().size(); i++) {
                ProjectRegistrationRequest.ProjectMemberDto tutorDto = request.getTutors().get(i);
                ProjectMember tutor = new ProjectMember();
                tutor.setProjectId(project.getId());
                tutor.setName(tutorDto.getName());
                tutor.setTitle(tutorDto.getTitle());
                tutor.setDepartment(tutorDto.getDepartment());
                tutor.setMemberType("tutor");
                tutor.setSortOrder(i + 1);
                projectMemberMapper.insert(tutor);
            }
        }
        
        return project;
    }
    
    @Override
    public Project getUserProject(Long userId, Long competitionId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getParticipantId, userId)
                .eq(Project::getCompetitionId, competitionId);
        return getOne(wrapper);
    }
    
    @Override
    public Project getProjectDetail(Long projectId) {
        Project project = getById(projectId);
        if (project != null) {
            // 获取项目成员信息
            LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.eq(ProjectMember::getProjectId, projectId)
                         .orderByAsc(ProjectMember::getMemberType)
                         .orderByAsc(ProjectMember::getSortOrder);
            List<ProjectMember> members = projectMemberMapper.selectList(memberWrapper);
            // 这里可以设置到project对象中，需要在Project实体中添加members字段
        }
        return project;
    }
    
    @Override
    public List<Project> getUserProjects(Long userId) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getParticipantId, userId)
                .orderByDesc(Project::getRegistrationTime);
        return list(wrapper);
    }
    
    @Override
    @Transactional
    public Project updateProject(Long projectId, ProjectRegistrationRequest request) {
        Project project = getById(projectId);
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        // 更新项目基本信息
        project.setProjectName(request.getProjectName());
        updateById(project);
        
        // 删除原有成员信息
        LambdaQueryWrapper<ProjectMember> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ProjectMember::getProjectId, projectId);
        projectMemberMapper.delete(deleteWrapper);
        
        // 重新保存参与人员
        if (request.getParticipants() != null) {
            for (int i = 0; i < request.getParticipants().size(); i++) {
                ProjectRegistrationRequest.ProjectMemberDto memberDto = request.getParticipants().get(i);
                ProjectMember member = new ProjectMember();
                member.setProjectId(projectId);
                member.setName(memberDto.getName());
                member.setTitle(memberDto.getTitle());
                member.setDepartment(memberDto.getDepartment());
                member.setMemberType("participant");
                member.setSortOrder(i + 1);
                projectMemberMapper.insert(member);
            }
        }
        
        // 重新保存辅导员
        if (request.getTutors() != null) {
            for (int i = 0; i < request.getTutors().size(); i++) {
                ProjectRegistrationRequest.ProjectMemberDto tutorDto = request.getTutors().get(i);
                ProjectMember tutor = new ProjectMember();
                tutor.setProjectId(projectId);
                tutor.setName(tutorDto.getName());
                tutor.setTitle(tutorDto.getTitle());
                tutor.setDepartment(tutorDto.getDepartment());
                tutor.setMemberType("tutor");
                tutor.setSortOrder(i + 1);
                projectMemberMapper.insert(tutor);
            }
        }
        
        return getById(projectId);
    }
}