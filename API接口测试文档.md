# API端点与测试数据对照表

## 📋 文档说明

本文档提供管理员面板各功能标签页与后端API端点的完整对照关系，以及当前测试数据的预期结果。

**测试环境**: http://localhost:6161
**测试竞赛ID**: 1 (2024年医疗质量管理竞赛)
**测试管理员**: 19000190001 / 123456

---

## 🎯 管理员面板功能对照表

### 1. 报名与分组

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取项目列表 | `/api/admin/projects` | GET | `competitionId=1` | ✅ 有数据 (17个项目) |
| 筛选综合组 | `/api/admin/projects` | GET | `competitionId=1&groupType=comprehensive` | ✅ 有数据 (8个综合组项目) |
| 筛选基层组 | `/api/admin/projects` | GET | `competitionId=1&groupType=basic` | ✅ 有数据 (9个基层组项目) |
| 更新项目分组 | `/api/admin/projects/{id}/group` | PUT | `groupType`, `groupCode` | ✅ 可用 |

**预期数据**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "projectNo": "ZJ2025001",
      "projectName": "品管圈在降低护理不良事件中的应用",
      "institutionId": 1,
      "participantId": 1,
      "groupType": "comprehensive",
      "groupCode": "B1",
      "status": "advanced"
    }
    // ... 共17个项目
  ]
}
```

---

### 2. 书评评委

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取所有评审任务 | `/api/admin/review-tasks` | GET | `competitionId=1` | ✅ 有数据 (10个任务) |
| 筛选书评任务 | `/api/admin/review-tasks` | GET | `competitionId=1&reviewType=review` | ✅ 有数据 (10个书评任务) |
| 筛选面谈任务 | `/api/admin/review-tasks` | GET | `competitionId=1&reviewType=interview` | ✅ 有数据 (0个面谈任务) |
| 筛选决赛任务 | `/api/admin/review-tasks` | GET | `competitionId=1&reviewType=final` | ✅ 有数据 (0个决赛任务) |
| 分配评审任务 | `/api/admin/review-tasks` | POST | `competitionId`, `projectId`, `expertId`, `reviewType` | ✅ 可用 |

**预期数据**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "competitionId": 1,
      "projectId": 1,
      "expertId": 16,
      "reviewType": "review",
      "status": "completed",
      "assignTime": "2025-01-22T09:00:00",
      "confirmTime": "2025-01-22T10:00:00",
      "completeTime": "2025-01-23T14:00:00"
    }
    // ... 共10个任务
  ]
}
```

---

### 3. 审查评分情况

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取已完成评审 | `/api/admin/review-tasks` | GET | `competitionId=1&status=completed` | ✅ 有数据 (10个已完成) |
| 获取待评审 | `/api/admin/review-tasks` | GET | `competitionId=1&status=pending` | ✅ 有数据 (0个待评审) |
| 获取已确认评审 | `/api/admin/review-tasks` | GET | `competitionId=1&status=confirmed` | ✅ 有数据 (0个已确认) |

**说明**:
- 当前测试数据中，所有10个评审任务都已完成
- 可通过 `status` 参数筛选不同状态的任务
- 状态值: `pending` (待评审), `confirmed` (已确认), `completed` (已完成)

---

### 4. 入围管理

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取入围项目列表 | `/api/admin/competitions/1/advancement` | GET | 无 | ✅ 有数据 (5个入围项目) |
| 发布入围结果 | `/api/admin/competitions/1/publish-advancement` | POST | 无 | ✅ 可用 |
| 调整入围状态 | `/api/admin/competitions/1/adjustment` | GET | `projectId`, `isAdvanced` | ✅ 可用 |
| 获取竞赛统计 | `/api/admin/competitions/1/statistics` | GET | 无 | ✅ 有数据 |

