#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
评审专家API完整测试脚本
验证所有评审专家相关的API接口
"""

import requests
import json

BASE_URL = "http://localhost:6161"

def print_section(title):
    """打印分节标题"""
    print("\n" + "=" * 60)
    print(f"  {title}")
    print("=" * 60)

def print_result(method, path, status_code, success=True):
    """打印API调用结果"""
    icon = "[OK]" if success else "[FAIL]"
    print(f"{icon} {method} {path} - HTTP {status_code}")

def test_expert_login():
    """测试专家登录"""
    print_section("1. 专家登录测试")

    experts = [
        ("13900139001", "李明", 16, 3),
        ("13900139003", "张伟", 18, 2),
    ]

    tokens = {}

    for phone, name, expert_id, task_count in experts:
        print(f"\n登录专家: {name} ({phone})")
        url = f"{BASE_URL}/api/auth/login"
        data = {"phone": phone, "password": "123456"}

        try:
            response = requests.post(url, json=data)
            if response.status_code == 200:
                result = response.json()
                token = result.get('data', {}).get('token')
                tokens[expert_id] = token
                print_result("POST", "/api/auth/login", 200, True)
                print(f"  Token: {token[:50]}...")
                print(f"  Expected tasks: {task_count}")
            else:
                print_result("POST", "/api/auth/login", response.status_code, False)
                print(f"  Response: {response.text}")
        except Exception as e:
            print(f"  Error: {e}")

    return tokens

def test_get_my_tasks(token, expert_name):
    """测试获取我的任务列表"""
    print_section(f"2. 获取 {expert_name} 的任务列表")

    url = f"{BASE_URL}/api/expert/tasks"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        # 获取所有任务
        print("\n2.1 获取所有任务")
        response = requests.get(url, headers=headers)
        if response.status_code == 200:
            result = response.json()
            tasks = result.get('data', [])
            print_result("GET", "/api/expert/tasks", 200, True)
            print(f"  Total tasks: {len(tasks)}")
            for task in tasks:
                print(f"    - Task ID: {task['id']}, Project: {task['projectId']}, Status: {task['status']}")

            # 按状态筛选
            for status in ['pending', 'confirmed', 'completed']:
                print(f"\n2.2 获取 {status} 状态的任务")
                response = requests.get(f"{url}?status={status}", headers=headers)
                if response.status_code == 200:
                    result = response.json()
                    filtered_tasks = result.get('data', [])
                    print_result("GET", f"/api/expert/tasks?status={status}", 200, True)
                    print(f"  Count: {len(filtered_tasks)}")

            return tasks
        else:
            print_result("GET", "/api/expert/tasks", response.status_code, False)
            print(f"  Response: {response.text}")
            return []
    except Exception as e:
        print(f"  Error: {e}")
        return []

def test_get_review_detail(token, task_id):
    """测试获取评审详情"""
    print(f"\n3. 获取任务 {task_id} 的评审详情")

    url = f"{BASE_URL}/api/expert/tasks/{task_id}/detail"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        response = requests.get(url, headers=headers)
        if response.status_code == 200:
            result = response.json()
            detail = result.get('data')
            print_result("GET", f"/api/expert/tasks/{task_id}/detail", 200, True)
            if detail:
                print(f"  Has score: YES")
                print(f"  Total score: {detail.get('totalScore')}")
                print(f"  Review time: {detail.get('reviewTime')}")
            else:
                print(f"  Has score: NO (not reviewed yet)")
        else:
            print_result("GET", f"/api/expert/tasks/{task_id}/detail", response.status_code, False)
    except Exception as e:
        print(f"  Error: {e}")

def test_get_task_project(token, task_id):
    """测试获取任务对应的项目"""
    print(f"\n4. 获取任务 {task_id} 对应的项目信息")

    url = f"{BASE_URL}/api/expert/tasks/{task_id}/project"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        response = requests.get(url, headers=headers)
        if response.status_code == 200:
            result = response.json()
            project_info = result.get('data', {})
            print_result("GET", f"/api/expert/tasks/{task_id}/project", 200, True)
            print(f"  Project ID: {project_info.get('projectId')}")
            print(f"  Task info: {project_info.get('task')}")
        else:
            print_result("GET", f"/api/expert/tasks/{task_id}/project", response.status_code, False)
    except Exception as e:
        print(f"  Error: {e}")

def test_confirm_task(token, task_id):
    """测试确认任务"""
    print(f"\n5. 确认接收任务 {task_id}")

    url = f"{BASE_URL}/api/expert/tasks/{task_id}/confirm"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        response = requests.post(url, headers=headers)
        if response.status_code == 200:
            print_result("POST", f"/api/expert/tasks/{task_id}/confirm", 200, True)
            print("  Task confirmed successfully")
        else:
            print_result("POST", f"/api/expert/tasks/{task_id}/confirm", response.status_code, False)
            print(f"  Response: {response.text}")
    except Exception as e:
        print(f"  Error: {e}")

def test_submit_score(token, task_id):
    """测试提交评分"""
    print(f"\n6. 为任务 {task_id} 提交评分")

    url = f"{BASE_URL}/api/expert/tasks/{task_id}/score"
    headers = {"Authorization": f"Bearer {token}"}

    score_data = {
        "planScore": 85.0,
        "problemScore": 88.0,
        "actionScore": 82.0,
        "successScore": 90.0,
        "reviewScore": 87.0,
        "operationScore": 85.0,
        "materialScore": 83.0,
        "highlights": "项目设计合理，实施效果显著，数据分析充分",
        "shortcomings": "部分细节描述不够详细，建议加强过程管控"
    }

    try:
        response = requests.post(url, json=score_data, headers=headers)
        if response.status_code == 200:
            print_result("POST", f"/api/expert/tasks/{task_id}/score", 200, True)
            print("  Score submitted successfully")
            print(f"  Total score: {sum([v for k, v in score_data.items() if 'Score' in k])}")
        else:
            print_result("POST", f"/api/expert/tasks/{task_id}/score", response.status_code, False)
            print(f"  Response: {response.text}")
    except Exception as e:
        print(f"  Error: {e}")

def test_get_dashboard(token, expert_name):
    """测试获取专家仪表板"""
    print_section(f"7. 获取 {expert_name} 的仪表板")

    url = f"{BASE_URL}/api/expert/dashboard"
    headers = {"Authorization": f"Bearer {token}"}

    try:
        response = requests.get(url, headers=headers)
        if response.status_code == 200:
            result = response.json()
            dashboard = result.get('data', {})
            print_result("GET", "/api/expert/dashboard", 200, True)
            print(f"  Total tasks: {dashboard.get('totalTasks')}")
            print(f"  Pending tasks: {dashboard.get('pendingTasks')}")
            print(f"  Completed tasks: {dashboard.get('completedTasks')}")
        else:
            print_result("GET", "/api/expert/dashboard", response.status_code, False)
    except Exception as e:
        print(f"  Error: {e}")

def main():
    print("=" * 60)
    print("  评审专家API完整测试")
    print("=" * 60)

    # 1. 登录获取token
    tokens = test_expert_login()

    if not tokens:
        print("\nLogin failed, cannot continue testing")
        return 1

    # 测试专家16（李明）- 有3个任务
    expert_16_token = tokens.get(16)
    if expert_16_token:
        tasks = test_get_my_tasks(expert_16_token, "李明")

        if tasks:
            # 测试已完成任务的评审详情（应该有评分）
            completed_tasks = [t for t in tasks if t['status'] == 'completed']
            if completed_tasks:
                test_get_review_detail(expert_16_token, completed_tasks[0]['id'])

            # 测试未完成任务的评审详情（应该返回null）
            pending_tasks = [t for t in tasks if t['status'] in ['pending', 'confirmed']]
            if pending_tasks:
                test_get_review_detail(expert_16_token, pending_tasks[0]['id'])
                test_get_task_project(expert_16_token, pending_tasks[0]['id'])

        test_get_dashboard(expert_16_token, "李明")

    # 测试专家18（张伟）- 有2个任务
    expert_18_token = tokens.get(18)
    if expert_18_token:
        print_section("测试专家18（张伟）的完整评审流程")
        tasks = test_get_my_tasks(expert_18_token, "张伟")

        if tasks:
            # 找一个pending状态的任务进行完整流程测试
            pending_tasks = [t for t in tasks if t['status'] == 'pending']
            if pending_tasks:
                task_id = pending_tasks[0]['id']
                print(f"\n使用任务 {task_id} 进行完整流程测试")

                # 1. 获取项目信息
                test_get_task_project(expert_18_token, task_id)

                # 2. 确认任务
                test_confirm_task(expert_18_token, task_id)

                # 3. 提交评分
                test_submit_score(expert_18_token, task_id)

                # 4. 查看提交后的评分
                test_get_review_detail(expert_18_token, task_id)
            else:
                print("\n  No pending tasks available for full workflow test")

        test_get_dashboard(expert_18_token, "张伟")

    print("\n" + "=" * 60)
    print("  测试完成")
    print("=" * 60)

    print("\n总结:")
    print("1. 所有评审专家API路径为: /api/expert/*")
    print("2. 评审流程: pending -> confirm -> submit score -> completed")
    print("3. 未评分的任务调用 /detail 会返回 data: null（正常行为）")
    print("4. 前端不应使用 /api/reviews/* 路径，应使用 /api/expert/*")

    return 0

if __name__ == "__main__":
    import sys
    sys.exit(main())
