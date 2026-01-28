# 新增API完整使用指南

## 📋 文档说明

本文档提供3个新增API接口的完整使用方法，包括请求示例、响应示例、错误处理等。

**Base URL**: http://localhost:6161
**认证方式**: JWT Bearer Token
**Content-Type**: application/json

---

## 🔥 准备工作

### 1. 执行数据库SQL ⚠️ **必须先执行**

**SQL文件**: [add_award_field.sql](add_award_field.sql)

在数据库管理工具中执行以下SQL：

```sql
USE d_hos_pinguan_traegj_20260125;

-- 1. 添加award字段
ALTER TABLE `project`
ADD COLUMN `award` varchar(50) DEFAULT NULL
COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
AFTER `status`;

-- 2. 创建索引
CREATE INDEX `idx_award` ON `project`(`award`);

-- 3. 更新review_type注释
ALTER TABLE `review_task`
MODIFY COLUMN `review_type` varchar(20) NOT NULL
COMMENT '评审类型：review-书审，interview-面谈，final-决赛';
```

### 2. 重启应用

```bash
# 在项目根目录执行
mvn spring-boot:run

# 或在IDE中重启Spring Boot应用
```

### 3. 获取认证Token

```bash
curl -X POST http://localhost:6161/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"19000190001","password":"123456"}'
```

**响应示例**:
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

---

## 🆕 API 1: 获取面谈统计数据

### 基本信息

```
GET /api/admin/competitions/{competitionId}/interview-statistics
```

### 功能说明

获取指定竞赛的面谈阶段统计数据，包括任务数、完成情况、平均分等。

### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
|--------|------|------|------|------|
| competitionId | Long | Path | 是 | 竞赛ID |
| Authorization | String | Header | 是 | Bearer {token} |

### 请求示例

#### cURL
```bash
curl -X GET "http://localhost:6161/api/admin/competitions/1/interview-statistics" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

#### JavaScript (Axios)
```javascript
const response = await axios.get('/api/admin/competitions/1/interview-statistics', {
  headers: {
    'Authorization': `Bearer ${token}`
  }
});
console.log(response.data);
```

#### Python (Requests)
```python
import requests

headers = {'Authorization': f'Bearer {token}'}
response = requests.get(
    'http://localhost:6161/api/admin/competitions/1/interview-statistics',
    headers=headers
)
print(response.json())
```

#### Java (RestTemplate)
```java
HttpHeaders headers = new HttpHeaders();
headers.set("Authorization", "Bearer " + token);
HttpEntity<String> entity = new HttpEntity<>(headers);

ResponseEntity<Map> response = restTemplate.exchange(
    "http://localhost:6161/api/admin/competitions/1/interview-statistics",
    HttpMethod.GET,
    entity,
    Map.class
);
```

### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "操作成功",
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
| 字段 | 类型 | 说明 |
|------|------|------|
| totalInterviewTasks | Long | 面谈任务总数 |
| completedInterviews | Long | 已完成面谈数 |
| pendingInterviews | Long | 待评审面谈数 |
| confirmedInterviews | Long | 已确认面谈数 |
| averageScore | Double | 平均分（只统计已完成的，无数据时为null） |
| interviewProjects | Long | 有面谈任务的项目数 |

**错误响应** (401):
```json
{
  "code": 401,
  "message": "未授权，Token无效或已过期"
}
```

### 使用场景

1. **管理员面板**: 显示面谈阶段整体进度
2. **数据统计**: 生成面谈阶段报表
3. **进度监控**: 查看面谈评审完成情况

---

## 🆕 API 2: 设置项目奖项

### 基本信息

```
PUT /api/admin/projects/{projectId}/award
```

### 功能说明

为决赛项目设置奖项等级（一等奖、二等奖、三等奖、优秀奖）。

### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
|--------|------|------|------|------|
| projectId | Long | Path | 是 | 项目ID |
| Authorization | String | Header | 是 | Bearer {token} |
| award | String | Body | 是 | 奖项类型 |

**奖项类型说明**:
| 值 | 说明 |
|-----|------|
| first | 一等奖 |
| second | 二等奖 |
| third | 三等奖 |
| excellence | 优秀奖 |

### 请求示例

#### cURL
```bash
curl -X PUT "http://localhost:6161/api/admin/projects/8/award" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -H "Content-Type: application/json" \
  -d '{"award":"first"}'
```

#### JavaScript (Axios)
```javascript
// 设置项目8为一等奖
await axios.put('/api/admin/projects/8/award', {
  award: 'first'
}, {
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});

