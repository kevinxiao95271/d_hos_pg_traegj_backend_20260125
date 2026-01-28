package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medical.competition.entity.MedicalInstitution;
import com.medical.competition.mapper.MedicalInstitutionMapper;
import com.medical.competition.service.InstitutionService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 医疗机构服务实现
 */
@Service
public class InstitutionServiceImpl extends ServiceImpl<MedicalInstitutionMapper, MedicalInstitution> implements InstitutionService {

    @Override
    public List<MedicalInstitution> getInstitutions(String name, String type, String province) {
        LambdaQueryWrapper<MedicalInstitution> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(name)) {
            wrapper.like(MedicalInstitution::getName, name);
        }
        if (StringUtils.hasText(type)) {
            wrapper.eq(MedicalInstitution::getType, type);
        }
        if (StringUtils.hasText(province)) {
            wrapper.like(MedicalInstitution::getAddress, province);
        }

        wrapper.orderByDesc(MedicalInstitution::getCreateTime);

        return list(wrapper);
    }

    @Override
    public MedicalInstitution createInstitution(MedicalInstitution institution) {
        save(institution);
        return institution;
    }

    @Override
    public MedicalInstitution updateInstitution(MedicalInstitution institution) {
        updateById(institution);
        return institution;
    }
}
