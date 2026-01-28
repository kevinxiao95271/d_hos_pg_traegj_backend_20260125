package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 参赛项目实体
 */
@ApiModel(description = "参赛项目")
@Data
@TableName("project")
public class Project {

    @ApiModelProperty(value = "项目ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "竞赛ID")
    private Long competitionId;

    @ApiModelProperty(value = "项目编号", example = "2025-001")
    private String projectNo;

    @ApiModelProperty(value = "项目名称", example = "提高患者满意度项目")
    private String projectName;

    @ApiModelProperty(value = "医疗机构ID")
    private Long institutionId;

    @ApiModelProperty(value = "参赛者ID")
    private Long participantId;

    @ApiModelProperty(value = "组别类型", example = "医院组")
    private String groupType;

    @ApiModelProperty(value = "分组编码", example = "A1")
    private String groupCode;

    @ApiModelProperty(value = "项目状态", example = "已报名")
    private String status;

    @ApiModelProperty(value = "奖项", example = "first", notes = "first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖")
    private String award;

    @ApiModelProperty(value = "报名时间")
    private LocalDateTime registrationTime;

    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "删除标记", hidden = true)
    @TableLogic
    private Integer deleted;
}