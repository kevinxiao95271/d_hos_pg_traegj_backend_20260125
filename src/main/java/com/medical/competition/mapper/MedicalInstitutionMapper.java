package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.MedicalInstitution;
import org.apache.ibatis.annotations.Mapper;

/**
 * 医疗机构Mapper
 */
@Mapper
public interface MedicalInstitutionMapper extends BaseMapper<MedicalInstitution> {
}