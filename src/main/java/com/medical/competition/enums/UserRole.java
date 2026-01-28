package com.medical.competition.enums;

/**
 * 用户角色枚举
 */
public enum UserRole {
    PARTICIPANT("participant", "参赛者"),
    EXPERT("expert", "评审专家"),
    ORGANIZER("organizer", "赛事组委会"),
    ADMIN("admin", "超级管理员");

    private final String code;
    private final String name;

    UserRole(String code, String name) {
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