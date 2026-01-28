package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.dto.ProjectAwardUpdateRequest;
import com.medical.competition.dto.ProjectGroupUpdateRequest;
import com.medical.competition.dto.ReviewTaskAssignRequest;
import com.medical.competition.entity.Project;
import com.medical.competition.service.AdminService;
import com.medical.competition.vo.ReviewTaskVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 管理员控制器
 */
@Api(tags = "管理员管理")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @ApiOperation(value = "获取项目列表", notes = "支持按竞赛、分组、机构、项目名称等多条件查询")
    @GetMapping("/projects")
    public Result<List<Project>> getProjects(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId,
            @ApiParam(value = "分组类型") @RequestParam(required = false) String groupType,
            @ApiParam(value = "分组代码") @RequestParam(required = false) String groupCode,
            @ApiParam(value = "医疗机构名称") @RequestParam(required = false) String institutionName,
            @ApiParam(value = "项目名称") @RequestParam(required = false) String projectName) {
        return Result.success(adminService.getProjects(competitionId, groupType, groupCode, institutionName, projectName));
    }

    @ApiOperation(value = "更新项目分组", notes = "修改项目的分组信息")
    @PutMapping("/projects/{projectId}/group")
    public Result<Void> updateProjectGroup(
            @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId,
            @Valid @RequestBody ProjectGroupUpdateRequest request) {
        adminService.updateProjectGroup(projectId, request.getGroupType(), request.getGroupCode());
        return Result.success();
    }

    @ApiOperation(value = "分配评审任务", notes = "为专家分配项目评审任务")
    @PostMapping("/review-tasks")
    public Result<Void> assignReviewTask(@Valid @RequestBody ReviewTaskAssignRequest request) {
        adminService.assignReviewTask(request);
        return Result.success();
    }

    @ApiOperation(value = "获取评审任务列表", notes = "支持按竞赛、评审类型、状态查询评审任务，包含专家和项目详细信息")
    @GetMapping("/review-tasks")
    public Result<List<ReviewTaskVO>> getReviewTasks(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId,
            @ApiParam(value = "评审类型") @RequestParam(required = false) String reviewType,
            @ApiParam(value = "任务状态") @RequestParam(required = false) String status) {
        return Result.success(adminService.getReviewTasks(competitionId, reviewType, status));
    }

    @ApiOperation(value = "拒绝项目", notes = "拒绝项目报名并提供拒绝原因")
    @PostMapping("/projects/{projectId}/reject")
    public Result<Void> rejectProject(
            @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId,
            @ApiParam(value = "拒绝原因", required = true) @RequestParam String reason) {
        adminService.rejectProject(projectId, reason);
        return Result.success();
    }

    @ApiOperation(value = "拒绝评审", notes = "拒绝评审任务并提供拒绝原因")
    @PostMapping("/review-tasks/{taskId}/reject")
    public Result<Void> rejectReview(
            @ApiParam(value = "评审任务ID", required = true) @PathVariable Long taskId,
            @ApiParam(value = "拒绝原因", required = true) @RequestParam String reason) {
        adminService.rejectReview(taskId, reason);
        return Result.success();
    }

    @ApiOperation(value = "获取入围候选项目", notes = "获取已完成评分的项目列表，用于入围管理。只返回有评分的项目，按平均分排序。")
    @GetMapping("/competitions/{competitionId}/advancement-candidates")
    public Result<?> getAdvancementCandidates(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        return Result.success(adminService.getAdvancementCandidates(competitionId));
    }

    @ApiOperation(value = "发布入围结果", notes = "发布竞赛的入围结果")
    @PostMapping("/competitions/{competitionId}/publish-advancement")
    public Result<Void> publishAdvancement(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        adminService.publishAdvancement(competitionId);
        return Result.success();
    }

    @ApiOperation(value = "获取入围项目列表", notes = "获取指定竞赛的入围项目列表")
    @GetMapping("/competitions/{competitionId}/advancement")
    public Result<List<Project>> getAdvancementList(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        return Result.success(adminService.getAdvancementList(competitionId));
    }

    @ApiOperation(value = "调整入围结果", notes = "手动调整项目的入围状态")
    @GetMapping("/competitions/{competitionId}/adjustment")
    public Result<Void> adjustAdvancement(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId,
            @ApiParam(value = "项目ID", required = true) @RequestParam Long projectId,
            @ApiParam(value = "是否入围", required = true) @RequestParam Boolean isAdvanced) {
        adminService.adjustAdvancement(competitionId, projectId, isAdvanced);
        return Result.success();
    }

    @ApiOperation(value = "获取管理员仪表板数据", notes = "获取管理员仪表板的统计数据")
    @GetMapping("/dashboard")
    public Result<?> getDashboardData() {
        return Result.success(adminService.getDashboardData());
    }

    @ApiOperation(value = "获取竞赛统计数据", notes = "获取指定竞赛的详细统计数据")
    @GetMapping("/competitions/{competitionId}/statistics")
    public Result<?> getCompetitionStatistics(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        return Result.success(adminService.getCompetitionStatistics(competitionId));
    }

    @ApiOperation(value = "设置项目奖项", notes = "为决赛项目设置奖项（first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖）")
    @PutMapping("/projects/{projectId}/award")
    public Result<Void> updateProjectAward(
            @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId,
            @Valid @RequestBody ProjectAwardUpdateRequest request) {
        adminService.updateProjectAward(projectId, request.getAward());
        return Result.success();
    }

    @ApiOperation(value = "发布最终结果", notes = "发布竞赛的最终结果和获奖名单，将竞赛状态更新为已完成")
    @PostMapping("/competitions/{competitionId}/publish-final-results")
    public Result<Void> publishFinalResults(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        adminService.publishFinalResults(competitionId);
        return Result.success();
    }

    @ApiOperation(value = "获取面谈统计数据", notes = "获取指定竞赛的面谈阶段统计数据，包括任务数、完成情况、平均分等")
    @GetMapping("/competitions/{competitionId}/interview-statistics")
    public Result<?> getInterviewStatistics(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
        return Result.success(adminService.getInterviewStatistics(competitionId));
    }
}