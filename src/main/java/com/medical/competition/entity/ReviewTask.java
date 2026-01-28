package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评审任务实体
 */
@Data
@TableName("review_task")
public class ReviewTask {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long competitionId;
    
    private Long projectId;
    
    private Long expertId;
    
    private String reviewType;
    
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime assignTime;
    
    private LocalDateTime confirmTime;
    
    private LocalDateTime completeTime;
}