# API补充需求分析

## 📋 文档说明

本文档分析用户提出的API需求，与现有API进行对照，明确指出哪些API已存在、哪些需要补充。

**分析日期**: 2026-01-26
**当前版本**: v1.0.0

---

## ✅ 1. 面谈分组管理

### 1.1 获取面谈分组列表

**需求API**: `GET /api/admin/interview-groups?competitionId=1`

**状态**: ✅ **已存在** (使用现有API即可)

**现有API对应**:
```
方式1: GET /api/admin/projects?competitionId=1&status=advanced
说明: 获取所有入围项目（面谈候选）

方式2: GET /api/admin/projects?competitionId=1&groupType=interview
说明: 获取已分配面谈分组的项目
```

**使用示例**:
```javascript
// 获取所有入围项目（待分配面谈分组）
const advancedProjects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, status: 'advanced' },
  headers: { Authorization: `Bearer ${token}` }
});

// 获取已分配面谈分组的项目
const interviewGroups = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, groupType: 'interview' },
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: 无需新增API

---

### 1.2 更新面谈分组

**需求API**: `PUT /api/admin/projects/{id}/interview-group`

**状态**: ✅ **已存在** (使用现有API即可)

**现有API对应**:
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

**使用示例**:
```javascript
// 设置项目1为面谈I1组
await axios.put('/api/admin/projects/1/group', {
  groupType: 'interview',
  groupCode: 'I1'
}, {
  headers: { Authorization: `Bearer ${token}` }
});
```

**说明**:
- groupCode示例: I1, I2, I3, I4...
- 面谈分组和报名分组使用相同的API，只是groupType不同

**结论**: 无需新增API

---

## ✅ 2. 面谈评分情况

### 2.1 获取面谈评分任务列表

**需求API**: `GET /api/admin/interview-scores?competitionId=1`

**状态**: ✅ **已存在** (使用现有API即可)

**现有API对应**:
```
GET /api/admin/review-tasks?competitionId=1&reviewType=interview
```

**可选参数**:
- `status=pending` - 只看待评审
- `status=confirmed` - 只看已确认
- `status=completed` - 只看已完成

**使用示例**:
```javascript
// 获取所有面谈任务
const interviewTasks = await axios.get('/api/admin/review-tasks', {
  params: {
    competitionId: 1,
    reviewType: 'interview'
  },
  headers: { Authorization: `Bearer ${token}` }
});

