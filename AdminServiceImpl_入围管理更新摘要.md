# AdminServiceImpl 入围管理方法更新摘要（已修正）

> **重要更新**：2026-01-27 已修正评分逻辑错误
> - 之前版本错误地假设多个评委打分并计算平均值
> - 现已修正为：每个项目通常只有一个评委打分，使用该单一分数

## 需要添加的代码段

### 1. 在类属性中添加 SysConfigMapper

```java
private final SysConfigMapper sysConfigMapper;
```

### 2. 完整的 getAdvancementCandidates 方法（已修正）

在方法最后，添加阈值读取和达标判定：

```java
// 查找项目的评分（通常每个项目只有一个评委实际打分）
// 如果有多个评分记录，取最新的一个
int completedCount = 0;
ReviewScore projectScore = null;

for (ReviewTask task : tasks) {
    if ("completed".equals(task.getStatus())) {
        completedCount++;
        // 查询评分
        LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
        scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
        ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);

        if (score != null && score.getTotalScore() != null) {
            // 如果是第一个评分，或者这个评分更新时间更晚，则使用这个评分
            if (projectScore == null ||
                (score.getReviewTime() != null && projectScore.getReviewTime() != null &&
                 score.getReviewTime().isAfter(projectScore.getReviewTime()))) {
                projectScore = score;
            }
        }
    }
}

vo.setCompletedReviewCount(completedCount);
vo.setReviewCompleted(completedCount == vo.getTotalReviewCount() && vo.getTotalReviewCount() > 0);

// 设置项目得分（单一分数，不是平均分）
if (projectScore != null && projectScore.getTotalScore() != null) {
    vo.setAverageScore(projectScore.getTotalScore().doubleValue());
}

// 4. 读取入围分数阈值（百分制）
Double thresholdScore = 80.0; // 默认值
try {
    LambdaQueryWrapper<SysConfig> configWrapper = new LambdaQueryWrapper<>();
    configWrapper.eq(SysConfig::getConfigKey, "advancement_score_threshold");
    SysConfig config = sysConfigMapper.selectOne(configWrapper);
    if (config != null && StringUtils.hasText(config.getConfigValue())) {
        thresholdScore = Double.parseDouble(config.getConfigValue());
    }
} catch (Exception e) {
    // 使用默认值
}

// 5. 判定每个项目是否达标（得分 / 7 >= 阈值）
Double finalThreshold = thresholdScore;
candidates.forEach(vo -> {
    if (vo.getAverageScore() != null) {
        double percentScore = vo.getAverageScore() / 7.0; // 转换为百分制
        vo.setQualified(percentScore >= finalThreshold);
    } else {
        vo.setQualified(false);
    }
});

// 6. 统计达标和未达标项目数
long qualifiedCount = candidates.stream().filter(AdvancementCandidateVO::getQualified).count();
long unqualifiedCount = candidates.size() - qualifiedCount;

// 7. 按分组分组，并在每组内按得分降序排序
Map<String, List<AdvancementCandidateVO>> groupedCandidates = candidates.stream()
        .collect(Collectors.groupingBy(
                vo -> vo.getGroupType() + "-" + vo.getGroupCode(),
                Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> list.stream()
                                .sorted(Comparator.comparing(AdvancementCandidateVO::getAverageScore).reversed())
                                .collect(Collectors.toList())
                )
        ));

// 8. 构造返回结果
Map<String, Object> result = new HashMap<>();
result.put("thresholdScore", thresholdScore * 7); // 返回700分制的阈值
result.put("thresholdPercentScore", thresholdScore); // 返回百分制阈值
result.put("totalCount", candidates.size());
result.put("qualifiedCount", qualifiedCount);
result.put("unqualifiedCount", unqualifiedCount);
result.put("groupedCandidates", groupedCandidates);
result.put("allCandidates", candidates.stream()
        .sorted(Comparator.comparing(AdvancementCandidateVO::getAverageScore).reversed())
        .collect(Collectors.toList()));

return result;
```

### 3. 完整的 publishAdvancement 方法（已修正）

