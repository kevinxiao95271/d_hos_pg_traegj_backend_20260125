package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 项目奖项更新请求
 */
@ApiModel(description = "项目奖项更新请求")
@Data
public class ProjectAwardUpdateRequest {

    @ApiModelProperty(value = "奖项", required = true, example = "first", notes = "可选值：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖")
    @NotBlank(message = "奖项不能为空")
    @Pattern(regexp = "^(first|second|third|excellence)$", message = "奖项类型无效，可选值：first, second, third, excellence")
    private String award;
}
