package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 项目报名请求DTO
 */
@ApiModel(description = "项目报名请求")
@Data
public class ProjectRegistrationRequest {

    @ApiModelProperty(value = "竞赛ID", required = true, example = "1")
    @NotNull(message = "竞赛ID不能为空")
    private Long competitionId;

    @ApiModelProperty(value = "项目名称", required = true, example = "提高患者满意度项目")
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称不能超过100字")
    private String projectName;

    @ApiModelProperty(value = "参与者列表")
    private List<ProjectMemberDto> participants;

    @ApiModelProperty(value = "辅导者列表")
    private List<ProjectMemberDto> tutors;

    @ApiModel(description = "项目成员信息")
    @Data
    public static class ProjectMemberDto {
        @ApiModelProperty(value = "姓名", required = true, example = "张三")
        @NotBlank(message = "姓名不能为空")
        private String name;

        @ApiModelProperty(value = "职称", example = "主治医师")
        private String title;

        @ApiModelProperty(value = "科室", example = "内科")
        private String department;
    }
}