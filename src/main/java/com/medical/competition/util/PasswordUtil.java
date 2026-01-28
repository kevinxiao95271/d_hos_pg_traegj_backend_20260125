package com.medical.competition.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 */
public class PasswordUtil {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 生成123456的BCrypt加密密码
        String password = "123456";
        String encoded = encoder.encode(password);

        System.out.println("明文密码: " + password);
        System.out.println("加密后密码: " + encoded);
        System.out.println();

        // 验证数据库中的密码
        String dbPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfZEKtY/spNiM5uMaF4CdHm.";
        boolean matches = encoder.matches(password, dbPassword);
        System.out.println("数据库密码: " + dbPassword);
        System.out.println("验证结果: " + matches);
        System.out.println();

        // 再次验证新生成的密码
        boolean matches2 = encoder.matches(password, encoded);
        System.out.println("新密码验证: " + matches2);
    }
}