```java
@Override
@Transactional
public void publishAdvancement(Long competitionId) {
    // 1. 读取入围分数阈值
    Double thresholdScore = 80.0; // 默认值（百分制）
    try {
        LambdaQueryWrapper<SysConfig> configWrapper = new LambdaQueryWrapper<>();
        configWrapper.eq(SysConfig::getConfigKey, "advancement_score_threshold");
        SysConfig config = sysConfigMapper.selectOne(configWrapper);
        if (config != null && StringUtils.hasText(config.getConfigValue())) {
            thresholdScore = Double.parseDouble(config.getConfigValue());
        }
    } catch (Exception e) {
        // 使用默认值
    }

    // 2. 查询所有书审阶段的项目
    LambdaQueryWrapper<Project> projectWrapper = new LambdaQueryWrapper<>();
    projectWrapper.eq(Project::getCompetitionId, competitionId)
            .in(Project::getStatus, Arrays.asList("submitted", "reviewed"));
    List<Project> projects = projectMapper.selectList(projectWrapper);

    int advancedCount = 0;
    int eliminatedCount = 0;

    // 3. 对每个项目查找评分并判定入围
    for (Project project : projects) {
        // 查询该项目的所有已完成的书审任务
        LambdaQueryWrapper<ReviewTask> taskWrapper = new LambdaQueryWrapper<>();
        taskWrapper.eq(ReviewTask::getProjectId, project.getId())
                .eq(ReviewTask::getReviewType, "review")
                .eq(ReviewTask::getStatus, "completed");
        List<ReviewTask> tasks = reviewTaskMapper.selectList(taskWrapper);

        // 查找项目的评分（通常每个项目只有一个评委实际打分）
        // 如果有多个评分记录，取最新的一个
        ReviewScore projectScore = null;
        for (ReviewTask task : tasks) {
            LambdaQueryWrapper<ReviewScore> scoreWrapper = new LambdaQueryWrapper<>();
            scoreWrapper.eq(ReviewScore::getTaskId, task.getId());
            ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);

            if (score != null && score.getTotalScore() != null) {
                // 如果是第一个评分，或者这个评分更新时间更晚，则使用这个评分
                if (projectScore == null ||
                    (score.getReviewTime() != null && projectScore.getReviewTime() != null &&
                     score.getReviewTime().isAfter(projectScore.getReviewTime()))) {
                    projectScore = score;
                }
            }
        }

        // 如果没有评分，跳过该项目
        if (projectScore == null || projectScore.getTotalScore() == null) {
            continue;
        }

        // 获取项目得分（700分制）
        double totalScore = projectScore.getTotalScore().doubleValue();

        // 转换为百分制
        double percentScore = totalScore / 7.0;

        // 判定入围
        if (percentScore >= thresholdScore) {
            project.setStatus("advanced");
            advancedCount++;
        } else {
            project.setStatus("eliminated");
            eliminatedCount++;
        }

        projectMapper.updateById(project);
    }

    System.out.println(String.format("入围名单发布完成: 竞赛ID=%d, 入围=%d, 淘汰=%d, 阈值=%.1f分(百分制)",
            competitionId, advancedCount, eliminatedCount, thresholdScore));

    // TODO: 发送入围通知
}
```

## 关键修正说明

### ❌ 之前的错误逻辑
```java
// 收集所有评分并计算平均值
List<Double> scores = new ArrayList<>();
for (ReviewTask task : tasks) {
    if ("completed".equals(task.getStatus())) {
        ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);
        if (score != null && score.getTotalScore() != null) {
            scores.add(score.getTotalScore().doubleValue());
        }
    }
}
double avgScore = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
```

### ✅ 修正后的正确逻辑
```java
// 查找唯一的评分（如有多个，取最新的）
ReviewScore projectScore = null;
for (ReviewTask task : tasks) {
    if ("completed".equals(task.getStatus())) {
        ReviewScore score = reviewScoreMapper.selectOne(scoreWrapper);
        if (score != null && score.getTotalScore() != null) {
            if (projectScore == null ||
                score.getReviewTime().isAfter(projectScore.getReviewTime())) {
                projectScore = score;  // 保留最新的评分
            }
        }
    }
}
double totalScore = projectScore.getTotalScore().doubleValue();  // 使用单一分数
```

## AdvancementCandidateVO 字段调整

### 移除的字段
```java
// 已移除（不再需要）
private Double maxScore;
private Double minScore;
```

### 保留的字段（含义已更改）
```java
@ApiModelProperty(value = "评审得分", example = "585.5", notes = "项目的评审总分(700分制)")
private Double averageScore;  // 字段名保留，但含义从"平均分"改为"得分"
```

## 实施步骤

1. ✅ 在 AdminServiceImpl 类的构造方法参数中添加 `SysConfigMapper`
2. ✅ 更新 getAdvancementCandidates 方法 - 使用单一评分逻辑
3. ✅ 替换 publishAdvancement 方法 - 使用单一评分逻辑
4. ✅ 更新 AdvancementCandidateVO - 移除 maxScore 和 minScore
5. ✅ 重新编译和启动应用

## 业务逻辑说明

### 正常流程
1. 项目被分配给多个评委（多个 ReviewTask）
2. **通常只有1个评委实际打分**（1个 ReviewScore）
3. 系统使用这个唯一的评分作为项目得分
4. 得分 ÷ 7 = 百分制得分
5. 百分制得分 ≥ 阈值（默认80分）→ 入围

### 边缘情况
- 如果意外出现多个 ReviewScore：取 reviewTime 最新的一个
- 如果没有 ReviewScore：项目不显示在入围候选列表中

## 测试验证

访问以下接口验证修正结果：

```bash
# 1. 获取入围候选项目
GET http://localhost:6161/api/admin/competitions/1/advancement-candidates

# 预期：每个项目只有一个 averageScore，无 maxScore/minScore
```

---

**最后更新**：2026-01-27
**状态**：✅ 已修正并部署
