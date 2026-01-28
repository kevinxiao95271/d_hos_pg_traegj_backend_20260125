package com.medical.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medical.competition.entity.MedicalInstitution;

import java.util.List;

/**
 * 医疗机构服务接口
 */
public interface InstitutionService extends IService<MedicalInstitution> {
    
    /**
     * 获取机构列表
     */
    List<MedicalInstitution> getInstitutions(String name, String type, String province);
    
    /**
     * 创建机构
     */
    MedicalInstitution createInstitution(MedicalInstitution institution);
    
    /**
     * 更新机构
     */
    MedicalInstitution updateInstitution(MedicalInstitution institution);
}