// 批量设置多个项目奖项
const awards = [
  { projectId: 5, award: 'first' },
  { projectId: 8, award: 'first' },
  { projectId: 15, award: 'second' },
  { projectId: 1, award: 'third' }
];

for (const item of awards) {
  await axios.put(`/api/admin/projects/${item.projectId}/award`,
    { award: item.award },
    { headers: { 'Authorization': `Bearer ${token}` }}
  );
}
```

#### Python (Requests)
```python
import requests

# 设置单个项目
headers = {
    'Authorization': f'Bearer {token}',
    'Content-Type': 'application/json'
}
payload = {'award': 'first'}

response = requests.put(
    'http://localhost:6161/api/admin/projects/8/award',
    headers=headers,
    json=payload
)
print(response.json())

# 批量设置
awards = [
    {'projectId': 5, 'award': 'first'},
    {'projectId': 8, 'award': 'first'},
    {'projectId': 15, 'award': 'second'},
]

for item in awards:
    response = requests.put(
        f'http://localhost:6161/api/admin/projects/{item["projectId"]}/award',
        headers=headers,
        json={'award': item['award']}
    )
    print(f"项目{item['projectId']}: {response.json()}")
```

#### Java (RestTemplate)
```java
HttpHeaders headers = new HttpHeaders();
headers.set("Authorization", "Bearer " + token);
headers.setContentType(MediaType.APPLICATION_JSON);

Map<String, String> body = new HashMap<>();
body.put("award", "first");

HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

ResponseEntity<Map> response = restTemplate.exchange(
    "http://localhost:6161/api/admin/projects/8/award",
    HttpMethod.PUT,
    entity,
    Map.class
);
```

### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "操作成功"
}
```

**错误响应**:

1. **项目不存在** (500):
```json
{
  "code": 500,
  "message": "项目不存在"
}
```

2. **无效的奖项类型** (500):
```json
{
  "code": 500,
  "message": "无效的奖项类型，可选值：first, second, third, excellence"
}
```

3. **参数校验失败** (400):
```json
{
  "code": 400,
  "message": "奖项不能为空"
}
```

### 验证结果

设置奖项后，可以通过以下API验证：

```javascript
// 查询项目列表，检查award字段
const projects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1 },
  headers: { 'Authorization': `Bearer ${token}` }
});

// 找到目标项目
const project = projects.data.data.find(p => p.id === 8);
console.log(`项目${project.id}的奖项: ${project.award}`);
// 输出: 项目8的奖项: first
```

### 使用场景

1. **决赛结果录入**: 根据评审结果为项目设置奖项
2. **奖项调整**: 修改已设置的项目奖项
3. **批量设置**: 为多个项目统一设置奖项

---

## 🆕 API 3: 发布最终结果

### 基本信息

```
POST /api/admin/competitions/{competitionId}/publish-final-results
```

### 功能说明

发布竞赛的最终结果和获奖名单，将竞赛状态更新为已完成。

**重要前置条件**:
- 竞赛必须存在
- 必须有决赛项目
- **所有决赛项目都必须已设置奖项**

### 请求参数

| 参数名 | 类型 | 位置 | 必填 | 说明 |
|--------|------|------|------|------|
| competitionId | Long | Path | 是 | 竞赛ID |
| Authorization | String | Header | 是 | Bearer {token} |

### 请求示例

#### cURL
```bash
curl -X POST "http://localhost:6161/api/admin/competitions/1/publish-final-results" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -H "Content-Type: application/json" \
  -d '{}'
```

#### JavaScript (Axios)
```javascript
// 完整流程：检查 -> 设置奖项 -> 发布结果
async function publishResults(competitionId, token) {
  try {
    // 1. 获取所有决赛项目
    const projects = await axios.get('/api/admin/projects', {
      params: {
        competitionId: competitionId,
        groupType: 'final'
      },
      headers: { 'Authorization': `Bearer ${token}` }
    });

    const finalProjects = projects.data.data;
    console.log(`决赛项目总数: ${finalProjects.length}`);

    // 2. 检查是否所有项目都设置了奖项
    const unsetProjects = finalProjects.filter(p => !p.award);
    if (unsetProjects.length > 0) {
      console.log(`还有${unsetProjects.length}个项目未设置奖项:`);
      unsetProjects.forEach(p => {
        console.log(`  - 项目${p.id}: ${p.projectName}`);
      });
      return;
    }

    // 3. 所有项目都已设置奖项，发布结果
    const response = await axios.post(
      `/api/admin/competitions/${competitionId}/publish-final-results`,
      {},
      { headers: { 'Authorization': `Bearer ${token}` }}
    );

    console.log('✅ 最终结果发布成功!');
    console.log(response.data);
  } catch (error) {
    console.error('❌ 发布失败:', error.response?.data || error.message);
  }
}

// 使用
publishResults(1, token);
```

