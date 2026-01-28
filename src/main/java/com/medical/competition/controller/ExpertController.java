package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.dto.ReviewScoreRequest;
import com.medical.competition.entity.ReviewScore;
import com.medical.competition.service.ExpertService;
import com.medical.competition.vo.ReviewTaskVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 评审专家控制器
 */
@Api(tags = "评审专家管理")
@RestController
@RequestMapping("/api/expert")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;

    @ApiOperation(value = "获取我的评审任务", notes = "获取当前专家的评审任务列表，支持按状态筛选，返回包含项目和机构完整信息")
    @GetMapping("/tasks")
    public Result<List<ReviewTaskVO>> getMyTasks(
            @ApiParam(value = "任务状态") @RequestParam(required = false) String status) {
        return Result.success(expertService.getMyTasks(status));
    }

    @ApiOperation(value = "确认接收评审任务", notes = "专家确认接收评审任务")
    @PostMapping("/tasks/{taskId}/confirm")
    public Result<Void> confirmTask(
            @ApiParam(value = "评审任务ID", required = true) @PathVariable Long taskId) {
        expertService.confirmTask(taskId);
        return Result.success();
    }

    @ApiOperation(value = "提交评审评分", notes = "专家提交项目的评审评分")
    @PostMapping("/tasks/{taskId}/score")
    public Result<Void> submitScore(
            @ApiParam(value = "评审任务ID", required = true) @PathVariable Long taskId,
            @Valid @RequestBody ReviewScoreRequest request) {
        expertService.submitScore(taskId, request);
        return Result.success();
    }

    @ApiOperation(value = "获取评审详情", notes = "获取评审任务的详细信息和评分")
    @GetMapping("/tasks/{taskId}/detail")
    public Result<ReviewScore> getReviewDetail(
            @ApiParam(value = "评审任务ID", required = true) @PathVariable Long taskId) {
        return Result.success(expertService.getReviewDetail(taskId));
    }

    @ApiOperation(value = "获取专家仪表板数据", notes = "获取专家仪表板的统计数据")
    @GetMapping("/dashboard")
    public Result<?> getExpertDashboard() {
        return Result.success(expertService.getExpertDashboard());
    }

    @ApiOperation(value = "获取评审任务对应的项目详情", notes = "根据评审任务ID获取对应项目的详细信息")
    @GetMapping("/tasks/{taskId}/project")
    public Result<?> getTaskProjectDetail(
            @ApiParam(value = "评审任务ID", required = true) @PathVariable Long taskId) {
        return Result.success(expertService.getTaskProjectDetail(taskId));
    }
}