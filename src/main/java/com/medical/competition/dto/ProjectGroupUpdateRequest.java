package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 项目分组更新请求DTO
 */
@ApiModel(description = "项目分组更新请求")
@Data
public class ProjectGroupUpdateRequest {

    @ApiModelProperty(value = "组别类型", required = true, example = "医院组")
    @NotBlank(message = "组别类型不能为空")
    private String groupType;

    @ApiModelProperty(value = "分组编码", required = true, example = "A1")
    @NotBlank(message = "分组编码不能为空")
    private String groupCode;
}