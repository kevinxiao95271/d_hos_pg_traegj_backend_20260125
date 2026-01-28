package com.medical.competition.controller;

import com.medical.competition.common.Result;
import com.medical.competition.entity.MedicalInstitution;
import com.medical.competition.service.InstitutionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 医疗机构管理控制器
 */
@Api(tags = "医疗机构管理")
@RestController
@RequestMapping("/api/institutions")
@RequiredArgsConstructor
public class InstitutionController {

    private final InstitutionService institutionService;

    @ApiOperation(value = "获取医疗机构列表", notes = "支持按机构名称、类型、省份筛选")
    @GetMapping
    public Result<List<MedicalInstitution>> getInstitutions(
            @ApiParam(value = "机构名称") @RequestParam(required = false) String name,
            @ApiParam(value = "机构类型") @RequestParam(required = false) String type,
            @ApiParam(value = "所在省份") @RequestParam(required = false) String province) {
        return Result.success(institutionService.getInstitutions(name, type, province));
    }

    @ApiOperation(value = "根据ID获取医疗机构详情", notes = "根据机构ID获取机构的详细信息")
    @GetMapping("/{institutionId}")
    public Result<MedicalInstitution> getInstitutionById(
            @ApiParam(value = "机构ID", required = true) @PathVariable Long institutionId) {
        return Result.success(institutionService.getById(institutionId));
    }

    @ApiOperation(value = "创建医疗机构", notes = "创建新的医疗机构（需要管理员权限）")
    @PostMapping
    public Result<MedicalInstitution> createInstitution(@Valid @RequestBody MedicalInstitution institution) {
        return Result.success(institutionService.createInstitution(institution));
    }

    @ApiOperation(value = "更新医疗机构信息", notes = "更新医疗机构信息（需要管理员权限）")
    @PutMapping("/{institutionId}")
    public Result<MedicalInstitution> updateInstitution(
            @ApiParam(value = "机构ID", required = true) @PathVariable Long institutionId,
            @Valid @RequestBody MedicalInstitution institution) {
        institution.setId(institutionId);
        return Result.success(institutionService.updateInstitution(institution));
    }

    @ApiOperation(value = "删除医疗机构", notes = "删除指定的医疗机构（需要管理员权限）")
    @DeleteMapping("/{institutionId}")
    public Result<Void> deleteInstitution(
            @ApiParam(value = "机构ID", required = true) @PathVariable Long institutionId) {
        institutionService.removeById(institutionId);
        return Result.success();
    }
}