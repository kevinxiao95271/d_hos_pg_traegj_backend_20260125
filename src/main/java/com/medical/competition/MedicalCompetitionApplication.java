package com.medical.competition;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 医疗品管竞赛系统启动类
 */
@SpringBootApplication
@MapperScan("com.medical.competition.mapper")
public class MedicalCompetitionApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalCompetitionApplication.class, args);
        System.out.println("医疗品管竞赛系统启动成功！访问地址：http://localhost:6161");
        System.out.println("Swagger文档地址：http://localhost:6161/swagger-ui/");
    }
}