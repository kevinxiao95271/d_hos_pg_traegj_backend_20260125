package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 评审评分请求DTO
 */
@ApiModel(description = "评审评分请求")
@Data
public class ReviewScoreRequest {

    @ApiModelProperty(value = "计划(P)得分", required = true, example = "85.5")
    @NotNull(message = "计划得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal planScore;

    @ApiModelProperty(value = "问题分析(A)得分", required = true, example = "88.0")
    @NotNull(message = "问题分析得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal problemScore;

    @ApiModelProperty(value = "对策实施(D)得分", required = true, example = "90.5")
    @NotNull(message = "对策实施得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal actionScore;

    @ApiModelProperty(value = "成功表现(C)得分", required = true, example = "87.0")
    @NotNull(message = "成功表现得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal successScore;

    @ApiModelProperty(value = "检讨(A)得分", required = true, example = "86.5")
    @NotNull(message = "检讨得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal reviewScore;

    @ApiModelProperty(value = "整体运作得分", required = true, example = "89.0")
    @NotNull(message = "整体运作得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal operationScore;

    @ApiModelProperty(value = "资料呈现得分", required = true, example = "88.5")
    @NotNull(message = "资料呈现得分不能为空")
    @DecimalMin(value = "0", message = "分数不能小于0")
    @DecimalMax(value = "100", message = "分数不能大于100")
    private BigDecimal materialScore;

    @ApiModelProperty(value = "亮点评价", example = "项目选题新颖，数据分析充分")
    private String highlights;

    @ApiModelProperty(value = "不足之处", example = "实施过程描述不够详细")
    private String shortcomings;
}