**预期数据 - 入围项目**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "projectName": "品管圈在降低护理不良事件中的应用",
      "status": "advanced",
      "groupType": "comprehensive",
      "groupCode": "B1"
    }
    // ... 共5个入围项目
  ]
}
```

**预期数据 - 竞赛统计**:
```json
{
  "code": 200,
  "data": {
    "totalProjects": 17,
    "submittedProjects": 15,
    "draftProjects": 2,
    "advancedProjects": 5
  }
}
```

---

### 5. 面谈分组

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取入围项目 | `/api/admin/projects` | GET | `competitionId=1&status=advanced` | ✅ 有数据 (5个入围项目) |
| 设置面谈分组 | `/api/admin/projects/{id}/group` | PUT | `groupType=interview`, `groupCode` | ✅ 可用 |

**说明**:
- 面谈分组使用与报名分组相同的API端点
- 区别在于 `groupType` 设为 `interview`
- 面谈分组代码示例: I1, I2, I3 等

**请求示例**:
```json
{
  "groupType": "interview",
  "groupCode": "I1"
}
```

---

### 6. 面谈评分情况

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取面谈评审任务 | `/api/admin/review-tasks` | GET | `competitionId=1&reviewType=interview` | ✅ 有数据 (0个面谈任务) |
| 获取面谈统计数据 🆕 | `/api/admin/competitions/{id}/interview-statistics` | GET | 无 | ✅ 新增API |

**预期数据 - 面谈统计**:
```json
{
  "code": 200,
  "data": {
    "totalInterviewTasks": 0,
    "completedInterviews": 0,
    "pendingInterviews": 0,
    "confirmedInterviews": 0,
    "averageScore": null,
    "interviewProjects": 0
  }
}
```

**说明**:
- 使用与书评评委相同的API，通过 `reviewType=interview` 筛选
- 当前测试数据中暂无面谈任务

---

### 7. 决赛分组

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取入围项目 | `/api/admin/projects` | GET | `competitionId=1&status=advanced` | ✅ 有数据 (5个入围项目) |
| 设置决赛分组 | `/api/admin/projects/{id}/group` | PUT | `groupType=final`, `groupCode` | ✅ 可用 |

**说明**:
- 决赛分组使用与报名分组相同的API端点
- 区别在于 `groupType` 设为 `final`
- 决赛分组代码示例: F1, F2, F3 等

**请求示例**:
```json
{
  "groupType": "final",
  "groupCode": "F1"
}
```

---

### 8. 比赛结果公布

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 设置项目奖项 🆕 | `/api/admin/projects/{id}/award` | PUT | `award` | ✅ 新增API |
| 发布最终结果 🆕 | `/api/admin/competitions/{id}/publish-final-results` | POST | 无 | ✅ 新增API |
| 获取竞赛统计 | `/api/admin/competitions/1/statistics` | GET | 无 | ✅ 有数据 |
| 获取所有项目 | `/api/admin/projects` | GET | `competitionId=1` | ✅ 有数据 (17个项目) |
| 获取入围项目 | `/api/admin/competitions/1/advancement` | GET | 无 | ✅ 有数据 (5个入围项目) |
| 管理员仪表板 | `/api/admin/dashboard` | GET | 无 | ✅ 有数据 |

**预期数据 - 设置奖项**:
```json
// 请求
{
  "award": "first"  // 可选值: first, second, third, excellence
}

// 响应
{
  "code": 200,
  "message": "操作成功"
}
```

**预期数据 - 发布最终结果**:
```json
// 成功响应
{
  "code": 200,
  "message": "操作成功"
}

// 失败响应（有项目未设置奖项）
{
  "code": 500,
  "message": "还有 3 个决赛项目未设置奖项，请先完成奖项设置"
}
```

**预期数据 - 管理员仪表板**:
```json
{
  "code": 200,
  "data": {
    "totalProjects": 17,
    "totalTasks": 10,
    "completedTasks": 10,
    "pendingTasks": 0
  }
}
```

---

## 📊 专家面板功能对照表

### 专家评审任务

| 功能 | API端点 | 请求方法 | 必填参数 | 测试数据说明 |
|------|---------|---------|---------|------------|
| 获取我的任务 | `/api/expert/tasks` | GET | 无 (自动识别专家ID) | ✅ 有数据 (专家16: 3个任务) |
| 筛选待评审 | `/api/expert/tasks` | GET | `status=pending` | ✅ 有数据 |
| 筛选已完成 | `/api/expert/tasks` | GET | `status=completed` | ✅ 有数据 |
| 确认任务 | `/api/expert/tasks/{id}/confirm` | POST | 无 | ✅ 可用 |
| 提交评分 | `/api/expert/tasks/{id}/score` | POST | 7个评分字段 | ✅ 可用 |
| 查看评分详情 | `/api/expert/tasks/{id}/detail` | GET | 无 | ✅ 有数据 |
| 专家仪表板 | `/api/expert/dashboard` | GET | 无 | ✅ 有数据 |

**测试账号**:
- 专家1: 13900139001 / 123456 (李明, ID: 16, 3个任务)
- 专家2: 13900139002 / 123456 (王芳, ID: 17, 2个任务)
- 专家3: 13900139003 / 123456 (张伟, ID: 18, 2个任务)

**预期数据 - 专家任务列表**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 10,
      "projectId": 5,
      "projectNo": "ZJ2025005",
      "projectName": "品管圈在提高护理文书书写质量中的应用",
      "institutionId": 5,
      "institutionName": "浙江省人民医院",
      "participantId": 5,
      "participantName": "刘医生",
      "groupType": "basic",
      "groupCode": "A1",
      "status": "completed",
      "assignTime": "2025-01-22T11:00:00",
      "completeTime": "2026-01-26T15:21:01",
      "hasScore": true,
      "totalScore": 600.0
    }
    // ... 共3个任务
  ]
}
```

