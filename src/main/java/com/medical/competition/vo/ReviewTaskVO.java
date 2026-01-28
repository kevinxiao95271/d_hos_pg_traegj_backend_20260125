package com.medical.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评审任务详情VO
 * 包含关联的项目、机构等信息
 */
@ApiModel(description = "评审任务详情")
@Data
public class ReviewTaskVO {

    @ApiModelProperty(value = "任务ID")
    private Long id;

    @ApiModelProperty(value = "竞赛ID")
    private Long competitionId;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "项目编号")
    private String projectNo;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "专家ID")
    private Long expertId;

    @ApiModelProperty(value = "专家姓名", example = "李明")
    private String expertName;

    @ApiModelProperty(value = "专家职称", example = "教授")
    private String expertTitle;

    @ApiModelProperty(value = "专家单位", example = "浙江大学医学院")
    private String expertOrganization;

    @ApiModelProperty(value = "评审类型")
    private String reviewType;

    @ApiModelProperty(value = "任务状态")
    private String status;

    @ApiModelProperty(value = "医疗机构ID")
    private Long institutionId;

    @ApiModelProperty(value = "医疗机构名称")
    private String institutionName;

    @ApiModelProperty(value = "参赛者ID")
    private Long participantId;

    @ApiModelProperty(value = "参赛者姓名")
    private String participantName;

    @ApiModelProperty(value = "组别类型")
    private String groupType;

    @ApiModelProperty(value = "分组编码")
    private String groupCode;

    @ApiModelProperty(value = "项目状态")
    private String projectStatus;

    @ApiModelProperty(value = "分配时间")
    private LocalDateTime assignTime;

    @ApiModelProperty(value = "确认时间")
    private LocalDateTime confirmTime;

    @ApiModelProperty(value = "完成时间")
    private LocalDateTime completeTime;

    @ApiModelProperty(value = "是否已评分")
    private Boolean hasScore;

    @ApiModelProperty(value = "评分总分")
    private Double totalScore;

    // ========== 评分细节（仅当hasScore=true时有值） ==========

    @ApiModelProperty(value = "计划(P)得分", example = "85.5")
    private Double planScore;

    @ApiModelProperty(value = "问题分析(A)得分", example = "88.0")
    private Double problemScore;

    @ApiModelProperty(value = "对策实施(D)得分", example = "90.5")
    private Double actionScore;

    @ApiModelProperty(value = "成功表现(C)得分", example = "87.0")
    private Double successScore;

    @ApiModelProperty(value = "检讨(A)得分", example = "86.5")
    private Double reviewScore;

    @ApiModelProperty(value = "整体运作得分", example = "89.0")
    private Double operationScore;

    @ApiModelProperty(value = "资料呈现得分", example = "88.5")
    private Double materialScore;

    @ApiModelProperty(value = "亮点评价", example = "项目设计合理，实施效果显著")
    private String highlights;

    @ApiModelProperty(value = "不足之处", example = "部分细节描述不够详细")
    private String shortcomings;

    @ApiModelProperty(value = "评审时间")
    private LocalDateTime reviewTime;
}
