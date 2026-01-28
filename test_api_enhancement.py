import requests
import json
import sys

"""
评审任务API增强测试脚本（无emoji版本）
测试新增的专家信息字段是否正确返回
"""

BASE_URL = 'http://localhost:6161'

def test_review_tasks_enhancement():
    print('='*80)
    print('[TEST] Review Task API Enhancement Test')
    print('='*80)

    # 1. 登录
    print('\nStep 1: Login...')
    try:
        login_res = requests.post(f'{BASE_URL}/api/auth/login', json={
            'phone': '19000190001',
            'password': '123456'
        })

        if login_res.status_code != 200:
            print(f'[ERROR] Login failed: HTTP {login_res.status_code}')
            return False

        login_data = login_res.json()
        if login_data['code'] != 200:
            print(f'[ERROR] Login failed: {login_data.get("message", "Unknown error")}')
            return False

        token = login_data['data']['token']
        print(f'[OK] Login successful, Token: {token[:20]}...')
    except Exception as e:
        print(f'[ERROR] Login exception: {e}')
        return False

    headers = {'Authorization': f'Bearer {token}'}

    # 2. 查询评审任务
    print('\nStep 2: Query review tasks...')
    try:
        tasks_res = requests.get(f'{BASE_URL}/api/admin/review-tasks',
            params={
                'competitionId': 1,
                'reviewType': 'review'
            },
            headers=headers
        )

        if tasks_res.status_code != 200:
            print(f'[ERROR] Query failed: HTTP {tasks_res.status_code}')
            return False

        tasks_data = tasks_res.json()
        if tasks_data['code'] != 200:
            print(f'[ERROR] Query failed: {tasks_data.get("message", "Unknown error")}')
            return False

        tasks = tasks_data['data']
        print(f'[OK] Query successful, found {len(tasks)} review tasks')
    except Exception as e:
        print(f'[ERROR] Query exception: {e}')
        return False

    # 3. 验证字段完整性
    print('\nStep 3: Verify field completeness...')
    print('='*80)

    if not tasks:
        print('[WARNING] No review tasks found, please execute test data SQL first')
        return False

    required_fields = {
        'expertName': 'Expert Name',
        'expertTitle': 'Expert Title',
        'expertOrganization': 'Expert Organization',
        'projectName': 'Project Name',
        'institutionName': 'Institution Name',
        'participantName': 'Participant Name'
    }

    all_passed = True

    for i, task in enumerate(tasks[:3], 1):  # 检查前3个任务
        print(f'\nTask {i}: ID={task.get("id")}')
        print('-'*80)

        # 检查必需字段
        for field, field_name in required_fields.items():
            value = task.get(field)
            if value is None:
                print(f'  [FAIL] {field_name} ({field}): Missing')
                all_passed = False
            elif isinstance(value, str) and value.startswith('Expert') and field == 'expertName':
                print(f'  [WARN] {field_name} ({field}): "{value}" (Still showing test name)')
                # 如果是英文的Expert，可能是数据库字段名问题
                all_passed = False
            elif isinstance(value, str) and '\u4e13\u5bb6' in value and field == 'expertName':  # 包含"专家"
                print(f'  [WARN] {field_name} ({field}): "{value}" (Need to execute SQL update)')
                all_passed = False
            else:
                # 尝试打印，如果有编码问题就显示字段长度
                try:
                    print(f'  [OK] {field_name} ({field}): {value}')
                except UnicodeEncodeError:
                    print(f'  [OK] {field_name} ({field}): <{len(str(value))} chars>')

        # 显示其他关键信息
        print(f'\n  Other Info:')
        print(f'    - Review Type: {task.get("reviewType")}')
        print(f'    - Task Status: {task.get("status")}')
        print(f'    - Project No: {task.get("projectNo")}')
        print(f'    - Group: {task.get("groupType")} - {task.get("groupCode")}')
        print(f'    - Has Score: {task.get("hasScore")}')
        if task.get("totalScore"):
            print(f'    - Score: {task.get("totalScore")}')

    # 4. 总结
    print('\n' + '='*80)
    print('[SUMMARY] Test Results')
    print('='*80)

    if all_passed:
        print('[SUCCESS] All tests passed!')
        print('\nCongratulations! Review Task API enhancement is working:')
        print('  + Expert name, title, organization displayed correctly')
        print('  + Project name displayed correctly')
        print('  + Institution and participant info complete')
        print('  + Frontend can use these data directly without extra queries')
    else:
        print('[WARNING] Some tests did not pass, please check:')
        print('\nPossible issues:')
        print('  1. If expert names show as "ExpertX" or contain Chinese "zhuan jia":')
        print('     -> Need to execute update_expert_names.sql to update database')
        print('  2. If fields are missing:')
        print('     -> Check if backend code is correctly deployed')
        print('     -> Restart application and retry')

    print('\n' + '='*80)
    return all_passed

def main():
    try:
        success = test_review_tasks_enhancement()
        sys.exit(0 if success else 1)
    except KeyboardInterrupt:
        print('\n\n[INFO] Test interrupted by user')
        sys.exit(1)
    except Exception as e:
        print(f'\n[ERROR] Test exception: {e}')
        import traceback
        traceback.print_exc()
        sys.exit(1)

if __name__ == '__main__':
    main()
