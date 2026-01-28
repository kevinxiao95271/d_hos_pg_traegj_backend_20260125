#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
测试管理员API - 检查各个标签页的数据
"""

import requests
import json

BASE_URL = "http://localhost:6161"

print("=" * 70)
print("  Test Admin Panel APIs")
print("=" * 70)

# 1. 登录为管理员
print("\n=== 1. Login as Admin ===")
response = requests.post(f"{BASE_URL}/api/auth/login", json={
    "phone": "19000190001",  # 管理员账号
    "password": "123456"
})

if response.status_code != 200:
    print(f"Login failed: {response.status_code}")
    print(response.text)
    exit(1)

token = response.json()['data']['token']
print(f"Login successful!")

headers = {"Authorization": f"Bearer {token}"}
competition_id = 1

# 2. 获取项目列表（报名与分组）
print("\n=== 2. Projects List (Registration & Grouping) ===")
response = requests.get(f"{BASE_URL}/api/admin/projects",
                       params={"competitionId": competition_id},
                       headers=headers)
if response.status_code == 200:
    projects = response.json().get('data', [])
    print(f"Total Projects: {len(projects)}")
    if projects:
        print(f"Sample Project:")
        p = projects[0]
        print(f"  - ID: {p.get('id')}")
        print(f"  - Name: {p.get('projectName', 'N/A')}")
        print(f"  - Group: {p.get('groupType', 'N/A')} - {p.get('groupCode', 'N/A')}")
        print(f"  - Status: {p.get('status', 'N/A')}")
else:
    print(f"Failed: {response.status_code}")
    print(response.text[:200])

# 3. 获取评审任务列表（书评评委）
print("\n=== 3. Review Tasks (Review Committee) ===")
response = requests.get(f"{BASE_URL}/api/admin/review-tasks",
                       params={
                           "competitionId": competition_id,
                           "reviewType": "review"
                       },
                       headers=headers)
if response.status_code == 200:
    tasks = response.json().get('data', [])
    print(f"Total Review Tasks: {len(tasks)}")
    if tasks:
        print(f"Sample Task:")
        t = tasks[0]
        print(f"  - Task ID: {t.get('id')}")
        print(f"  - Project ID: {t.get('projectId')}")
        print(f"  - Expert ID: {t.get('expertId')}")
        print(f"  - Status: {t.get('status')}")
else:
    print(f"Failed: {response.status_code}")

# 4. 获取审查评分情况
print("\n=== 4. Review Scores ===")
response = requests.get(f"{BASE_URL}/api/admin/review-tasks",
                       params={
                           "competitionId": competition_id,
                           "status": "completed"
                       },
                       headers=headers)
if response.status_code == 200:
    completed_tasks = response.json().get('data', [])
    print(f"Completed Review Tasks: {len(completed_tasks)}")
else:
    print(f"Failed: {response.status_code}")

# 5. 获取入围管理
print("\n=== 5. Advancement Management ===")
response = requests.get(f"{BASE_URL}/api/admin/competitions/{competition_id}/advancement",
                       headers=headers)
if response.status_code == 200:
    advanced = response.json().get('data', [])
    print(f"Advanced Projects: {len(advanced)}")
    if advanced:
        print(f"Sample Advanced Project:")
        a = advanced[0]
        print(f"  - ID: {a.get('id')}")
        print(f"  - Name: {a.get('projectName', 'N/A')}")
        print(f"  - Status: {a.get('status', 'N/A')}")
else:
    print(f"Failed: {response.status_code}")

# 6. 获取竞赛统计
print("\n=== 6. Competition Statistics ===")
response = requests.get(f"{BASE_URL}/api/admin/competitions/{competition_id}/statistics",
                       headers=headers)
if response.status_code == 200:
    stats = response.json().get('data', {})
    print(f"Statistics:")
    for key, value in stats.items():
        print(f"  - {key}: {value}")
else:
    print(f"Failed: {response.status_code}")

# 7. 获取管理员仪表板
print("\n=== 7. Admin Dashboard ===")
response = requests.get(f"{BASE_URL}/api/admin/dashboard",
                       headers=headers)
if response.status_code == 200:
    dashboard = response.json().get('data', {})
    print(f"Dashboard Data:")
    for key, value in dashboard.items():
        print(f"  - {key}: {value}")
else:
    print(f"Failed: {response.status_code}")

print("\n" + "=" * 70)
print("  Test Complete")
print("=" * 70)

print("\n=== Summary ===")
print("Check which tabs have data and which don't.")
print("If any tab shows 0 items, that means:")
print("1. No data in database for that category")
print("2. Or the API implementation returns empty results")
