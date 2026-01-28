package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.ProjectMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目成员Mapper
 */
@Mapper
public interface ProjectMemberMapper extends BaseMapper<ProjectMember> {
}