#### Python (Requests)
```python
import requests

def publish_results(competition_id, token):
    headers = {
        'Authorization': f'Bearer {token}',
        'Content-Type': 'application/json'
    }

    # 1. 获取决赛项目
    projects_response = requests.get(
        'http://localhost:6161/api/admin/projects',
        params={'competitionId': competition_id, 'groupType': 'final'},
        headers=headers
    )
    final_projects = projects_response.json()['data']
    print(f"决赛项目总数: {len(final_projects)}")

    # 2. 检查未设置奖项的项目
    unset_projects = [p for p in final_projects if not p.get('award')]
    if unset_projects:
        print(f"还有{len(unset_projects)}个项目未设置奖项")
        for p in unset_projects:
            print(f"  - 项目{p['id']}: {p['projectName']}")
        return

    # 3. 发布结果
    response = requests.post(
        f'http://localhost:6161/api/admin/competitions/{competition_id}/publish-final-results',
        headers=headers,
        json={}
    )

    if response.status_code == 200:
        print('✅ 最终结果发布成功!')
        print(response.json())
    else:
        print('❌ 发布失败:', response.json())

# 使用
publish_results(1, token)
```

#### Java (RestTemplate)
```java
public void publishFinalResults(Long competitionId, String token) {
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + token);
    headers.setContentType(MediaType.APPLICATION_JSON);

    HttpEntity<String> entity = new HttpEntity<>("{}", headers);

    try {
        ResponseEntity<Map> response = restTemplate.exchange(
            "http://localhost:6161/api/admin/competitions/" + competitionId + "/publish-final-results",
            HttpMethod.POST,
            entity,
            Map.class
        );

        System.out.println("✅ 最终结果发布成功!");
        System.out.println(response.getBody());
    } catch (Exception e) {
        System.err.println("❌ 发布失败: " + e.getMessage());
    }
}
```

### 响应示例

**成功响应** (200):
```json
{
  "code": 200,
  "message": "操作成功"
}
```

**错误响应**:

1. **竞赛不存在** (500):
```json
{
  "code": 500,
  "message": "竞赛不存在"
}
```

2. **暂无决赛项目** (500):
```json
{
  "code": 500,
  "message": "该竞赛暂无决赛项目"
}
```

3. **有项目未设置奖项** (500):
```json
{
  "code": 500,
  "message": "还有 3 个决赛项目未设置奖项，请先完成奖项设置"
}
```

### 验证结果

发布后，竞赛状态会变为`completed`:

```javascript
// 查询竞赛信息，检查状态
const competition = await axios.get('/api/competitions/1', {
  headers: { 'Authorization': `Bearer ${token}` }
});

console.log(`竞赛状态: ${competition.data.data.status}`);
// 输出: 竞赛状态: completed
```

### 使用场景

1. **正式发布获奖名单**: 所有评审完成，公布最终结果
2. **竞赛收尾**: 标记竞赛为已完成状态
3. **触发后续流程**: 发送获奖通知（预留功能）

---

## 🔄 完整业务流程示例

### 场景: 从面谈到发布最终结果

