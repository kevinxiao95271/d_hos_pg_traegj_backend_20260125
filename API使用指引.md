# API使用指引

## 📚 文档说明

本文档提供医疗品管竞赛系统所有API的快速参考和使用示例。

### 基础信息
- **Base URL**: http://localhost:6161
- **认证方式**: JWT Bearer Token
- **Content-Type**: application/json
- **Swagger文档**: http://localhost:6161/doc.html

---

## 🔐 1. 认证API

### 1.1 用户登录
```
POST /api/auth/login
```

**请求体**:
```json
{
  "phone": "手机号",
  "password": "密码"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "tokenType": "Bearer",
    "token": "eyJhbGciOiJIUzUxMiJ9..."
  }
}
```

**示例**:
```javascript
const response = await axios.post('/api/auth/login', {
  phone: '19000190001',
  password: '123456'
});
const token = response.data.data.token;
```

### 1.2 获取当前用户信息
```
GET /api/auth/me
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 21,
    "phone": "19000190001",
    "name": "系统管理员",
    "role": "admin"
  }
}
```

---

## 👤 2. 参赛者API

### 2.1 报名参赛
```
POST /api/projects/register
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "competitionId": 1,
  "projectName": "项目名称"
}
```

### 2.2 查看我的项目
```
GET /api/projects/my
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "projectNo": "ZJ2025001",
      "projectName": "项目名称",
      "status": "submitted",
      "registrationTime": "2025-01-20T10:00:00"
    }
  ]
}
```

### 2.3 查看竞赛列表
```
GET /api/competitions/available
```

**响应**: 可报名的竞赛列表

---

## 🎓 3. 评审专家API

### 3.1 获取我的评审任务
```
GET /api/expert/tasks
Authorization: Bearer {token}
```

**可选参数**:
- `status`: pending | confirmed | completed

**响应**:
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
  ]
}
```

**示例**:
```javascript
// 获取所有任务
const allTasks = await axios.get('/api/expert/tasks', {
  headers: { 'Authorization': `Bearer ${token}` }
});

// 只获取待评审任务
const pendingTasks = await axios.get('/api/expert/tasks?status=pending', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 3.2 确认接收评审任务
```
POST /api/expert/tasks/{taskId}/confirm
Authorization: Bearer {token}
```

**示例**:
```javascript
await axios.post('/api/expert/tasks/7/confirm', {}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 3.3 提交评审评分
```
POST /api/expert/tasks/{taskId}/score
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "planScore": 85.0,
  "problemScore": 88.0,
  "actionScore": 82.0,
  "successScore": 90.0,
  "reviewScore": 87.0,
  "operationScore": 85.0,
  "materialScore": 83.0,
  "highlights": "项目设计合理，实施效果显著",
  "shortcomings": "部分细节需要改进"
}
```

**字段说明**:
- `planScore`: 计划拟定得分 (0-100，必填)
- `problemScore`: 问题分析得分 (0-100，必填)
- `actionScore`: 对策实施得分 (0-100，必填)
- `successScore`: 成功表现得分 (0-100，必填)
- `reviewScore`: 检讨得分 (0-100，必填)
- `operationScore`: 整体运作得分 (0-100，必填)
- `materialScore`: 资料呈现得分 (0-100，必填)
- `highlights`: 亮点评价 (可选)
- `shortcomings`: 不足之处 (可选)

**示例**:
```javascript
await axios.post('/api/expert/tasks/7/score', {
  planScore: 85,
  problemScore: 88,
  actionScore: 82,
  successScore: 90,
  reviewScore: 87,
  operationScore: 85,
  materialScore: 83,
  highlights: "项目设计合理",
  shortcomings: "细节需改进"
}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 3.4 查看评审详情
```
GET /api/expert/tasks/{taskId}/detail
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "taskId": 1,
    "projectId": 1,
    "expertId": 16,
    "totalScore": 600.0,
    "planScore": 85.0,
    "problemScore": 88.0,
    "actionScore": 82.0,
    "successScore": 90.0,
    "reviewScore": 87.0,
    "operationScore": 85.0,
    "materialScore": 83.0,
    "highlights": "项目设计合理",
    "shortcomings": "细节需改进",
    "reviewTime": "2026-01-26T15:21:01"
  }
}
```

**注意**: 如果任务还未评分，返回 `data: null`

### 3.5 获取专家仪表板
```
GET /api/expert/dashboard
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "totalTasks": 3,
    "pendingTasks": 0,
    "completedTasks": 3
  }
}
```

---

## 🏢 4. 管理员/赛事组委会API

### 4.1 报名与分组

#### 4.1.1 获取项目列表
```
GET /api/admin/projects?competitionId={竞赛ID}
Authorization: Bearer {token}
```

**可选参数**:
- `competitionId`: 竞赛ID (必填)
- `groupType`: basic | comprehensive
- `groupCode`: A1 | A2 | B1 | B2 等
- `institutionName`: 机构名称（模糊搜索）
- `projectName`: 项目名称（模糊搜索）

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "projectNo": "ZJ2025001",
      "projectName": "项目名称",
      "institutionId": 1,
      "participantId": 1,
      "groupType": "comprehensive",
      "groupCode": "B1",
      "status": "advanced",
      "registrationTime": "2025-01-20T10:00:00"
    }
    // ... 共17个项目
  ]
}
```

**示例**:
```javascript
// 获取所有项目
const allProjects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1 },
  headers: { 'Authorization': `Bearer ${token}` }
});

