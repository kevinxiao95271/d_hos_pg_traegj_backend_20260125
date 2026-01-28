import requests
import json

# 验证补充测试数据的完整性
BASE_URL = 'http://localhost:6161'

def login():
    """登录获取token"""
    response = requests.post(f'{BASE_URL}/api/auth/login', json={
        'phone': '19000190001',
        'password': '123456'
    })
    data = response.json()
    if data['code'] == 200:
        return data['data']['token']
    else:
        print('❌ 登录失败:', data)
        return None

def test_project_coverage(token):
    """测试项目数据覆盖情况"""
    print('\n' + '='*60)
    print('📋 测试项目数据覆盖')
    print('='*60)

    headers = {'Authorization': f'Bearer {token}'}

    # 1. 查询所有项目
    response = requests.get(f'{BASE_URL}/api/admin/projects',
                           params={'competitionId': 1},
                           headers=headers)
    all_projects = response.json()['data']
    print(f'\n✓ 项目总数: {len(all_projects)} 个 (期望: 33个)')

    # 2. 按状态统计
    status_count = {}
    for p in all_projects:
        status = p['status']
        status_count[status] = status_count.get(status, 0) + 1

    print('\n状态分布:')
    status_names = {
        'draft': '草稿',
        'submitted': '已提交',
        'reviewing': '评审中',
        'reviewed': '已评审',
        'advanced': '入围',
        'eliminated': '淘汰'
    }
    for status, count in sorted(status_count.items()):
        name = status_names.get(status, status)
        print(f'  - {name} ({status}): {count}个')

    # 3. 按分组类型统计
    group_count = {}
    for p in all_projects:
        group = p.get('groupType', '未分组')
        group_count[group] = group_count.get(group, 0) + 1

    print('\n分组类型分布:')
    group_names = {
        'basic': '基层组',
        'comprehensive': '综合组',
        'interview': '面谈组',
        'final': '决赛组',
        '未分组': '未分组'
    }
    for group, count in sorted(group_count.items()):
        name = group_names.get(group, group)
        print(f'  - {name} ({group}): {count}个')

    # 4. 统计奖项设置
    award_count = sum(1 for p in all_projects if p.get('award'))
    print(f'\n✓ 已设置奖项的项目: {award_count}个 (期望: 6个)')

    # 5. 列出决赛项目及奖项
    final_projects = [p for p in all_projects if p.get('groupType') == 'final']
    if final_projects:
        print(f'\n决赛项目详情 ({len(final_projects)}个):')
        award_names = {
            'first': '一等奖',
            'second': '二等奖',
            'third': '三等奖',
            'excellence': '优秀奖'
        }
        for p in final_projects:
            award = award_names.get(p.get('award'), '未设置')
            print(f'  - 项目{p["id"]}: {p["projectName"][:20]}... | {p["groupCode"]}组 | {award}')

    return len(all_projects) == 33 and award_count >= 6

def test_review_task_coverage(token):
    """测试评审任务覆盖情况"""
    print('\n' + '='*60)
    print('📝 测试评审任务覆盖')
    print('='*60)

    headers = {'Authorization': f'Bearer {token}'}

    # 查询所有评审任务
    response = requests.get(f'{BASE_URL}/api/admin/review-tasks',
                           params={'competitionId': 1},
                           headers=headers)
    all_tasks = response.json()['data']
    print(f'\n✓ 评审任务总数: {len(all_tasks)}个 (期望: 22个)')

    # 按评审类型和状态统计
    type_status_count = {}
    for task in all_tasks:
        key = f"{task['reviewType']}-{task['status']}"
        type_status_count[key] = type_status_count.get(key, 0) + 1

    print('\n评审任务分布:')
    type_names = {'review': '书评', 'interview': '面谈', 'final': '决赛'}
    status_names = {'pending': '待评审', 'confirmed': '已确认', 'completed': '已完成'}

    for review_type in ['review', 'interview', 'final']:
        type_name = type_names[review_type]
        print(f'\n  {type_name}:')
        for status in ['pending', 'confirmed', 'completed']:
            key = f'{review_type}-{status}'
            count = type_status_count.get(key, 0)
            status_name = status_names[status]
            print(f'    - {status_name}: {count}个')

    return len(all_tasks) >= 20