```javascript
// ========== 完整流程 ==========
async function completeCompetitionFlow(competitionId, token) {
  console.log('========== 开始竞赛流程 ==========\n');

  // 步骤1: 查看面谈统计
  console.log('📊 步骤1: 查看面谈统计');
  const stats = await axios.get(
    `/api/admin/competitions/${competitionId}/interview-statistics`,
    { headers: { 'Authorization': `Bearer ${token}` }}
  );
  console.log('面谈统计:', stats.data.data);
  console.log(`- 总任务数: ${stats.data.data.totalInterviewTasks}`);
  console.log(`- 已完成: ${stats.data.data.completedInterviews}`);
  console.log(`- 平均分: ${stats.data.data.averageScore || '暂无'}\n`);

  // 步骤2: 获取所有入围项目（决赛候选）
  console.log('📋 步骤2: 获取入围项目');
  const advancedProjects = await axios.get('/api/admin/projects', {
    params: {
      competitionId: competitionId,
      status: 'advanced'
    },
    headers: { 'Authorization': `Bearer ${token}` }
  });
  console.log(`入围项目数: ${advancedProjects.data.data.length}\n`);

  // 步骤3: 为入围项目设置决赛分组
  console.log('🎯 步骤3: 设置决赛分组');
  const finalProjects = [
    { id: 5, groupCode: 'F1' },
    { id: 8, groupCode: 'F1' },
    { id: 15, groupCode: 'F2' }
  ];

  for (const project of finalProjects) {
    await axios.put(
      `/api/admin/projects/${project.id}/group`,
      { groupType: 'final', groupCode: project.groupCode },
      { headers: { 'Authorization': `Bearer ${token}` }}
    );
    console.log(`✓ 项目${project.id}已分配至${project.groupCode}组`);
  }
  console.log('');

  // 步骤4: 设置项目奖项
  console.log('🏆 步骤4: 设置项目奖项');
  const awards = [
    { projectId: 5, award: 'first', name: '一等奖' },
    { projectId: 8, award: 'first', name: '一等奖' },
    { projectId: 15, award: 'second', name: '二等奖' }
  ];

  for (const item of awards) {
    await axios.put(
      `/api/admin/projects/${item.projectId}/award`,
      { award: item.award },
      { headers: { 'Authorization': `Bearer ${token}` }}
    );
    console.log(`✓ 项目${item.projectId}已设置为${item.name}`);
  }
  console.log('');

  // 步骤5: 验证所有决赛项目都已设置奖项
  console.log('✅ 步骤5: 验证奖项设置');
  const checkProjects = await axios.get('/api/admin/projects', {
    params: {
      competitionId: competitionId,
      groupType: 'final'
    },
    headers: { 'Authorization': `Bearer ${token}` }
  });

  const unsetAwards = checkProjects.data.data.filter(p => !p.award);
  if (unsetAwards.length > 0) {
    console.log(`⚠️  还有${unsetAwards.length}个决赛项目未设置奖项，无法发布结果\n`);
    return;
  }
  console.log('✓ 所有决赛项目都已设置奖项\n');

  // 步骤6: 发布最终结果
  console.log('🎉 步骤6: 发布最终结果');
  const result = await axios.post(
    `/api/admin/competitions/${competitionId}/publish-final-results`,
    {},
    { headers: { 'Authorization': `Bearer ${token}` }}
  );

  if (result.data.code === 200) {
    console.log('✅ 最终结果发布成功!');
    console.log('竞赛状态已更新为: completed\n');
  }

  // 步骤7: 查看最终统计
  console.log('📈 步骤7: 查看竞赛统计');
  const finalStats = await axios.get(
    `/api/admin/competitions/${competitionId}/statistics`,
    { headers: { 'Authorization': `Bearer ${token}` }}
  );
  console.log('竞赛统计:', finalStats.data.data);

  console.log('\n========== 流程完成 ==========');
}

// 执行完整流程
const token = 'your_token_here';
completeCompetitionFlow(1, token);
```

**执行结果示例**:
```
========== 开始竞赛流程 ==========

📊 步骤1: 查看面谈统计
面谈统计: { totalInterviewTasks: 0, completedInterviews: 0, ... }
- 总任务数: 0
- 已完成: 0
- 平均分: 暂无

📋 步骤2: 获取入围项目
入围项目数: 5

🎯 步骤3: 设置决赛分组
✓ 项目5已分配至F1组
✓ 项目8已分配至F1组
✓ 项目15已分配至F2组

🏆 步骤4: 设置项目奖项
✓ 项目5已设置为一等奖
✓ 项目8已设置为一等奖
✓ 项目15已设置为二等奖

✅ 步骤5: 验证奖项设置
✓ 所有决赛项目都已设置奖项

🎉 步骤6: 发布最终结果
✅ 最终结果发布成功!
竞赛状态已更新为: completed

📈 步骤7: 查看竞赛统计
竞赛统计: { totalProjects: 17, advancedProjects: 5, ... }

========== 流程完成 ==========
```

---

## 🧪 快速测试

### 使用Python测试脚本

运行项目提供的测试脚本：

```bash
python test_new_apis.py
```

**测试内容**:
1. 登录获取Token
2. 获取面谈统计
3. 设置项目奖项
4. 验证award字段
5. 发布最终结果

### 使用Postman测试

1. **导入环境变量**:
   - Base URL: `http://localhost:6161`
   - Token: `{{token}}`

2. **请求集合**:

