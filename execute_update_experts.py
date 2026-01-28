import pymysql
import sys
import os

"""
更新数据库中的专家姓名
将"专家1-5"改为真实的中文姓名
"""

# 设置控制台编码为UTF-8
if sys.platform == 'win32':
    os.system('chcp 65001 > nul')

# 数据库连接配置
config = {
    'host': 'gz-cynosdbmysql-grp-2cz8epbz.sql.tencentcdb.com',
    'port': 29710,
    'user': 'root',
    'password': 'Destiny@2020',
    'database': 'd_hos_pinguan_traegj_20260125',
    'charset': 'utf8mb4'
}

def update_expert_names():
    print('='*80)
    print('[UPDATE] Starting to update expert names')
    print('='*80)

    try:
        # 连接数据库
        print('\nConnecting to database...')
        conn = pymysql.connect(**config)
        cursor = conn.cursor()
        print('[OK] Database connected\n')

        # 更新专家姓名
        updates = [
            ('李明', '13900139001', '专家1'),
            ('王芳', '13900139002', '专家2'),
            ('张伟', '13900139003', '专家3'),
            ('陈静', '13900139004', '专家4'),
            ('刘强', '13900139005', '专家5')
        ]

        print('Updating expert names...')
        for name, phone, old_name in updates:
            cursor.execute(
                "UPDATE sys_user SET name = %s WHERE phone = %s",
                (name, phone)
            )
            print(f'  [OK] {old_name} -> {name}')

        conn.commit()
        print('\n[SUCCESS] All expert names updated!\n')

        # 验证结果
        print('='*80)
        print('[VERIFY] Checking results')
        print('='*80)
        cursor.execute("""
            SELECT phone, name, title, organization
            FROM sys_user
            WHERE role = 'expert'
            ORDER BY phone
        """)

        results = cursor.fetchall()
        print(f'\n{"Phone":<15} {"Name":<10} {"Title":<15} {"Organization":<30}')
        print('-'*80)
        for row in results:
            phone, name, title, org = row
            print(f'{phone:<15} {name:<10} {title:<15} {org:<30}')

        # 检查是否还有"专家X"的名字
        cursor.execute("""
            SELECT COUNT(*) FROM sys_user
            WHERE role = 'expert' AND name LIKE '专家%'
        """)
        expert_x_count = cursor.fetchone()[0]

        print('\n' + '='*80)
        if expert_x_count == 0:
            print('[SUCCESS] All expert names have been updated!')
            print('[SUCCESS] No more test names like "Expert1-5"')
        else:
            print(f'[WARNING] Still have {expert_x_count} experts with test names')

        cursor.close()
        conn.close()
        print('='*80)
        return True

    except pymysql.err.OperationalError as e:
        print(f'\n[ERROR] Database connection failed: {e}')
        print('\nPlease check:')
        print('  1. Database server accessibility')
        print('  2. Network connection')
        print('  3. Database credentials')
        return False

    except Exception as e:
        print(f'\n[ERROR] Update failed: {e}')
        import traceback
        traceback.print_exc()
        return False

if __name__ == '__main__':
    success = update_expert_names()
    sys.exit(0 if success else 1)
