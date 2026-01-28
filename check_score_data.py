import requests
import json

"""
检查评分数据的API返回情况
找出总分553那条记录的详细信息
"""

BASE_URL = 'http://localhost:6161'

def check_score_data():
    print('='*80)
    print('[检查] 评分数据完整性')
    print('='*80)

    # 1. 登录
    print('\n步骤1: 登录...')
    try:
        login_res = requests.post(f'{BASE_URL}/api/auth/login', json={
            'phone': '19000190001',
            'password': '123456'
        })

        if login_res.status_code != 200:
            print(f'[ERROR] 登录失败: HTTP {login_res.status_code}')
            return

        login_data = login_res.json()
        if login_data['code'] != 200:
            print(f'[ERROR] 登录失败: {login_data.get("message")}')
            return

        token = login_data['data']['token']
        print(f'[OK] 登录成功')
    except Exception as e:
        print(f'[ERROR] 登录异常: {e}')
        return

    headers = {'Authorization': f'Bearer {token}'}

    # 2. 查询评审任务
    print('\n步骤2: 查询评审任务...')
    try:
        tasks_res = requests.get(f'{BASE_URL}/api/admin/review-tasks',
            params={'competitionId': 1, 'reviewType': 'review'},
            headers=headers
        )

        if tasks_res.status_code != 200:
            print(f'[ERROR] 查询失败: HTTP {tasks_res.status_code}')
            return

        tasks_data = tasks_res.json()
        if tasks_data['code'] != 200:
            print(f'[ERROR] 查询失败: {tasks_data.get("message")}')
            return

        tasks = tasks_data['data']
        print(f'[OK] 查询成功，共 {len(tasks)} 条评审任务')
    except Exception as e:
        print(f'[ERROR] 查询异常: {e}')
        return

    # 3. 查找总分=553的评分记录
    print('\n步骤3: 查找总分=553的评分记录...')
    print('='*80)

    found = False
    for task in tasks:
        if task.get('totalScore') == 553.0 or task.get('totalScore') == 553:
            found = True
            print(f'\n[找到] 总分553的记录:')
            print(f'  任务ID: {task.get("id")}')
            print(f'  项目名称: {task.get("projectName")}')
            print(f'  专家姓名: {task.get("expertName")}')
            print(f'  评分状态: hasScore={task.get("hasScore")}, totalScore={task.get("totalScore")}')
            print()
            print(f'  完整数据 (JSON格式):')
            print(json.dumps(task, indent=2, ensure_ascii=False))
            break

    if not found:
        print('[提示] 未找到总分为553的记录')
        print('\n所有任务的评分情况:')
        print('-'*80)
        for i, task in enumerate(tasks[:10], 1):  # 显示前10条
            print(f'{i}. 任务ID={task.get("id")}, 项目={task.get("projectName")[:20]}..., '
                  f'专家={task.get("expertName")}, hasScore={task.get("hasScore")}, '
                  f'totalScore={task.get("totalScore")}')

    # 4. 检查是否有其他接口可以获取详细评分
    print('\n' + '='*80)
    print('[建议] 检查专家评审详情接口')
    print('='*80)
    print('\n如果管理员接口不返回详细分值，可能需要：')
    print('1. 查看专家端的评审详情接口: GET /api/expert/tasks/{taskId}/detail')
    print('2. 检查AdminServiceImpl.getReviewTasks()方法是否查询了review_score表的细分字段')
    print('3. 检查ReviewTaskVO是否包含所有细分分值字段')

if __name__ == '__main__':
    check_score_data()
