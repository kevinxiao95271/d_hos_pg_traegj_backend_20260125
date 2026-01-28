package com.medical.competition.enums;

/**
 * 竞赛状态枚举
 */
public enum CompetitionStatus {
    REGISTRATION("registration", "报名阶段"),
    REVIEW("review", "书审阶段"),
    INTERVIEW("interview", "面谈阶段"),
    FINAL("final", "决赛阶段"),
    FINISHED("finished", "已结束");

    private final String code;
    private final String name;

    CompetitionStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}