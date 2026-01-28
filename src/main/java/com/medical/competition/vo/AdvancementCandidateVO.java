package com.medical.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 入围候选项目VO
 * 用于入围管理页面展示
 */
@ApiModel(description = "入围候选项目")
@Data
public class AdvancementCandidateVO {

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "项目编号")
    private String projectNo;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "医疗机构名称")
    private String institutionName;

    @ApiModelProperty(value = "参赛者姓名")
    private String participantName;

    @ApiModelProperty(value = "组别类型")
    private String groupType;

    @ApiModelProperty(value = "分组编码")
    private String groupCode;

    @ApiModelProperty(value = "项目状态")
    private String status;

    @ApiModelProperty(value = "评审完成数", example = "3")
    private Integer completedReviewCount;

    @ApiModelProperty(value = "评审总数", example = "3")
    private Integer totalReviewCount;

    @ApiModelProperty(value = "是否评审完成", notes = "所有评审任务都已完成")
    private Boolean reviewCompleted;

    @ApiModelProperty(value = "评审得分", example = "585.5", notes = "项目的评审总分(700分制)")
    private Double averageScore;

    @ApiModelProperty(value = "是否达到入围阈值", notes = "得分是否达到系统配置的入围分数线")
    private Boolean qualified;
}