**Collection: 新增API测试**

```json
{
  "info": {
    "name": "新增API测试",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "1. 登录",
      "request": {
        "method": "POST",
        "url": "{{baseUrl}}/api/auth/login",
        "body": {
          "mode": "raw",
          "raw": "{\"phone\":\"19000190001\",\"password\":\"123456\"}"
        }
      }
    },
    {
      "name": "2. 获取面谈统计",
      "request": {
        "method": "GET",
        "url": "{{baseUrl}}/api/admin/competitions/1/interview-statistics",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ]
      }
    },
    {
      "name": "3. 设置项目奖项",
      "request": {
        "method": "PUT",
        "url": "{{baseUrl}}/api/admin/projects/8/award",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{\"award\":\"first\"}"
        }
      }
    },
    {
      "name": "4. 发布最终结果",
      "request": {
        "method": "POST",
        "url": "{{baseUrl}}/api/admin/competitions/1/publish-final-results",
        "header": [
          {"key": "Authorization", "value": "Bearer {{token}}"}
        ],
        "body": {
          "mode": "raw",
          "raw": "{}"
        }
      }
    }
  ]
}
```

---

## 📚 相关API参考

### 配合使用的现有API

| API | 用途 |
|-----|------|
| `GET /api/admin/projects` | 查询项目列表（含award字段） |
| `PUT /api/admin/projects/{id}/group` | 设置决赛分组 |
| `GET /api/admin/review-tasks` | 查询评审任务 |
| `GET /api/admin/competitions/{id}/advancement` | 获取入围项目 |
| `GET /api/admin/competitions/{id}/statistics` | 获取竞赛统计 |

### API调用顺序建议

```
1. 查看面谈统计 (interview-statistics)
   ↓
2. 获取入围项目 (advancement)
   ↓
3. 设置决赛分组 (projects/{id}/group)
   ↓
4. 分配决赛评审任务 (review-tasks)
   ↓
5. 等待评审完成...
   ↓
6. 设置项目奖项 (projects/{id}/award) ⭐ 新增
   ↓
7. 发布最终结果 (publish-final-results) ⭐ 新增
```

---

## ❓ 常见问题

### Q1: 设置奖项时返回"项目不存在"？
**A**: 请确认：
1. 项目ID是否正确
2. 项目是否已被删除（deleted=1）
3. 使用 `GET /api/admin/projects?competitionId=1` 查看所有项目

### Q2: 发布结果时提示"还有N个项目未设置奖项"？
**A**: 需要为**所有**决赛项目设置奖项，步骤：
1. 查询决赛项目: `GET /api/admin/projects?competitionId=1&groupType=final`
2. 找出未设置奖项的项目（award字段为null）
3. 逐个设置奖项: `PUT /api/admin/projects/{id}/award`

### Q3: 面谈统计的平均分为null？
**A**: 这是正常的，可能原因：
1. 还没有面谈任务（totalInterviewTasks=0）
2. 面谈任务都未完成（completedInterviews=0）
3. 已完成的面谈任务没有评分数据

### Q4: Token过期怎么办？
**A**: Token有效期24小时，过期后需重新登录：
```javascript
const response = await axios.post('/api/auth/login', {
  phone: '19000190001',
  password: '123456'
});
const newToken = response.data.data.token;
```

### Q5: 如何撤销已发布的结果？
**A**: 当前版本不支持撤销，如需修改：
1. 手动将竞赛状态改回（需要数据库操作）
2. 或者创建新的竞赛

---

## 📖 文档索引

- [API使用指引.md](API使用指引.md) - 完整API文档（v1.1.0）
- [API接口测试文档.md](API接口测试文档.md) - API测试对照表
- [API补充需求分析.md](API补充需求分析.md) - 详细需求分析
- [API补充实施报告.md](API补充实施报告.md) - 实施记录
- [测试账号清单.md](测试账号清单.md) - 所有测试账号
- [Swagger文档](http://localhost:6161/doc.html) - 在线API文档

---

## 🎯 快速开始检查清单

- [ ] 执行数据库SQL（add_award_field.sql）
- [ ] 重启Spring Boot应用
- [ ] 访问Swagger文档确认新API存在
- [ ] 使用管理员账号登录获取Token
- [ ] 测试获取面谈统计API
- [ ] 测试设置项目奖项API
- [ ] 测试发布最终结果API
- [ ] 验证项目的award字段正常显示

---

**文档版本**: v1.0.0
**更新日期**: 2026-01-26
**维护人**: 系统管理员
