package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 竞赛实体
 */
@ApiModel(description = "竞赛信息")
@Data
@TableName("competition")
public class Competition {

    @ApiModelProperty(value = "竞赛ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "竞赛名称", example = "2025年浙江省医疗品管竞赛")
    private String name;

    @ApiModelProperty(value = "竞赛描述", example = "面向全省医疗机构的品管圈活动竞赛")
    private String description;

    @ApiModelProperty(value = "竞赛状态", example = "报名中")
    private String status;

    @ApiModelProperty(value = "报名开始时间")
    private LocalDateTime registrationStartTime;

    @ApiModelProperty(value = "报名结束时间")
    private LocalDateTime registrationEndTime;

    @ApiModelProperty(value = "书面评审开始时间")
    private LocalDateTime reviewStartTime;

    @ApiModelProperty(value = "书面评审结束时间")
    private LocalDateTime reviewEndTime;

    @ApiModelProperty(value = "现场面谈开始时间")
    private LocalDateTime interviewStartTime;

    @ApiModelProperty(value = "现场面谈结束时间")
    private LocalDateTime interviewEndTime;

    @ApiModelProperty(value = "决赛开始时间")
    private LocalDateTime finalStartTime;

    @ApiModelProperty(value = "决赛结束时间")
    private LocalDateTime finalEndTime;

    @ApiModelProperty(value = "组织者ID")
    private Long organizerId;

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