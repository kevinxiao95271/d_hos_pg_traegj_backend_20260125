package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.dto.ProjectRegistrationRequest;
import com.medical.competition.entity.Project;
import com.medical.competition.service.ProjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 项目控制器
 */
@Api(tags = "项目管理")
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @ApiOperation(value = "项目报名", notes = "参赛者提交项目报名信息")
    @PostMapping("/register")
    public Result<Project> registerProject(@Valid @RequestBody ProjectRegistrationRequest request) {
        Project project = projectService.registerProject(request);
        return Result.success(project);
    }

    @ApiOperation(value = "获取用户在指定竞赛中的项目", notes = "根据竞赛ID获取当前用户的参赛项目")
    @GetMapping("/my/{competitionId}")
    public Result<Project> getUserProject(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        // 从SecurityContext获取当前用户ID
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        Project project = projectService.getUserProject(userId, competitionId);
        return Result.success(project);
    }

    @ApiOperation(value = "获取项目详情", notes = "根据项目ID获取项目的详细信息")
    @GetMapping("/{projectId}")
    public Result<Project> getProjectDetail(
            @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId) {
        Project project = projectService.getProjectDetail(projectId);
        return Result.success(project);
    }

    @ApiOperation(value = "获取我的所有项目", notes = "获取当前用户的所有参赛项目列表")
    @GetMapping("/my")
    public Result<List<Project>> getMyProjects() {
        String userIdStr = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = Long.parseLong(userIdStr);
        List<Project> projects = projectService.getUserProjects(userId);
        return Result.success(projects);
    }

    @ApiOperation(value = "更新项目信息", notes = "更新项目的详细信息")
    @PutMapping("/{projectId}")
    public Result<Project> updateProject(
            @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId,
            @Valid @RequestBody ProjectRegistrationRequest request) {
        Project project = projectService.updateProject(projectId, request);
        return Result.success(project);
    }
}