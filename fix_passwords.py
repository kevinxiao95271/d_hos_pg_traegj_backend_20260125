#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复数据库密码脚本
"""

import pymysql
import sys

# 数据库连接配置
DB_CONFIG = {
    'host': 'gz-cdb-bq7gk3k5.sql.tencentcdb.com',
    'port': 63606,
    'user': 'root',
    'password': 'Yiguo9527_',
    'database': 'd_hos_pinguan_traegj_20260125',
    'charset': 'utf8mb4'
}

def main():
    print("=== Fix User Passwords ===")

    try:
        # 连接数据库
        print("Connecting to database...")
        connection = pymysql.connect(**DB_CONFIG)
        print("Connected successfully!\n")

        cursor = connection.cursor()

        # 正确的BCrypt密码（对应明文: 123456）
        correct_password = '$2a$10$fUv3PaQME465gMgJgl5j/e0gc8L.kcF552wPhUShLgc6usMm2fs0O'

        # 更新密码
        update_sql = """
        UPDATE sys_user SET password = %s WHERE phone IN (
            '13800138001', '13800138002', '13800138003', '13800138004', '13800138005',
            '13800138006', '13800138007', '13800138008', '13800138009', '13800138010',
            '13800138011', '13800138012', '13800138013', '13800138014', '13800138015',
            '13900139001', '13900139002', '13900139003', '13900139004', '13900139005',
            '18000180001', '19000190001'
        )
        """

        print("Updating passwords...")
        cursor.execute(update_sql, (correct_password,))
        connection.commit()

        affected_rows = cursor.rowcount
        print(f"Success! Updated {affected_rows} users")

        # 验证更新
        print("\n=== Verify Results ===")
        cursor.execute("SELECT phone, name, role FROM sys_user WHERE password = %s LIMIT 10", (correct_password,))
        users = cursor.fetchall()

        print(f"Updated users ({len(users)} shown):")
        for phone, name, role in users:
            print(f"  - {phone} ({name}) - Role: {role}")

        cursor.close()
        connection.close()

        print("\nPassword fix completed!")
        print("All test accounts now have password: 123456")
        print("\nTest Accounts:")
        print("  - Participant: 13800138001 / 123456")
        print("  - Expert: 13900139001 / 123456")
        print("  - Organizer: 18000180001 / 123456")
        print("  - Admin: 19000190001 / 123456")

    except Exception as e:
        print(f"Error: {e}")
        return 1

    return 0

if __name__ == "__main__":
    sys.exit(main())