// 获取已完成的面谈评分
const completedInterviews = await axios.get('/api/admin/review-tasks', {
  params: {
    competitionId: 1,
    reviewType: 'interview',
    status: 'completed'
  },
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: 无需新增API

---

### 2.2 获取面谈统计数据

**需求API**: `GET /api/admin/competitions/{id}/interview-statistics`

**状态**: ❌ **需要新增**

**需求说明**:
- 获取指定竞赛的面谈阶段统计数据
- 包括: 面谈总任务数、已完成数、待评审数、平均分等

**期望响应**:
```json
{
  "code": 200,
  "data": {
    "totalInterviewTasks": 10,
    "completedInterviews": 8,
    "pendingInterviews": 2,
    "averageScore": 625.5,
    "interviewProjects": 5
  }
}
```

**实现建议**:
1. 在AdminController添加接口
2. 在AdminService添加方法
3. 查询review_task表，筛选reviewType='interview'
4. 统计各状态数量和平均分

**代码框架**:
```java
// AdminController.java
@ApiOperation(value = "获取面谈统计数据", notes = "获取指定竞赛的面谈阶段统计数据")
@GetMapping("/competitions/{competitionId}/interview-statistics")
public Result<?> getInterviewStatistics(
        @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
    return Result.success(adminService.getInterviewStatistics(competitionId));
}

// AdminService.java
Object getInterviewStatistics(Long competitionId);
```

**结论**: **需要补充实现**

---

## ✅ 3. 决赛分组管理

### 3.1 获取决赛分组列表

**需求API**: `GET /api/admin/final-groups?competitionId=1`

**状态**: ✅ **已存在** (使用现有API即可)

**现有API对应**:
```
方式1: GET /api/admin/projects?competitionId=1&status=advanced
说明: 获取所有入围项目（决赛候选）

方式2: GET /api/admin/projects?competitionId=1&groupType=final
说明: 获取已分配决赛分组的项目
```

**使用示例**:
```javascript
// 获取所有入围项目（待分配决赛分组）
const advancedProjects = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, status: 'advanced' },
  headers: { Authorization: `Bearer ${token}` }
});

// 获取已分配决赛分组的项目
const finalGroups = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, groupType: 'final' },
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: 无需新增API

---

### 3.2 更新决赛分组

**需求API**: `PUT /api/admin/projects/{id}/final-group`

**状态**: ✅ **已存在** (使用现有API即可)

**现有API对应**:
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

**使用示例**:
```javascript
// 设置项目1为决赛F1组
await axios.put('/api/admin/projects/1/group', {
  groupType: 'final',
  groupCode: 'F1'
}, {
  headers: { Authorization: `Bearer ${token}` }
});
```

**说明**:
- groupCode示例: F1, F2, F3...
- 决赛分组和报名分组使用相同的API，只是groupType不同

**结论**: 无需新增API

---

## ❌ 4. 最终结果管理

### 4.1 获取决赛结果列表

**需求API**: `GET /api/admin/final-results?competitionId=1`

**状态**: ⚠️ **部分存在，需要补充award字段**

**现有API对应**:
```
GET /api/admin/projects?competitionId=1&groupType=final
```

**当前问题**:
- ✅ API已存在
- ❌ Project实体缺少`award`字段（一等奖、二等奖、三等奖等）

**需要补充**:

#### 4.1.1 数据库表结构修改

**修改SQL**:
```sql
ALTER TABLE `project`
ADD COLUMN `award` varchar(50) DEFAULT NULL COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
AFTER `status`;

-- 添加索引
CREATE INDEX `idx_award` ON `project`(`award`);
```

#### 4.1.2 Project实体类修改

**添加字段**:
```java
@ApiModelProperty(value = "奖项", example = "first")
private String award;
```

**修改后效果**:
```javascript
// 获取决赛项目（含奖项信息）
const finalResults = await axios.get('/api/admin/projects', {
  params: { competitionId: 1, groupType: 'final' },
  headers: { Authorization: `Bearer ${token}` }
});

// 响应数据包含award字段
// {
//   "id": 1,
//   "projectName": "项目名称",
//   "groupType": "final",
//   "groupCode": "F1",
//   "award": "first",  ← 新增
//   ...
// }
```

**结论**: **需要补充award字段**

---

### 4.2 设置项目奖项

**需求API**: `PUT /api/admin/projects/{id}/award`

**状态**: ❌ **需要新增**

**需求说明**:
- 为决赛项目设置奖项
- 支持的奖项: first, second, third, excellence

**请求体**:
```json
{
  "award": "first"
}
```

**期望响应**:
```json
{
  "code": 200,
  "message": "奖项设置成功"
}
```

**实现建议**:

#### 4.2.1 创建DTO

**创建文件**: `ProjectAwardUpdateRequest.java`
```java
package com.medical.competition.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@ApiModel(description = "项目奖项更新请求")
@Data
public class ProjectAwardUpdateRequest {

    @ApiModelProperty(value = "奖项", required = true, example = "first")
    @NotBlank(message = "奖项不能为空")
    private String award;
}
```

#### 4.2.2 Controller添加接口

```java
@ApiOperation(value = "设置项目奖项", notes = "为决赛项目设置奖项")
@PutMapping("/projects/{projectId}/award")
public Result<Void> updateProjectAward(
        @ApiParam(value = "项目ID", required = true) @PathVariable Long projectId,
        @Valid @RequestBody ProjectAwardUpdateRequest request) {
    adminService.updateProjectAward(projectId, request.getAward());
    return Result.success();
}
```

#### 4.2.3 Service添加方法

```java
// AdminService.java
void updateProjectAward(Long projectId, String award);

// AdminServiceImpl.java
@Override
public void updateProjectAward(Long projectId, String award) {
    // 1. 校验项目是否存在
    Project project = projectMapper.selectById(projectId);
    if (project == null) {
        throw new RuntimeException("项目不存在");
    }

    // 2. 校验奖项是否合法
    if (!Arrays.asList("first", "second", "third", "excellence").contains(award)) {
        throw new RuntimeException("无效的奖项类型");
    }

    // 3. 更新奖项
    project.setAward(award);
    projectMapper.updateById(project);
}
```

**使用示例**:
```javascript
// 设置项目1为一等奖
await axios.put('/api/admin/projects/1/award', {
  award: 'first'
}, {
  headers: { Authorization: `Bearer ${token}` }
});

// 设置项目2为二等奖
await axios.put('/api/admin/projects/2/award', {
  award: 'second'
}, {
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: **需要补充实现**

---

### 4.3 发布最终结果

**需求API**: `POST /api/admin/competitions/{id}/publish-final-results`

**状态**: ❌ **需要新增**

**需求说明**:
- 发布竞赛的最终结果和获奖名单
- 可能触发通知、状态更新等操作

**期望响应**:
```json
{
  "code": 200,
  "message": "最终结果发布成功"
}
```

**实现建议**:

#### 4.3.1 Controller添加接口

```java
@ApiOperation(value = "发布最终结果", notes = "发布竞赛的最终结果和获奖名单")
@PostMapping("/competitions/{competitionId}/publish-final-results")
public Result<Void> publishFinalResults(
        @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {
    adminService.publishFinalResults(competitionId);
    return Result.success();
}
```

#### 4.3.2 Service添加方法

```java
// AdminService.java
void publishFinalResults(Long competitionId);

// AdminServiceImpl.java
@Override
public void publishFinalResults(Long competitionId) {
    // 1. 校验竞赛是否存在
    Competition competition = competitionMapper.selectById(competitionId);
    if (competition == null) {
        throw new RuntimeException("竞赛不存在");
    }

    // 2. 校验是否所有决赛项目都已设置奖项
    LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Project::getCompetitionId, competitionId);
    wrapper.eq(Project::getGroupType, "final");
    wrapper.isNull(Project::getAward);
    long unsetAwardCount = projectMapper.selectCount(wrapper);

    if (unsetAwardCount > 0) {
        throw new RuntimeException("还有 " + unsetAwardCount + " 个决赛项目未设置奖项");
    }

    // 3. 更新竞赛状态为已完成
    competition.setStatus("completed");
    competitionMapper.updateById(competition);

    // 4. TODO: 发送获奖通知给参赛者（如果实现了通知功能）
    // notificationService.sendAwardNotifications(competitionId);
}
```

**使用示例**:
```javascript
// 发布竞赛1的最终结果
await axios.post('/api/admin/competitions/1/publish-final-results', {}, {
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: **需要补充实现**

---

## 🔶 5. 决赛评审任务支持

### 5.1 当前状况

**review_task表的review_type字段**:
```sql
`review_type` varchar(20) NOT NULL COMMENT '评审类型：review-书审，interview-面谈'
```

**问题**: 缺少`final`类型（决赛评审）

### 5.2 需要修改

#### 5.2.1 数据库注释更新

```sql
ALTER TABLE `review_task`
MODIFY COLUMN `review_type` varchar(20) NOT NULL
COMMENT '评审类型：review-书审，interview-面谈，final-决赛';
```

#### 5.2.2 代码支持

现有的 `GET /api/admin/review-tasks` 和 `POST /api/admin/review-tasks` 已经支持任意reviewType，无需修改代码。

**使用示例**:
```javascript
// 获取决赛评审任务
const finalTasks = await axios.get('/api/admin/review-tasks', {
  params: {
    competitionId: 1,
    reviewType: 'final'
  },
  headers: { Authorization: `Bearer ${token}` }
});

// 分配决赛评审任务
await axios.post('/api/admin/review-tasks', {
  competitionId: 1,
  projectId: 5,
  expertId: 16,
  reviewType: 'final'
}, {
  headers: { Authorization: `Bearer ${token}` }
});
```

**结论**: **只需更新数据库注释即可**

---

## 📊 6. 需求总结

### 6.1 已存在的API (无需修改)

| 需求API | 现有API | 状态 |
|---------|---------|------|
| GET /api/admin/interview-groups | GET /api/admin/projects?groupType=interview | ✅ 已存在 |
| PUT /api/admin/projects/{id}/interview-group | PUT /api/admin/projects/{id}/group | ✅ 已存在 |
| GET /api/admin/interview-scores | GET /api/admin/review-tasks?reviewType=interview | ✅ 已存在 |
| GET /api/admin/final-groups | GET /api/admin/projects?groupType=final | ✅ 已存在 |
| PUT /api/admin/projects/{id}/final-group | PUT /api/admin/projects/{id}/group | ✅ 已存在 |
| GET /api/admin/final-results | GET /api/admin/projects?groupType=final | ⚠️ 需要award字段 |

### 6.2 需要新增的API

| 需求API | 优先级 | 状态 |
|---------|--------|------|
| GET /api/admin/competitions/{id}/interview-statistics | 🔥 高 | ❌ 需要实现 |
| PUT /api/admin/projects/{id}/award | 🔥 高 | ❌ 需要实现 |
| POST /api/admin/competitions/{id}/publish-final-results | 🔥 高 | ❌ 需要实现 |

### 6.3 需要修改的数据库

| 修改项 | 优先级 | 说明 |
|--------|--------|------|
| project表添加award字段 | 🔥 高 | 存储项目奖项 |
| review_task表review_type注释 | 🔶 中 | 补充final类型说明 |

### 6.4 需要修改的实体类

| 实体类 | 修改项 | 优先级 |
|--------|--------|--------|
| Project.java | 添加award字段 | 🔥 高 |

---

## 🎯 7. 实施建议

### 7.1 立即实施 (高优先级)

1. **数据库修改**:
   ```sql
   -- 添加award字段
   ALTER TABLE `project`
   ADD COLUMN `award` varchar(50) DEFAULT NULL
   COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
   AFTER `status`;

   CREATE INDEX `idx_award` ON `project`(`award`);

   -- 更新review_type注释
   ALTER TABLE `review_task`
   MODIFY COLUMN `review_type` varchar(20) NOT NULL
   COMMENT '评审类型：review-书审，interview-面谈，final-决赛';
   ```

2. **实体类修改**:
   - Project.java: 添加`private String award;`

3. **新增DTO**:
   - ProjectAwardUpdateRequest.java

4. **新增API (按顺序)**:
   1. PUT /api/admin/projects/{id}/award
   2. POST /api/admin/competitions/{id}/publish-final-results
   3. GET /api/admin/competitions/{id}/interview-statistics

### 7.2 验证测试

完成实施后，测试以下场景:

1. 设置项目奖项 → 查询项目列表 → 确认award字段正常显示
2. 发布最终结果 → 验证竞赛状态变为completed
3. 查询面谈统计 → 确认统计数据准确

---

## 📚 8. 相关文档

- [API使用指引](API使用指引.md) - 完整API文档
- [API接口测试文档](API接口测试文档.md) - API端点对照表
- [项目说明报告](项目说明报告.md) - 系统架构说明
- [端到端测试报告](端到端测试报告.md) - 测试结果

---

**文档版本**: v1.0.0
**分析日期**: 2026-01-26
**维护人**: 系统管理员
