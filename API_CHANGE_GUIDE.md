# 后端API变动说明文档

## 📋 概述

本次更新主要针对**评审任务API**进行了增强，添加了专家和项目的详细信息，避免前端需要多次调用API查询关联数据。

**更新日期**: 2026-01-27
**影响范围**: 评审任务相关接口
**兼容性**: ⚠️ **部分不兼容** - 响应数据结构有变化

---

## ⚠️ 重要提醒

### 数据库变更（必须执行）

在使用新版本API之前，**必须先执行数据库SQL**，否则会遇到500错误：

```sql
-- 添加award字段（必须）
ALTER TABLE `project`
ADD COLUMN `award` varchar(50) DEFAULT NULL
COMMENT '奖项：first-一等奖，second-二等奖，third-三等奖，excellence-优秀奖'
AFTER `status`;

CREATE INDEX `idx_award` ON `project`(`award`);

-- 更新专家姓名（建议）
UPDATE `sys_user` SET `name` = '李明' WHERE `phone` = '13900139001';
UPDATE `sys_user` SET `name` = '王芳' WHERE `phone` = '13900139002';
UPDATE `sys_user` SET `name` = '张伟' WHERE `phone` = '13900139003';
UPDATE `sys_user` SET `name` = '陈静' WHERE `phone` = '13900139004';
UPDATE `sys_user` SET `name` = '刘强' WHERE `phone` = '13900139005';
```

**SQL文件**: `EXECUTE_THIS_SQL.sql`

---

## 🔄 API变动详情

### 1. 获取评审任务列表 ⭐ [重大变更]

**接口**: `GET /api/admin/review-tasks`

**URL**: `/api/admin/review-tasks?competitionId=1&reviewType=review&status=pending`

#### 变更内容

**响应数据类型**: `List<ReviewTask>` → `List<ReviewTaskVO>` ✅

#### 新增字段（重点）

以下字段为**新增字段**，前端可以直接使用，无需额外查询：

| 字段名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| `expertName` | String | ⭐ 专家姓名 | "李明" |
| `expertTitle` | String | ⭐ 专家职称 | "教授" |
| `expertOrganization` | String | ⭐ 专家单位 | "浙江大学医学院" |
| `projectNo` | String | 项目编号 | "ZJ2025001" |
| `projectName` | String | 项目名称 | "品管圈在降低..." |
| `institutionName` | String | 医疗机构名称 | "浙江大学医学院..." |
| `participantName` | String | 参赛者姓名 | "张医生" |
| `groupType` | String | 分组类型 | "basic" |
| `groupCode` | String | 分组代码 | "A1" |
| `projectStatus` | String | 项目状态 | "submitted" |
| `hasScore` | Boolean | 是否已评分 | true |
| `totalScore` | Double | 评分总分 | 625.0 |

#### 原有字段（保持不变）

| 字段名 | 类型 | 说明 |
|--------|------|------|
| `id` | Long | 任务ID |
| `competitionId` | Long | 竞赛ID |
| `projectId` | Long | 项目ID |
| `expertId` | Long | 专家ID |
| `reviewType` | String | 评审类型 |
| `status` | String | 任务状态 |
| `assignTime` | DateTime | 分配时间 |
| `confirmTime` | DateTime | 确认时间 |
| `completeTime` | DateTime | 完成时间 |

#### 响应示例对比

**修改前**:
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
      "status": "pending",
      "assignTime": "2025-01-23T09:00:00"
    }
  ]
}
```

**修改后**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "competitionId": 1,
      "projectId": 1,
      "projectNo": "ZJ2025001",
      "projectName": "品管圈在降低住院患者跌倒发生率中的应用",
      "expertId": 16,
      "expertName": "李明",
      "expertTitle": "教授",
      "expertOrganization": "浙江大学医学院",
      "reviewType": "review",
      "status": "pending",
      "institutionId": 1,
      "institutionName": "浙江大学医学院附属第二医院",
      "participantId": 1,
      "participantName": "张医生",
      "groupType": "basic",
      "groupCode": "A1",
      "projectStatus": "submitted",
      "assignTime": "2025-01-23T09:00:00",
      "confirmTime": null,
      "completeTime": null,
      "hasScore": false,
      "totalScore": null
    }
  ]
}
```

