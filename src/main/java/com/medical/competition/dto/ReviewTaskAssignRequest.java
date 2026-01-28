package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 评审任务分配请求DTO
 */
@ApiModel(description = "评审任务分配请求")
@Data
public class ReviewTaskAssignRequest {

    @ApiModelProperty(value = "竞赛ID", required = true, example = "1")
    @NotNull(message = "竞赛ID不能为空")
    private Long competitionId;

    @ApiModelProperty(value = "项目ID", required = true, example = "10")
    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @ApiModelProperty(value = "专家ID", required = true, example = "5")
    @NotNull(message = "专家ID不能为空")
    private Long expertId;

    @ApiModelProperty(value = "评审类型", required = true, example = "初审")
    @NotNull(message = "评审类型不能为空")
    private String reviewType;
}