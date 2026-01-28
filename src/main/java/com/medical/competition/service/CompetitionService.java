package com.medical.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.medical.competition.entity.Competition;

import java.util.List;

/**
 * 竞赛服务接口
 */
public interface CompetitionService extends IService<Competition> {
    
    /**
     * 获取可参加的竞赛列表
     */
    List<Competition> getAvailableCompetitions();
    
    /**
     * 创建竞赛
     */
    Competition createCompetition(Competition competition);
    
    /**
     * 更新竞赛
     */
    Competition updateCompetition(Competition competition);
}