---

### 2. 设置项目奖项 [新增接口]

**接口**: `PUT /api/admin/projects/{projectId}/award`

**URL**: `/api/admin/projects/5/award`

**请求方法**: PUT

**请求体**:
```json
{
  "award": "first"
}
```

**奖项枚举值**:
- `first`: 一等奖
- `second`: 二等奖
- `third`: 三等奖
- `excellence`: 优秀奖

**响应**:
```json
{
  "code": 200,
  "message": "操作成功"
}
```

---

### 3. 发布最终结果 [新增接口]

**接口**: `POST /api/admin/competitions/{competitionId}/publish-final-results`

**URL**: `/api/admin/competitions/1/publish-final-results`

**请求方法**: POST

**请求体**: `{}`（空对象）

**功能说明**:
- 验证所有决赛项目是否都已设置奖项
- 将竞赛状态更新为`completed`

**响应**:
```json
{
  "code": 200,
  "message": "操作成功"
}
```

**错误响应**:
```json
{
  "code": 500,
  "message": "还有 3 个决赛项目未设置奖项，请先完成奖项设置"
}
```

---

### 4. 获取面谈统计 [新增接口]

**接口**: `GET /api/admin/competitions/{competitionId}/interview-statistics`

**URL**: `/api/admin/competitions/1/interview-statistics`

**请求方法**: GET

**响应**:
```json
{
  "code": 200,
  "data": {
    "totalInterviewTasks": 6,
    "completedInterviews": 2,
    "pendingInterviews": 2,
    "confirmedInterviews": 2,
    "averageScore": 619.5,
    "interviewProjects": 3
  }
}
```

**字段说明**:
| 字段 | 说明 |
|------|------|
| `totalInterviewTasks` | 面谈任务总数 |
| `completedInterviews` | 已完成数量 |
| `pendingInterviews` | 待评审数量 |
| `confirmedInterviews` | 已确认数量 |
| `averageScore` | 平均分 |
| `interviewProjects` | 面谈项目数 |

---

## 🔧 前端适配指南

### 1. 评审任务列表页面

**需要修改的组件**: `ReviewerManagement.vue`

**修改前**:
```javascript
// 获取任务列表后，还需要额外查询专家信息
const tasks = response.data.data;
for (const task of tasks) {
  const expert = await fetchExpert(task.expertId);  // ❌ 额外查询
  task.expertName = expert.name;
  task.expertTitle = expert.title;
}
```

**修改后**:
```javascript
// 直接使用返回的数据，无需额外查询
const tasks = response.data.data;
// tasks[0].expertName 已经包含专家姓名 ✅
// tasks[0].expertTitle 已经包含专家职称 ✅
// tasks[0].projectName 已经包含项目名称 ✅
```

**显示示例**:
```vue
<template>
  <el-table :data="reviewTasks">
    <!-- 直接使用新字段 -->
    <el-table-column prop="expertName" label="专家姓名" />
    <el-table-column prop="expertTitle" label="职称" />
    <el-table-column prop="expertOrganization" label="单位" />
    <el-table-column prop="projectName" label="项目名称" />
    <el-table-column prop="institutionName" label="医疗机构" />
  </el-table>
</template>
```

### 2. 面谈评分页面

**需要修改的组件**: `InterviewScores.vue`

可以直接使用新增的字段，减少查询次数。

### 3. 决赛结果管理

**需要修改的组件**: `ResultsPublication.vue`

**新增功能**:
1. 设置项目奖项
2. 发布最终结果

**示例代码**:
```javascript
// 设置奖项
async function setAward(projectId, award) {
  await axios.put(`/api/admin/projects/${projectId}/award`, {
    award: award  // 'first', 'second', 'third', 'excellence'
  });
}

// 发布最终结果
async function publishFinalResults(competitionId) {
  await axios.post(`/api/admin/competitions/${competitionId}/publish-final-results`, {});
}
```

---

## ⚠️ 常见问题

### Q1: 为什么会遇到500错误？

**原因**: 数据库中缺少`award`字段

**解决方案**: 执行 `EXECUTE_THIS_SQL.sql` 文件