// 只获取基层组项目
const basicProjects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, groupType: 'basic' },
  headers: { 'Authorization': `Bearer ${token}` }
});

// 搜索项目
const searchResults = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, projectName: '品管圈' },
  headers: { 'Authorization': `Bearer ${token}` }
});
```

#### 4.1.2 更新项目分组
```
PUT /api/admin/projects/{projectId}/group
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "groupType": "comprehensive",
  "groupCode": "B1"
}
```

**示例**:
```javascript
await axios.put('/api/admin/projects/1/group', {
  groupType: 'comprehensive',
  groupCode: 'B1'
}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 4.2 书评评委

#### 4.2.1 获取评审任务列表
```
GET /api/admin/review-tasks?competitionId={竞赛ID}
Authorization: Bearer {token}
```

**可选参数**:
- `competitionId`: 竞赛ID (必填)
- `reviewType`: review | interview | final
- `status`: pending | confirmed | completed

**响应**:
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

**示例**:
```javascript
// 获取所有书评任务
const reviewTasks = await axios.get('/api/admin/review-tasks', {
  params: { competitionId: 1, reviewType: 'review' },
  headers: { 'Authorization': `Bearer ${token}` }
});

// 获取已完成的任务
const completedTasks = await axios.get('/api/admin/review-tasks', {
  params: { competitionId: 1, status: 'completed' },
  headers: { 'Authorization': `Bearer ${token}` }
});
```

#### 4.2.2 分配评审任务
```
POST /api/admin/review-tasks
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "competitionId": 1,
  "projectId": 1,
  "expertId": 16,
  "reviewType": "review"
}
```

**示例**:
```javascript
await axios.post('/api/admin/review-tasks', {
  competitionId: 1,
  projectId: 1,
  expertId: 16,
  reviewType: 'review'
}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 4.3 入围管理

#### 4.3.1 获取入围项目列表
```
GET /api/admin/competitions/{competitionId}/advancement
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "projectName": "项目名称",
      "status": "advanced",
      "groupType": "comprehensive",
      "groupCode": "B1"
    }
    // ... 共5个入围项目
  ]
}
```

#### 4.3.2 发布入围结果
```
POST /api/admin/competitions/{competitionId}/publish-advancement
Authorization: Bearer {token}
```

#### 4.3.3 调整入围状态
```
GET /api/admin/competitions/{competitionId}/adjustment?projectId={项目ID}&isAdvanced={true|false}
Authorization: Bearer {token}
```

**示例**:
```javascript
// 将项目5设为入围
await axios.get('/api/admin/competitions/1/adjustment', {
  params: { projectId: 5, isAdvanced: true },
  headers: { 'Authorization': `Bearer ${token}` }
});

