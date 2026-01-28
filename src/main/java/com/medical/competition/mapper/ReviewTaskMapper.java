package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.ReviewTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评审任务Mapper
 */
@Mapper
public interface ReviewTaskMapper extends BaseMapper<ReviewTask> {
}