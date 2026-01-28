package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评审评分实体
 */
@Data
@TableName("review_score")
public class ReviewScore {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long taskId;
    
    private Long projectId;
    
    private Long expertId;
    
    private BigDecimal planScore;
    
    private BigDecimal problemScore;
    
    private BigDecimal actionScore;
    
    private BigDecimal successScore;
    
    private BigDecimal reviewScore;
    
    private BigDecimal operationScore;
    
    private BigDecimal materialScore;
    
    private BigDecimal totalScore;
    
    private String highlights;
    
    private String shortcomings;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime reviewTime;
}