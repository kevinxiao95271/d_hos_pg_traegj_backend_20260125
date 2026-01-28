# ⚡ 快速参考：API变动和500错误解决方案

## 🚨 当前问题

您遇到的**所有500错误**都是因为：**数据库中缺少 `award` 字段**

```
错误: Unknown column 'award' in 'field list'
```

## ✅ 立即解决方案

### 在数据库管理工具中执行以下SQL：

```sql
USE d_hos_pinguan_traegj_20260125;

-- 1. 添加award字段（解决500错误）
ALTER TABLE `project` ADD COLUMN `award` varchar(50) DEFAULT NULL AFTER `status`;
CREATE INDEX `idx_award` ON `project`(`award`);

-- 2. 更新专家姓名（避免显示"专家5"）
UPDATE `sys_user` SET `name` = '李明' WHERE `phone` = '13900139001';
UPDATE `sys_user` SET `name` = '王芳' WHERE `phone` = '13900139002';
UPDATE `sys_user` SET `name` = '张伟' WHERE `phone` = '13900139003';
UPDATE `sys_user` SET `name` = '陈静' WHERE `phone` = '13900139004';
UPDATE `sys_user` SET `name` = '刘强' WHERE `phone` = '13900139005';
```

**执行后，500错误即可解决！**

---

## 📋 涉及的接口变化

### 1️⃣ 主要变化：评审任务列表

**接口**: `GET /api/admin/review-tasks`

**变化内容**: 返回数据新增了12个字段

**新增字段**:
```javascript
{
  // 新增：专家信息（重点）⭐
  expertName: "李明",              // 专家姓名
  expertTitle: "教授",             // 专家职称
  expertOrganization: "浙江大学医学院", // 专家单位

  // 新增：项目信息
  projectNo: "ZJ2025001",          // 项目编号
  projectName: "品管圈在...",       // 项目名称
  projectStatus: "submitted",      // 项目状态

  // 新增：其他关联信息
  institutionName: "浙江大学...",   // 医疗机构
  participantName: "张医生",        // 参赛者
  groupType: "basic",              // 分组类型
  groupCode: "A1",                 // 分组代码
  hasScore: false,                 // 是否已评分
  totalScore: null                 // 评分总分
}
```

**原有字段**: 保持不变 ✅

### 2️⃣ 新增接口

| 接口 | 用途 |
|------|------|
| `PUT /api/admin/projects/{id}/award` | 设置项目奖项 |
| `POST /api/admin/competitions/{id}/publish-final-results` | 发布最终结果 |
| `GET /api/admin/competitions/{id}/interview-statistics` | 获取面谈统计 |

### 3️⃣ 无变化的接口

其他所有接口**完全没有变化**：
- ✅ `/api/admin/projects` - 项目管理
- ✅ `/api/admin/competitions/{id}/advancement` - 入围管理
- ✅ `/api/admin/dashboard` - 仪表板
- ✅ 等等...

---

## 🔧 前端需要改什么？

### 场景1: 显示评审任务列表

**修改前** ❌:
```javascript
// 需要额外查询专家信息
const tasks = await getReviewTasks();
for (const task of tasks) {
  const expert = await getExpert(task.expertId);  // 额外API调用
  task.expertName = expert.name;
}
```

**修改后** ✅:
```javascript
// 直接使用返回的数据
const tasks = await getReviewTasks();
// tasks[0].expertName 已经有值了，无需额外查询
```

### 场景2: 显示专家信息

**模板代码**:
```vue
<template>
  <div>
    <!-- 直接使用新字段 -->
    <div>专家：{{ task.expertName }}</div>
    <div>职称：{{ task.expertTitle }}</div>
    <div>单位：{{ task.expertOrganization }}</div>
    <div>项目：{{ task.projectName }}</div>
  </div>
</template>
```

### 场景3: 检查代码中是否有类型校验

如果有类似这样的代码：
```typescript
interface ReviewTask {
  id: number;
  expertId: number;
  // ... 如果定义了严格的类型
}
```

需要更新类型定义，添加新字段：
```typescript
interface ReviewTaskVO {
  id: number;
  expertId: number;
  expertName?: string;      // 新增
  expertTitle?: string;     // 新增
  expertOrganization?: string; // 新增
  projectName?: string;     // 新增
  // ...
}
```

---

## 📊 变化影响评估

| 组件/页面 | 影响程度 | 需要修改 |
|-----------|---------|---------|
| ReviewerManagement.vue | 🟢 低 | 移除额外查询，直接使用新字段 |
| InterviewScores.vue | 🟢 低 | 直接使用新字段 |
| ReviewScores.vue | 🟢 低 | 直接使用新字段 |
| ResultsPublication.vue | 🟡 中 | 新增奖项设置功能 |
| QualificationManagement.vue | 🔴 无 | 无影响（接口未变） |
| RegistrationGrouping.vue | 🔴 无 | 无影响（接口未变） |

---

## 🎯 执行清单

### 后端（必须）
- [ ] 执行SQL添加award字段
- [ ] 执行SQL更新专家姓名
- [ ] 验证应用无500错误

### 前端（建议）
- [ ] 移除获取专家信息的额外API调用
- [ ] 更新TypeScript类型定义（如果有）
- [ ] 直接使用新字段：expertName, expertTitle等
- [ ] 测试评审任务列表页面
- [ ] 测试面谈评分页面

---

## 🔍 验证方法

### 1. 后端验证
```bash
# 运行测试脚本
python test_api_enhancement.py

# 预期结果：[SUCCESS] All tests passed!
```

### 2. 前端验证
```
访问评审任务列表页面
→ 应该能看到专家姓名（如"李明"）
→ 而不是"专家5"
→ 无需点击查看详情就能看到完整信息
```

### 3. Swagger验证
```
访问: http://localhost:6161/doc.html
找到: GET /api/admin/review-tasks
查看响应模型是否包含新字段
```

---

## 💡 常见问题

**Q: 为什么会有500错误？**
A: 数据库缺少award字段，执行SQL即可解决

**Q: 前端必须改代码吗？**
A: 不是必须，但建议移除额外查询，提升性能

**Q: 会影响现有功能吗？**
A: 不会，原有字段和逻辑完全保持不变

**Q: 何时可以使用新功能？**
A: 执行SQL后立即可用

---

**完整文档**: API_CHANGE_GUIDE.md
**SQL文件**: EXECUTE_THIS_SQL.sql
