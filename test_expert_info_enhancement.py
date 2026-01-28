import requests
import json

"""
评审任务API增强测试脚本
测试新增的专家信息字段是否正确返回
"""

BASE_URL = 'http://localhost:6161'

def test_review_tasks_enhancement():
    print('='*60)
    print('🧪 评审任务API增强测试')
    print('='*60)

    # 1. 登录
    print('\n步骤1: 登录系统...')
    try:
        login_res = requests.post(f'{BASE_URL}/api/auth/login', json={
            'phone': '19000190001',
            'password': '123456'
        })

        if login_res.status_code != 200:
            print(f'❌ 登录失败: HTTP {login_res.status_code}')
            return

        login_data = login_res.json()
        if login_data['code'] != 200:
            print(f'❌ 登录失败: {login_data["message"]}')
            return

        token = login_data['data']['token']
        print(f'✅ 登录成功，Token: {token[:20]}...')
    except Exception as e:
        print(f'❌ 登录异常: {e}')
        return

    headers = {'Authorization': f'Bearer {token}'}

    # 2. 查询评审任务
    print('\n步骤2: 查询评审任务...')
    try:
        tasks_res = requests.get(f'{BASE_URL}/api/admin/review-tasks',
            params={
                'competitionId': 1,
                'reviewType': 'review'
            },
            headers=headers
        )

        if tasks_res.status_code != 200:
            print(f'❌ 查询失败: HTTP {tasks_res.status_code}')
            return

        tasks_data = tasks_res.json()
        if tasks_data['code'] != 200:
            print(f'❌ 查询失败: {tasks_data["message"]}')
            return

        tasks = tasks_data['data']
        print(f'✅ 查询成功，共 {len(tasks)} 个书评任务')
    except Exception as e:
        print(f'❌ 查询异常: {e}')
        return

    # 3. 验证字段完整性
    print('\n步骤3: 验证字段完整性...')
    print('='*60)

    if not tasks:
        print('⚠️  没有找到评审任务，请先执行测试数据SQL')
        return

    required_fields = {
        'expertName': '专家姓名',
        'expertTitle': '专家职称',
        'expertOrganization': '专家单位',
        'projectName': '项目名称',
        'institutionName': '医疗机构',
        'participantName': '参赛者姓名'
    }

    all_passed = True

    for i, task in enumerate(tasks[:3], 1):  # 检查前3个任务
        print(f'\n任务 {i}: ID={task.get("id")}')
        print('-'*60)

        # 检查必需字段
        for field, field_name in required_fields.items():
            value = task.get(field)
            if value is None:
                print(f'  ❌ {field_name} ({field}): 缺失')
                all_passed = False
            elif isinstance(value, str) and value.startswith('专家') and field == 'expertName':
                print(f'  ⚠️  {field_name} ({field}): "{value}" (仍显示为"专家X"，需要执行SQL更新)')
                all_passed = False
            else:
                print(f'  ✅ {field_name} ({field}): {value}')

        # 显示其他关键信息
        print(f'\n  其他信息:')
        print(f'    - 评审类型: {task.get("reviewType")}')
        print(f'    - 任务状态: {task.get("status")}')
        print(f'    - 项目编号: {task.get("projectNo")}')
        print(f'    - 分组: {task.get("groupType")} - {task.get("groupCode")}')
        print(f'    - 已评分: {task.get("hasScore")}')
        if task.get("totalScore"):
            print(f'    - 评分: {task.get("totalScore")}')

    # 4. 总结
    print('\n' + '='*60)
    print('📊 测试结果总结')
    print('='*60)

    if all_passed:
        print('✅ 所有测试通过！')
        print('\n恭喜！评审任务API增强功能已成功实现：')
        print('  ✓ 专家姓名、职称、单位正确显示')
        print('  ✓ 项目名称正确显示')
        print('  ✓ 医疗机构和参赛者信息完整')
        print('  ✓ 前端可以直接使用这些数据，无需额外查询')
    else:
        print('⚠️  部分测试未通过，请检查：')
        print('\n可能的问题：')
        print('  1. 如果专家姓名显示为"专家X"：')
        print('     → 需要执行 update_expert_names.sql 更新数据库')
        print('  2. 如果字段缺失：')
        print('     → 检查后端代码是否正确部署')
        print('     → 重启应用后重试')

    print('\n' + '='*60)

def main():
    try:
        test_review_tasks_enhancement()
    except KeyboardInterrupt:
        print('\n\n⚠️  测试被用户中断')
    except Exception as e:
        print(f'\n❌ 测试过程中发生异常: {e}')
        import traceback
        traceback.print_exc()

if __name__ == '__main__':
    main()
