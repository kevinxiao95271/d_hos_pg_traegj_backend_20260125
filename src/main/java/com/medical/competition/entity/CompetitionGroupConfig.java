package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 竞赛分组配置实体
 */
@Data
@TableName("competition_group_config")
public class CompetitionGroupConfig {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long competitionId;
    
    private String groupType;
    
    private String groupCode;
    
    private String groupName;
    
    private Integer maxParticipants;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}