# 评审任务API增强 - 返回专家详细信息

## 📋 问题说明

当前 `GET /api/admin/review-tasks` API 只返回 `expertId`，前端无法直接显示专家的姓名、职称、单位等信息。

**当前返回数据**:
```json
{
  "id": 1,
  "expertId": 16,  // ❌ 只有ID
  "projectId": 1,
  "reviewType": "review",
  "status": "pending"
}
```

**期望返回数据**:
```json
{
  "id": 1,
  "expertId": 16,
  "expertName": "李明",     // ✅ 专家姓名
  "expertTitle": "教授",     // ✅ 专家职称
  "expertOrg": "浙江大学医学院",  // ✅ 专家单位
  "projectId": 1,
  "projectName": "品管圈在降低住院患者跌倒发生率中的应用",  // ✅ 项目名称
  "reviewType": "review",
  "status": "pending"
}
```

---

## 🎯 实现方案

### 方案A: 创建VO类（推荐）⭐

**优点**: 数据结构清晰，符合分层架构，便于维护
**缺点**: 需要创建新的VO类和转换逻辑

#### 步骤1: 创建 ReviewTaskVO 类

**文件路径**: `src/main/java/com/medical/competition/vo/ReviewTaskVO.java`

```java
package com.medical.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评审任务视图对象
 */
@ApiModel(description = "评审任务详情")
@Data
public class ReviewTaskVO {

    @ApiModelProperty(value = "任务ID")
    private Long id;

    @ApiModelProperty(value = "竞赛ID")
    private Long competitionId;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "项目编号")
    private String projectNo;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "专家ID")
    private Long expertId;

    @ApiModelProperty(value = "专家姓名")
    private String expertName;

    @ApiModelProperty(value = "专家职称")
    private String expertTitle;

    @ApiModelProperty(value = "专家单位")
    private String expertOrganization;

    @ApiModelProperty(value = "评审类型：review-书评，interview-面谈，final-决赛")
    private String reviewType;

    @ApiModelProperty(value = "任务状态：pending-待评审，confirmed-已确认，completed-已完成")
    private String status;

    @ApiModelProperty(value = "分配时间")
    private LocalDateTime assignTime;

    @ApiModelProperty(value = "确认时间")
    private LocalDateTime confirmTime;

    @ApiModelProperty(value = "完成时间")
    private LocalDateTime completeTime;
}
```

#### 步骤2: 修改 AdminService 接口

**文件路径**: `src/main/java/com/medical/competition/service/AdminService.java`

```java
// 修改返回类型
List<ReviewTaskVO> getReviewTasks(Long competitionId, String reviewType, String status);
```

#### 步骤3: 修改 AdminServiceImpl 实现

**文件路径**: `src/main/java/com/medical/competition/service/impl/AdminServiceImpl.java`

```java
// 需要注入的Mapper
private final UserMapper userMapper;  // ⭐ 新增

@Override
public List<ReviewTaskVO> getReviewTasks(Long competitionId, String reviewType, String status) {
    // 1. 查询评审任务
    LambdaQueryWrapper<ReviewTask> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(ReviewTask::getCompetitionId, competitionId);

    if (StringUtils.hasText(reviewType)) {
        wrapper.eq(ReviewTask::getReviewType, reviewType);
    }
    if (StringUtils.hasText(status)) {
        wrapper.eq(ReviewTask::getStatus, status);
    }

    wrapper.orderByDesc(ReviewTask::getAssignTime);
    List<ReviewTask> tasks = reviewTaskMapper.selectList(wrapper);

    // 2. 转换为VO并填充关联信息
    return tasks.stream().map(task -> {
        ReviewTaskVO vo = new ReviewTaskVO();

        // 复制基本信息
        vo.setId(task.getId());
        vo.setCompetitionId(task.getCompetitionId());
        vo.setProjectId(task.getProjectId());
        vo.setExpertId(task.getExpertId());
        vo.setReviewType(task.getReviewType());
        vo.setStatus(task.getStatus());
        vo.setAssignTime(task.getAssignTime());
        vo.setConfirmTime(task.getConfirmTime());
        vo.setCompleteTime(task.getCompleteTime());

        // 查询并填充专家信息
        User expert = userMapper.selectById(task.getExpertId());
        if (expert != null) {
            vo.setExpertName(expert.getName());
            vo.setExpertTitle(expert.getTitle());
            vo.setExpertOrganization(expert.getOrganization());
        }

        // 查询并填充项目信息
        Project project = projectMapper.selectById(task.getProjectId());
        if (project != null) {
            vo.setProjectNo(project.getProjectNo());
            vo.setProjectName(project.getProjectName());
        }

        return vo;
    }).collect(Collectors.toList());
}
```

#### 步骤4: 修改 AdminController

**文件路径**: `src/main/java/com/medical/competition/controller/AdminController.java`