// 取消项目5的入围状态
await axios.get('/api/admin/competitions/1/adjustment', {
  params: { projectId: 5, isAdvanced: false },
  headers: { 'Authorization': `Bearer ${token}` }
});
```

### 4.4 面谈分组

使用项目分组API，将groupType设为 `interview`:

```
PUT /api/admin/projects/{projectId}/group
```

**请求体**:
```json
{
  "groupType": "interview",
  "groupCode": "I1"
}
```

### 4.5 面谈评分情况

#### 4.5.1 获取面谈评审任务
```
GET /api/admin/review-tasks?competitionId=1&reviewType=interview
Authorization: Bearer {token}
```

#### 4.5.2 获取面谈统计数据 🆕
```
GET /api/admin/competitions/{competitionId}/interview-statistics
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "totalInterviewTasks": 10,
    "completedInterviews": 8,
    "pendingInterviews": 1,
    "confirmedInterviews": 1,
    "averageScore": 625.5,
    "interviewProjects": 5
  }
}
```

**字段说明**:
- `totalInterviewTasks`: 面谈任务总数
- `completedInterviews`: 已完成面谈数
- `pendingInterviews`: 待评审面谈数
- `confirmedInterviews`: 已确认面谈数
- `averageScore`: 平均分（只统计已完成的）
- `interviewProjects`: 有面谈任务的项目数

**示例**:
```javascript
const stats = await axios.get('/api/admin/competitions/1/interview-statistics', {
  headers: { 'Authorization': `Bearer ${token}` }
});
console.log('面谈统计:', stats.data.data);
```

### 4.6 决赛分组

使用项目分组API，将groupType设为 `final`:

```
PUT /api/admin/projects/{projectId}/group
```

**请求体**:
```json
{
  "groupType": "final",
  "groupCode": "F1"
}
```

### 4.7 比赛结果公布

#### 4.7.1 设置项目奖项 🆕
```
PUT /api/admin/projects/{projectId}/award
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "award": "first"
}
```

**奖项类型**:
- `first` - 一等奖
- `second` - 二等奖
- `third` - 三等奖
- `excellence` - 优秀奖

**响应**:
```json
{
  "code": 200,
  "message": "操作成功"
}
```

**示例**:
```javascript
// 设置项目1为一等奖
await axios.put('/api/admin/projects/1/award', {
  award: 'first'
}, {
  headers: { 'Authorization': `Bearer ${token}` }
});

// 设置项目2为二等奖
await axios.put('/api/admin/projects/2/award', {
  award: 'second'
}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

#### 4.7.2 发布最终结果 🆕
```
POST /api/admin/competitions/{competitionId}/publish-final-results
Authorization: Bearer {token}
```

**功能说明**:
- 校验所有决赛项目是否都已设置奖项
- 将竞赛状态更新为 `completed`
- 如果有未设置奖项的项目，返回错误提示

**响应**:
```json
{
  "code": 200,
  "message": "操作成功"
}
```

**错误示例**:
```json
{
  "code": 500,
  "message": "还有 3 个决赛项目未设置奖项，请先完成奖项设置"
}
```

**示例**:
```javascript
// 发布竞赛1的最终结果
await axios.post('/api/admin/competitions/1/publish-final-results', {}, {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

#### 4.7.3 获取竞赛统计
```
GET /api/admin/competitions/{competitionId}/statistics
Authorization: Bearer {token}
```

**响应**:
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

#### 4.7.2 获取管理员仪表板
```
GET /api/admin/dashboard
Authorization: Bearer {token}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "totalProjects": 17,
    "totalTasks": 10,
    "completedTasks": 8,
    "pendingTasks": 2
  }
}
```

---

## 🏥 5. 机构管理API

### 5.1 获取机构列表
```
GET /api/institutions
Authorization: Bearer {token}
```

**可选参数**:
- `name`: 机构名称（模糊搜索）
- `level`: 医院等级
- `type`: 机构类型
- `province`: 省份

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "code": "ORG001",
      "name": "浙江大学医学院附属第二医院",
      "level": "三级甲等",
      "type": "综合医院",
      "province": "浙江省",
      "city": "杭州市"
    }
    // ... 共15个机构
  ]
}
```

---

## 👥 6. 用户管理API

### 6.1 获取用户列表
```
GET /api/users
Authorization: Bearer {token}
```

**可选参数**:
- `role`: participant | expert | organizer | admin
- `name`: 姓名（模糊搜索）
- `phone`: 手机号（模糊搜索）

### 6.2 创建用户
```
POST /api/users
Authorization: Bearer {token}
```

**请求体**:
```json
{
  "phone": "13999999999",
  "name": "张三",
  "role": "participant",
  "institutionId": 1
}
```

**注意**: 密码默认为 `123456`，BCrypt加密

---

## 🔔 7. 通知管理API

### 7.1 获取我的通知
```
GET /api/notifications
Authorization: Bearer {token}
```

**可选参数**:
- `unreadOnly`: true | false