---

## 🔍 数据验证检查清单

### 后端验证 (已确认 ✅)

- [x] 所有API端点正常返回数据
- [x] 17个项目数据完整 (8个综合组 + 9个基层组)
- [x] 10个评审任务数据完整 (全部已完成)
- [x] 5个入围项目数据正确
- [x] 竞赛统计数据准确
- [x] 专家任务数据包含完整的项目和机构信息
- [x] 所有关联查询 (JOIN) 正常工作
- [x] JWT认证机制正常
- [x] 响应格式统一 (code/message/data)

### 前端集成检查 (需要检查)

- [ ] 是否在所有API调用中传递了 `competitionId=1` 参数
- [ ] 是否正确解析响应数据 (`response.data.data` 而非 `response.data`)
- [ ] 是否正确配置了 `Authorization: Bearer {token}` 请求头
- [ ] 是否正确处理了空数据情况 (如面谈任务为0)
- [ ] 表格列是否与API返回字段匹配

---

## 🚨 常见问题排查

### 问题1: 标签页显示"无数据"

**可能原因**:
1. 缺少 `competitionId` 参数
2. 响应数据解析错误 (使用了 `response.data` 而非 `response.data.data`)
3. Token未正确传递
4. 字段映射错误

**排查步骤**:
```javascript
// 1. 检查请求是否包含必要参数
const response = await axios.get('/api/admin/projects', {
  params: { competitionId: 1 },  // ← 必须传递
  headers: { 'Authorization': `Bearer ${token}` }
});

// 2. 检查响应数据解析
console.log('原始响应:', response.data);
console.log('实际数据:', response.data.data);  // ← 正确的数据位置

// 3. 检查数据是否为空
if (response.data.code === 200 && response.data.data.length > 0) {
  // 有数据
} else {
  console.error('无数据或请求失败');
}
```

### 问题2: 评审任务筛选不生效

**解决方案**:
```javascript
// 书评任务
const reviewTasks = await axios.get('/api/admin/review-tasks', {
  params: {
    competitionId: 1,
    reviewType: 'review'  // ← 必须指定类型
  }
});

// 面谈任务
const interviewTasks = await axios.get('/api/admin/review-tasks', {
  params: {
    competitionId: 1,
    reviewType: 'interview'
  }
});
```

### 问题3: 分组更新失败

**检查请求格式**:
```javascript
// ✅ 正确
await axios.put('/api/admin/projects/1/group', {
  groupType: 'comprehensive',  // 必须是有效值
  groupCode: 'B1'              // 必须非空
});

// ❌ 错误
await axios.put('/api/admin/projects/1/group', {
  groupType: 'invalid',  // 无效的groupType
  groupCode: ''          // 空的groupCode
});
```

---

## 🧪 快速测试脚本

### 测试所有管理员API

```javascript
// 1. 登录
const loginResponse = await axios.post('/api/auth/login', {
  phone: '19000190001',
  password: '123456'
});
const token = loginResponse.data.data.token;
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

// 2. 测试报名与分组
const projects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1 }
});
console.log('项目数量:', projects.data.data.length);  // 应该是 17

// 3. 测试书评评委
const reviewTasks = await axios.get('/api/admin/review-tasks', {
  params: { competitionId: 1 }
});
console.log('任务数量:', reviewTasks.data.data.length);  // 应该是 10

// 4. 测试入围管理
const advancement = await axios.get('/api/admin/competitions/1/advancement');
console.log('入围项目:', advancement.data.data.length);  // 应该是 5

// 5. 测试仪表板
const dashboard = await axios.get('/api/admin/dashboard');
console.log('仪表板数据:', dashboard.data.data);
// 应该显示: { totalProjects: 17, totalTasks: 10, completedTasks: 10, pendingTasks: 0 }
```

---

## 📝 测试工具

### HTML测试工具
- **文件**: [test_admin_panel.html](test_admin_panel.html)
- **功能**: 可视化测试所有管理员API
- **使用**: 直接在浏览器中打开，点击按钮测试

### Python测试脚本
- **文件**: test_admin_apis.py
- **功能**: 自动化测试所有管理员API端点
- **运行**: `python test_admin_apis.py`

---

## 📚 相关文档

- [项目说明报告](项目说明报告.md) - 系统架构和技术栈
- [端到端测试报告](端到端测试报告.md) - 完整测试结果
- [API使用指引](API使用指引.md) - 详细API文档
- [Swagger文档](http://localhost:6161/doc.html) - 在线API文档

---

**文档版本**: v1.0.0
**更新日期**: 2026-01-26
**测试状态**: ✅ 所有后端API已验证通过
