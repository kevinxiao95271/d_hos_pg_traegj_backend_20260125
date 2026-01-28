package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.entity.Competition;
import com.medical.competition.service.CompetitionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 竞赛控制器
 */
@Api(tags = "竞赛管理")
@RestController
@RequestMapping("/api/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    @ApiOperation(value = "获取可参加的竞赛列表", notes = "获取所有可参加的竞赛信息")
    @GetMapping("/available")
    public Result<List<Competition>> getAvailableCompetitions() {
        return Result.success(competitionService.getAvailableCompetitions());
    }

    @ApiOperation(value = "根据ID获取竞赛详情", notes = "根据竞赛ID获取竞赛的详细信息")
    @GetMapping("/{id}")
    public Result<Competition> getCompetitionById(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long id) {
        return Result.success(competitionService.getById(id));
    }

    @ApiOperation(value = "创建竞赛", notes = "创建新的竞赛（需要管理员权限）")
    @PostMapping
    public Result<Competition> createCompetition(@RequestBody Competition competition) {
        return Result.success(competitionService.createCompetition(competition));
    }

    @ApiOperation(value = "更新竞赛", notes = "更新竞赛信息（需要管理员权限）")
    @PutMapping("/{id}")
    public Result<Competition> updateCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long id,
            @RequestBody Competition competition) {
        competition.setId(id);
        return Result.success(competitionService.updateCompetition(competition));
    }

    @ApiOperation(value = "删除竞赛", notes = "删除指定的竞赛（需要管理员权限）")
    @DeleteMapping("/{id}")
    public Result<Void> deleteCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long id) {
        competitionService.removeById(id);
        return Result.success();
    }
}