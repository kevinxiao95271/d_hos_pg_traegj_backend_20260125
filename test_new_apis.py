import requests
import json

# 测试新增的API接口
BASE_URL = 'http://localhost:6161'

def login():
    """登录获取token"""
    response = requests.post(f'{BASE_URL}/api/auth/login', json={
        'phone': '19000190001',
        'password': '123456'
    })
    data = response.json()
    if data['code'] == 200:
        token = data['data']['token']
        print('✅ 登录成功')
        return token
    else:
        print('❌ 登录失败:', data)
        return None

def test_interview_statistics(token):
    """测试获取面谈统计数据"""
    print('\n--- 测试: GET /api/admin/competitions/1/interview-statistics ---')
    headers = {'Authorization': f'Bearer {token}'}
    response = requests.get(f'{BASE_URL}/api/admin/competitions/1/interview-statistics',
                           headers=headers)
    data = response.json()
    print(f'响应状态码: {response.status_code}')
    print(f'响应数据: {json.dumps(data, indent=2, ensure_ascii=False)}')

    if data['code'] == 200:
        stats = data['data']
        print(f'✅ 面谈统计获取成功:')
        print(f'   - 面谈任务总数: {stats.get("totalInterviewTasks")}')
        print(f'   - 已完成: {stats.get("completedInterviews")}')
        print(f'   - 待评审: {stats.get("pendingInterviews")}')
        print(f'   - 平均分: {stats.get("averageScore")}')
        return True
    else:
        print(f'❌ 面谈统计获取失败: {data.get("message")}')
        return False

def test_set_award(token, project_id, award):
    """测试设置项目奖项"""
    print(f'\n--- 测试: PUT /api/admin/projects/{project_id}/award ---')
    headers = {'Authorization': f'Bearer {token}'}
    payload = {'award': award}
    response = requests.put(f'{BASE_URL}/api/admin/projects/{project_id}/award',
                           headers=headers,
                           json=payload)
    data = response.json()
    print(f'响应状态码: {response.status_code}')
    print(f'响应数据: {json.dumps(data, indent=2, ensure_ascii=False)}')

    if data['code'] == 200:
        print(f'✅ 项目{project_id}奖项设置成功: {award}')
        return True
    else:
        print(f'❌ 奖项设置失败: {data.get("message")}')
        return False

def test_get_project_with_award(token, project_id):
    """测试查询项目是否包含award字段"""
    print(f'\n--- 验证: 查询项目{project_id}的award字段 ---')
    headers = {'Authorization': f'Bearer {token}'}
    response = requests.get(f'{BASE_URL}/api/admin/projects',
                           params={'competitionId': 1},
                           headers=headers)
    data = response.json()

    if data['code'] == 200:
        projects = data['data']
        target_project = next((p for p in projects if p['id'] == project_id), None)
        if target_project:
            award = target_project.get('award')
            print(f'✅ 项目{project_id}的award字段: {award}')
            return award is not None
        else:
            print(f'❌ 未找到项目{project_id}')
            return False
    else:
        print(f'❌ 查询失败: {data.get("message")}')
        return False

def test_publish_final_results(token, competition_id):
    """测试发布最终结果"""
    print(f'\n--- 测试: POST /api/admin/competitions/{competition_id}/publish-final-results ---')
    headers = {'Authorization': f'Bearer {token}'}
    response = requests.post(f'{BASE_URL}/api/admin/competitions/{competition_id}/publish-final-results',
                            headers=headers,
                            json={})
    data = response.json()
    print(f'响应状态码: {response.status_code}')
    print(f'响应数据: {json.dumps(data, indent=2, ensure_ascii=False)}')

    if data['code'] == 200:
        print(f'✅ 竞赛{competition_id}最终结果发布成功')
        return True
    else:
        print(f'⚠️  最终结果发布: {data.get("message")}')
        return False

def main():
    print('=' * 60)
    print('新增API接口测试')
    print('=' * 60)

    # 登录
    token = login()
    if not token:
        return

    # 测试1: 获取面谈统计
    test_interview_statistics(token)

    # 测试2: 设置项目奖项（项目8是入围项目）
    test_set_award(token, 8, 'first')

    # 测试3: 验证奖项是否设置成功
    test_get_project_with_award(token, 8)

    # 测试4: 设置更多项目的奖项
    test_set_award(token, 5, 'second')
    test_set_award(token, 15, 'third')

    # 测试5: 尝试发布最终结果（可能会失败，因为不是所有决赛项目都设置了奖项）
    test_publish_final_results(token, 1)

    print('\n' + '=' * 60)
    print('测试完成')
    print('=' * 60)
    print('\n提示:')
    print('1. 如果award字段测试失败，请先手动执行 add_award_field.sql')
    print('2. 发布最终结果需要所有决赛项目都设置了奖项')
    print('3. 可以访问 http://localhost:6161/doc.html 查看Swagger文档')

if __name__ == '__main__':
    main()