def test_interview_statistics(token):
    """测试面谈统计功能"""
    print('\n' + '='*60)
    print('📊 测试面谈统计API')
    print('='*60)

    headers = {'Authorization': f'Bearer {token}'}

    response = requests.get(f'{BASE_URL}/api/admin/competitions/1/interview-statistics',
                           headers=headers)
    data = response.json()

    if data['code'] == 200:
        stats = data['data']
        print('\n面谈统计数据:')
        print(f'  - 面谈任务总数: {stats["totalInterviewTasks"]}')
        print(f'  - 已完成: {stats["completedInterviews"]}')
        print(f'  - 待评审: {stats["pendingInterviews"]}')
        print(f'  - 已确认: {stats["confirmedInterviews"]}')
        print(f'  - 平均分: {stats["averageScore"] or "暂无"}')
        print(f'  - 面谈项目数: {stats["interviewProjects"]}')

        # 验证数据
        expected = stats["totalInterviewTasks"] >= 4
        print(f'\n✓ 面谈统计数据正常: {expected}')
        return expected
    else:
        print(f'❌ 获取面谈统计失败: {data}')
        return False

def test_final_results(token):
    """测试决赛结果发布功能"""
    print('\n' + '='*60)
    print('🏆 测试决赛结果发布')
    print('='*60)

    headers = {'Authorization': f'Bearer {token}'}

    # 1. 检查决赛项目
    response = requests.get(f'{BASE_URL}/api/admin/projects',
                           params={'competitionId': 1, 'groupType': 'final'},
                           headers=headers)
    final_projects = response.json()['data']
    print(f'\n✓ 决赛项目数: {len(final_projects)}个 (期望: 6个)')

    # 2. 检查未设置奖项的项目
    unset_projects = [p for p in final_projects if not p.get('award')]
    if unset_projects:
        print(f'\n⚠️  还有{len(unset_projects)}个决赛项目未设置奖项:')
        for p in unset_projects:
            print(f'  - 项目{p["id"]}: {p["projectName"]}')
        return False
    else:
        print('\n✓ 所有决赛项目都已设置奖项')

    # 3. 尝试发布结果
    print('\n尝试发布最终结果...')
    response = requests.post(
        f'{BASE_URL}/api/admin/competitions/1/publish-final-results',
        headers=headers,
        json={}
    )
    data = response.json()

    if data['code'] == 200:
        print('✅ 最终结果发布成功!')
        return True
    else:
        print(f'⚠️  发布结果: {data["message"]}')
        return False

def test_competition_statistics(token):
    """测试竞赛统计"""
    print('\n' + '='*60)
    print('📈 测试竞赛统计')
    print('='*60)

    headers = {'Authorization': f'Bearer {token}'}

    response = requests.get(f'{BASE_URL}/api/admin/competitions/1/statistics',
                           headers=headers)
    data = response.json()

    if data['code'] == 200:
        stats = data['data']
        print('\n竞赛统计数据:')
        print(f'  - 项目总数: {stats["totalProjects"]}')
        print(f'  - 草稿项目: {stats["draftProjects"]}')
        print(f'  - 已提交项目: {stats["submittedProjects"]}')
        print(f'  - 入围项目: {stats["advancedProjects"]}')

        expected = stats["totalProjects"] == 33
        print(f'\n✓ 统计数据正确: {expected}')
        return expected
    else:
        print(f'❌ 获取统计失败: {data}')
        return False

def main():
    print('='*60)
    print('🧪 测试数据覆盖验证工具')
    print('='*60)
    print('\n说明: 此脚本验证 add_complete_test_data.sql 执行后的数据完整性')
    print('前提: 必须先执行 add_award_field.sql 和 add_complete_test_data.sql')

    # 登录
    print('\n🔐 正在登录...')
    token = login()
    if not token:
        return

    # 执行测试
    results = []

    results.append(('项目数据覆盖', test_project_coverage(token)))
    results.append(('评审任务覆盖', test_review_task_coverage(token)))
    results.append(('面谈统计功能', test_interview_statistics(token)))
    results.append(('竞赛统计功能', test_competition_statistics(token)))
    results.append(('决赛结果发布', test_final_results(token)))

    # 测试总结
    print('\n' + '='*60)
    print('📊 测试结果总结')
    print('='*60)

    passed = sum(1 for _, result in results if result)
    total = len(results)

    print(f'\n通过: {passed}/{total}')
    for name, result in results:
        status = '✅ 通过' if result else '❌ 失败'
        print(f'  {status} - {name}')

    if passed == total:
        print('\n🎉 恭喜! 所有测试数据已正确配置!')
    else:
        print('\n⚠️  部分测试未通过，请检查:')
        print('  1. 是否执行了 add_award_field.sql')
        print('  2. 是否执行了 add_complete_test_data.sql')
        print('  3. 是否重启了应用')

    print('\n' + '='*60)

if __name__ == '__main__':
    main()
