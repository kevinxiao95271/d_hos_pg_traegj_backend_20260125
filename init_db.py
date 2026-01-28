#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
数据库初始化脚本
使用Python连接MySQL数据库并执行初始化SQL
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

def execute_sql_file(connection, filename):
    """执行SQL文件"""
    try:
        with open(filename, 'r', encoding='utf-8') as file:
            sql_content = file.read()
        
        # 分割SQL语句（以分号分割，但要处理多行语句）
        sql_statements = []
        current_statement = ""
        
        for line in sql_content.split('\n'):
            line = line.strip()
            if line and not line.startswith('--'):  # 跳过注释和空行
                current_statement += line + " "
                if line.endswith(';'):
                    sql_statements.append(current_statement.strip())
                    current_statement = ""
        
        cursor = connection.cursor()
        success_count = 0
        
        for i, statement in enumerate(sql_statements):
            if statement:
                try:
                    print(f"执行SQL语句 {i+1}/{len(sql_statements)}: {statement[:80]}...")
                    cursor.execute(statement)
                    connection.commit()
                    success_count += 1
                    
                    # 如果是SELECT语句，显示结果
                    if statement.upper().startswith('SELECT '):
                        results = cursor.fetchall()
                        for row in results:
                            print(f"  {row}")
                            
                except Exception as e:
                    print(f"❌ 执行SQL语句失败: {statement[:80]}...")
                    print(f"   错误: {e}")
                    # 对于CREATE TABLE语句失败，我们继续执行其他语句
                    if not statement.upper().startswith('CREATE TABLE'):
                        continue
        
        cursor.close()
        print(f"SQL文件执行完成！成功执行 {success_count}/{len(sql_statements)} 条语句")
        
    except Exception as e:
        print(f"执行SQL文件时出错: {e}")
        return False
    
    return True

def main():
    """主函数"""
    print("=== 医疗品管竞赛系统数据库初始化 ===")
    
    try:
        # 连接数据库
        print("正在连接数据库...")
        connection = pymysql.connect(**DB_CONFIG)
        print("数据库连接成功！")
        
        # 先执行schema.sql创建表结构
        print("正在创建数据库表结构...")
        if execute_sql_file(connection, 'src/main/resources/sql/schema.sql'):
            print("✅ 数据库表结构创建成功！")
        else:
            print("❌ 数据库表结构创建失败！")
            return 1
        
        # 再执行init_data.sql插入数据
        print("正在插入初始化数据...")
        if execute_sql_file(connection, 'src/main/resources/sql/init_data.sql'):
            print("✅ 初始化数据插入成功！")
        else:
            print("❌ 初始化数据插入失败！")
            return 1
        
        # 验证数据
        print("\n=== 验证插入的数据 ===")
        cursor = connection.cursor()
        
        tables = [
            ('medical_institution', '医疗机构'),
            ('sys_user', '用户'),
            ('competition', '竞赛'),
            ('project', '项目'),
            ('review_task', '评审任务'),
            ('review_score', '评审评分')
        ]
        
        for table_name, table_desc in tables:
            cursor.execute(f"SELECT COUNT(*) FROM {table_name}")
            count = cursor.fetchone()[0]
            print(f"{table_desc}数据: {count} 条")
        
        cursor.close()
        connection.close()
        
        print("\n🎉 数据库初始化和验证完成！")
        return 0
        
    except Exception as e:
        print(f"❌ 数据库操作失败: {e}")
        return 1

if __name__ == "__main__":
    sys.exit(main())