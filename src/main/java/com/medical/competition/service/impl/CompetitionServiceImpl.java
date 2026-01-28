package com.medical.competition.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.medical.competition.entity.Competition;
import com.medical.competition.enums.CompetitionStatus;
import com.medical.competition.mapper.CompetitionMapper;
import com.medical.competition.service.CompetitionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 竞赛服务实现
 */
@Service
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition> implements CompetitionService {
    
    @Override
    public List<Competition> getAvailableCompetitions() {
        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Competition::getStatus, CompetitionStatus.REGISTRATION.getCode())
                .le(Competition::getRegistrationStartTime, LocalDateTime.now())
                .ge(Competition::getRegistrationEndTime, LocalDateTime.now())
                .orderByDesc(Competition::getCreateTime);
        
        return list(wrapper);
    }
    
    @Override
    public Competition createCompetition(Competition competition) {
        competition.setStatus(CompetitionStatus.REGISTRATION.getCode());
        save(competition);
        return competition;
    }
    
    @Override
    public Competition updateCompetition(Competition competition) {
        updateById(competition);
        return competition;
    }
}