```java
@ApiOperation(value = "获取评审任务列表", notes = "支持按竞赛、评审类型、状态查询评审任务，包含专家和项目详细信息")
@GetMapping("/review-tasks")
public Result<List<ReviewTaskVO>> getReviewTasks(
        @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId,
        @ApiParam(value = "评审类型") @RequestParam(required = false) String reviewType,
        @ApiParam(value = "任务状态") @RequestParam(required = false) String status) {
    return Result.success(adminService.getReviewTasks(competitionId, reviewType, status));
}
```

#### 步骤5: 创建 UserMapper（如果不存在）

**文件路径**: `src/main/java/com/medical/competition/mapper/UserMapper.java`

```java
package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

---

### 方案B: 使用@TableField注解（简单但不推荐）

**优点**: 改动小，实现快
**缺点**: 破坏了实体类的纯粹性，不符合分层架构

在 ReviewTask 实体类中添加字段：

```java
@TableField(exist = false)  // 表示数据库中不存在该字段
private String expertName;

@TableField(exist = false)
private String expertTitle;

@TableField(exist = false)
private String expertOrganization;

@TableField(exist = false)
private String projectName;
```

在 Service 中手动填充：

```java
List<ReviewTask> tasks = reviewTaskMapper.selectList(wrapper);

tasks.forEach(task -> {
    User expert = userMapper.selectById(task.getExpertId());
    if (expert != null) {
        task.setExpertName(expert.getName());
        task.setExpertTitle(expert.getTitle());
        task.setExpertOrganization(expert.getOrganization());
    }

    Project project = projectMapper.selectById(task.getProjectId());
    if (project != null) {
        task.setProjectName(project.getProjectName());
    }
});

return tasks;
```

---

## 🚀 完整实现代码

### ReviewTaskVO.java（完整代码）

```java
package com.medical.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;

@ApiModel(description = "评审任务详情")
@Data
public class ReviewTaskVO {

    @ApiModelProperty(value = "任务ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "竞赛ID", example = "1")
    private Long competitionId;

    @ApiModelProperty(value = "项目ID", example = "1")
    private Long projectId;

    @ApiModelProperty(value = "项目编号", example = "ZJ2025001")
    private String projectNo;

    @ApiModelProperty(value = "项目名称", example = "品管圈在降低住院患者跌倒发生率中的应用")
    private String projectName;

    @ApiModelProperty(value = "专家ID", example = "16")
    private Long expertId;

    @ApiModelProperty(value = "专家姓名", example = "李明")
    private String expertName;

    @ApiModelProperty(value = "专家职称", example = "教授")
    private String expertTitle;

    @ApiModelProperty(value = "专家单位", example = "浙江大学医学院")
    private String expertOrganization;

    @ApiModelProperty(value = "评审类型", example = "review", notes = "review-书评，interview-面谈，final-决赛")
    private String reviewType;

    @ApiModelProperty(value = "任务状态", example = "pending", notes = "pending-待评审，confirmed-已确认，completed-已完成")
    private String status;

    @ApiModelProperty(value = "分配时间", example = "2025-01-23T09:00:00")
    private LocalDateTime assignTime;

    @ApiModelProperty(value = "确认时间", example = "2025-01-23T10:00:00")
    private LocalDateTime confirmTime;

    @ApiModelProperty(value = "完成时间", example = "2025-01-24T15:00:00")
    private LocalDateTime completeTime;
}
```

### UserMapper.java（完整代码）

```java
package com.medical.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medical.competition.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

### User.java（完整代码 - 如果不存在）

```java
package com.medical.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体
 */
@Data
@TableName("sys_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String phone;

    private String password;

    private String name;

    private String title;

    private String organization;

    private String role;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

---

## 📝 测试验证

### 测试步骤

```bash
# 1. 先执行SQL更新专家姓名
mysql < update_expert_names.sql

# 2. 重启应用
mvn spring-boot:run

# 3. 测试API
curl -X GET "http://localhost:6161/api/admin/review-tasks?competitionId=1&reviewType=review" \
  -H "Authorization: Bearer ${TOKEN}"
```

### 预期返回结果

```json
{
  "code": 200,
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "competitionId": 1,
      "projectId": 1,
      "projectNo": "ZJ2025001",
      "projectName": "品管圈在降低住院患者跌倒发生率中的应用",
      "expertId": 16,
      "expertName": "李明",           // ✅ 显示真实姓名
      "expertTitle": "教授",          // ✅ 显示职称
      "expertOrganization": "浙江大学医学院",  // ✅ 显示单位
      "reviewType": "review",
      "status": "pending",
      "assignTime": "2025-01-23T09:00:00",
      "confirmTime": null,
      "completeTime": null
    }
  ]
}
```

---

## 🎯 建议

**推荐使用方案A（创建VO类）**，理由：
1. ✅ 符合分层架构设计原则
2. ✅ 实体类保持纯粹，不混入业务逻辑
3. ✅ 便于后续扩展和维护
4. ✅ Swagger文档更清晰

**是否需要我帮您实现完整的代码？**

---

**文档版本**: v1.0.0
**创建日期**: 2026-01-27
**维护人**: 系统管理员
