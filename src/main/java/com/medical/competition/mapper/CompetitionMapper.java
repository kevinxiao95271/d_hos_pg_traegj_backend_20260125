package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.Competition;
import org.apache.ibatis.annotations.Mapper;

/**
 * 竞赛Mapper
 */
@Mapper
public interface CompetitionMapper extends BaseMapper<Competition> {
}