### 7.2 获取未读数量
```
GET /api/notifications/unread-count
Authorization: Bearer {token}
```

**注意**: 通知模块基础接口已实现，具体功能待完善

---

## 📊 8. 响应格式说明

### 8.1 标准响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {...}
}
```

### 8.2 状态码说明
- `200`: 成功
- `400`: 请求参数错误
- `401`: 未授权（Token无效或过期）
- `403`: 无权限
- `404`: 资源不存在
- `500`: 服务器错误

### 8.3 前端解析响应
```javascript
// ✅ 正确
const actualData = response.data.data;

// ❌ 错误
const actualData = response.data;
```

---

## 🔑 9. 认证说明

### 9.1 请求头格式
```
Authorization: Bearer {token}
Content-Type: application/json
```

### 9.2 获取Token
```javascript
// 登录获取Token
const response = await axios.post('/api/auth/login', {
  phone: '19000190001',
  password: '123456'
});
const token = response.data.data.token;

// 保存Token
localStorage.setItem('token', token);
```

### 9.3 使用Token
```javascript
// 方式1: 每次请求手动添加
axios.get('/api/admin/projects', {
  params: { competitionId: 1 },
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

// 方式2: 配置默认请求头（推荐）
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
```

---

## 🧪 10. 测试账号

### 测试账号列表
| 角色 | 手机号 | 密码 | ID | 说明 |
|------|--------|------|----|----|
| 管理员 | 19000190001 | 123456 | 21 | 系统管理员 |
| 专家 | 13900139001 | 123456 | 16 | 李明，3个任务 |
| 专家 | 13900139003 | 123456 | 18 | 张伟，2个任务 |
| 参赛者 | 13800138001 | 123456 | 1 | 李医生 |
| 组织者 | 18000180001 | 123456 | 19 | 赛事组织者 |

---

## 💡 11. 常见问题

### Q1: Token过期怎么办？
**A**: Token有效期24小时，过期后需要重新登录获取新Token。

### Q2: 为什么返回401？
**A**: 检查以下几点：
1. Token是否在请求头中正确携带
2. Token格式是否正确 (`Bearer {token}`)
3. Token是否已过期
4. 接口是否需要特定角色权限

### Q3: 为什么获取不到数据？
**A**: 检查以下几点：
1. 是否传递了必填参数（如competitionId）
2. 响应是否成功（code=200）
3. 是否正确解析了 `response.data.data`
4. 数据库中是否有相关数据

### Q4: 评分提交返回400？
**A**: 检查以下几点：
1. 是否包含全部7个必填分数字段
2. 每个分数是否在0-100范围内
3. 分数是否为数字类型（不是字符串）
4. 字段值是否为null

### Q5: 如何查看详细错误信息？
**A**: 打开浏览器开发者工具（F12），查看Network标签中的响应详情。

---

## 📚 12. 相关文档

- **项目说明报告**: 项目说明报告.md
- **端到端测试报告**: 端到端测试报告.md
- **API数据对照表**: API端点与测试数据对照表.md
- **Swagger文档**: http://localhost:6161/doc.html
- **测试工具**: test_admin_panel.html

---

## 🎯 13. 快速开始

### Step 1: 登录
```javascript
const response = await axios.post('http://localhost:6161/api/auth/login', {
  phone: '19000190001',
  password: '123456'
});
const token = response.data.data.token;
```

### Step 2: 配置Token
```javascript
axios.defaults.baseURL = 'http://localhost:6161';
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
```

### Step 3: 调用API
```javascript
// 获取项目列表
const projects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1 }
});
console.log(projects.data.data);

// 获取评审任务
const tasks = await axios.get('/api/expert/tasks');
console.log(tasks.data.data);
```

---

**文档版本**: v1.1.0
**更新日期**: 2026-01-26

## 📝 更新日志

### v1.1.0 (2026-01-26)
**新增API**:
1. `GET /api/admin/competitions/{id}/interview-statistics` - 获取面谈统计数据
2. `PUT /api/admin/projects/{id}/award` - 设置项目奖项
3. `POST /api/admin/competitions/{id}/publish-final-results` - 发布最终结果

**数据库变更**:
- project表新增`award`字段，用于存储项目奖项
- review_task表的review_type字段现支持`final`（决赛评审）

**实体类更新**:
- Project实体类新增`award`字段

### v1.0.0 (2026-01-26)
- 初始版本，包含48个API端点