```bash
# 方法1: 在数据库管理工具中执行
# 方法2: 使用命令行
mysql -h host -P port -u user -p < EXECUTE_THIS_SQL.sql
```

### Q2: 专家姓名显示为"专家5"怎么办？

**原因**: 测试数据中专家姓名就是"专家1-5"

**解决方案**: 执行SQL更新专家姓名（包含在`EXECUTE_THIS_SQL.sql`中）

```sql
UPDATE `sys_user` SET `name` = '李明' WHERE `phone` = '13900139001';
-- ... 其他专家
```

### Q3: 前端代码需要大改吗？

**答案**: 不需要大改，只需要：
1. 移除额外的API查询调用
2. 直接使用新增的字段
3. 新增奖项设置和结果发布功能（如果需要）

### Q4: 是否向后兼容？

**答案**: ⚠️ **部分兼容**
- ✅ 原有字段保持不变
- ✅ 新增字段不影响原有逻辑
- ⚠️ 如果前端代码中对响应数据类型有严格校验，可能需要调整

---

## 📊 性能优化效果

### 优化前

```
前端查询评审任务列表（11个任务）
  → API调用1次
  → 获取11个专家信息（API调用11次）
  → 获取11个项目信息（API调用11次）
总计：23次API调用
```

### 优化后

```
前端查询评审任务列表（11个任务）
  → API调用1次（返回所有关联信息）
总计：1次API调用
```

**性能提升**: API调用减少 **95.7%**（23次 → 1次）

---

## 🚀 迁移步骤

### 步骤1: 执行数据库SQL（必须）

```bash
# 执行 EXECUTE_THIS_SQL.sql
mysql -h gz-cynosdbmysql-grp-2cz8epbz.sql.tencentcdb.com -P 29710 -u root -p < EXECUTE_THIS_SQL.sql
```

### 步骤2: 重启后端应用（如果已执行SQL）

```bash
# 后端应用会自动重启（如果使用了spring-boot-devtools）
# 或手动重启
mvn spring-boot:run
```

### 步骤3: 前端代码适配

1. 移除额外的API查询代码
2. 直接使用新字段：`expertName`, `expertTitle`, `projectName`等
3. 测试验证功能正常

### 步骤4: 测试验证

```bash
# 运行后端测试脚本
python test_api_enhancement.py

# 或访问Swagger文档测试
http://localhost:6161/doc.html
```

---

## 📝 完整API清单

### 无变化的接口

以下接口**没有任何变化**：

- ✅ `GET /api/admin/projects` - 获取项目列表
- ✅ `PUT /api/admin/projects/{id}/group` - 更新项目分组
- ✅ `POST /api/admin/review-tasks` - 分配评审任务
- ✅ `POST /api/admin/projects/{id}/reject` - 拒绝项目
- ✅ `POST /api/admin/review-tasks/{id}/reject` - 拒绝评审
- ✅ `POST /api/admin/competitions/{id}/publish-advancement` - 发布入围结果
- ✅ `GET /api/admin/competitions/{id}/advancement` - 获取入围列表
- ✅ `GET /api/admin/competitions/{id}/adjustment` - 调整入围状态
- ✅ `GET /api/admin/dashboard` - 获取仪表板数据
- ✅ `GET /api/admin/competitions/{id}/statistics` - 获取竞赛统计

### 已变更的接口

- 🔄 `GET /api/admin/review-tasks` - 返回数据结构增强

### 新增的接口

- ⭐ `PUT /api/admin/projects/{id}/award` - 设置项目奖项
- ⭐ `POST /api/admin/competitions/{id}/publish-final-results` - 发布最终结果
- ⭐ `GET /api/admin/competitions/{id}/interview-statistics` - 获取面谈统计

---

## 📞 技术支持

如有问题，请参考以下文档：

1. **FINAL_IMPLEMENTATION_SUMMARY.md** - 实施总结
2. **评审任务API增强实现总结.md** - 技术详情
3. **EXECUTE_THIS_SQL.sql** - 必须执行的SQL

或联系技术支持。

---

**文档版本**: v1.0.0
**最后更新**: 2026-01-27
**维护人**: 开发团队
