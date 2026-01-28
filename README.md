# 医疗品管竞赛系统

## 项目简介

医疗品管竞赛系统是一个完整的竞赛管理平台，支持医疗机构参与品质管理竞赛的全流程管理，包括项目报名、书面评审、面谈评审、决赛等各个阶段。

## 技术栈

- **后端框架**: Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **ORM框架**: MyBatis Plus 3.5.3.1
- **安全框架**: Spring Security
- **认证方式**: JWT
- **构建工具**: Maven
- **JDK版本**: 1.8+

## 功能特性

### 多角色支持
- **参赛者**: 医院项目负责人，负责项目报名和材料提交
- **评审专家**: 负责项目评审打分
- **组委会**: 负责竞赛组织管理
- **管理员**: 系统超级管理员

### 完整的竞赛流程
1. **报名阶段**: 项目报名、基本信息填写、参与人员管理
2. **书审阶段**: 专家评审、评分管理、入围筛选
3. **面谈阶段**: 面谈分组、现场评审
4. **决赛阶段**: 最终评审、结果公布

### 核心功能模块
- 用户认证与权限管理
- 竞赛创建与管理
- 项目报名与审核
- 评审任务分配
- 评分系统
- 文件上传下载
- 数据统计与报表

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+

### 数据库配置
1. 创建数据库：`d_hos_pinguan_traegj_20260125`
2. 执行建表脚本：`src/main/resources/sql/schema.sql`
3. 导入初始数据：`src/main/resources/sql/init_data.sql`

### 启动应用
```bash
# 克隆项目
git clone [项目地址]

# 进入项目目录
cd d_hos_pg_traegj_backend_20260125

# 编译项目
mvn clean compile

# 启动应用
mvn spring-boot:run
```

应用启动后访问：http://localhost:6161

### 测试接口
```bash
# 健康检查
curl http://localhost:6161/api/test/hello

# 用户登录
curl -X POST http://localhost:6161/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone":"13800138001","password":"123456"}'
```

## 测试账号

### 参赛者账号
- 手机号: `13800138001`, 密码: `123456` (浙江大学医学院附属第二医院-张医生)
- 手机号: `13800138002`, 密码: `123456` (浙江省中医院-李医生)

### 评审专家账号
- 手机号: `13900139001`, 密码: `123456` (专家1)
- 手机号: `13900139002`, 密码: `123456` (专家2)

### 组委会账号
- 手机号: `18000180001`, 密码: `123456` (组委会管理员)

### 管理员账号
- 手机号: `19000190001`, 密码: `123456` (系统管理员)

## API文档

详细的API接口文档请参考：[前端开发API接口文档.md](前端开发API接口文档.md)

### 主要接口

#### 认证接口
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/me` - 获取当前用户信息

#### 竞赛管理
- `GET /api/competitions/available` - 获取可参加的竞赛列表
- `GET /api/competitions/{id}` - 获取竞赛详情
- `POST /api/competitions` - 创建竞赛

#### 项目管理
- `POST /api/projects/register` - 项目报名
- `GET /api/projects/my/{competitionId}` - 获取用户项目

## 数据库设计

### 核心表结构
- `sys_user` - 用户表
- `medical_institution` - 医疗机构表
- `competition` - 竞赛表
- `project` - 参赛项目表
- `project_member` - 项目成员表
- `review_task` - 评审任务表
- `review_score` - 评审评分表

详细的数据库设计请参考：`src/main/resources/sql/schema.sql`

## 项目结构

```
src/main/java/com/medical/competition/
├── MedicalCompetitionApplication.java  # 启动类
├── common/                             # 通用类
├── config/                             # 配置类
├── controller/                         # 控制器
├── dto/                               # 数据传输对象
├── entity/                            # 实体类
├── enums/                             # 枚举类
├── mapper/                            # 数据访问层
├── service/                           # 业务逻辑层
└── util/                              # 工具类
```

## 开发指南

### 代码规范
- 使用Lombok简化代码
- 统一使用Result类包装响应结果
- 实体类使用MyBatis Plus注解
- 服务层使用事务注解

### 安全配置
- JWT Token认证
- 基于角色的权限控制
- 密码BCrypt加密
- CORS跨域支持

### 数据库操作
- 使用MyBatis Plus简化CRUD操作
- 支持逻辑删除
- 自动填充创建时间和更新时间
- 分页查询支持

## 部署说明

### 生产环境配置
1. 修改数据库连接配置
2. 配置JWT密钥
3. 设置文件上传路径
4. 配置日志输出
5. 启用生产环境配置

### Docker部署
```dockerfile
FROM openjdk:8-jre-alpine
COPY target/quality-competition-1.0.0.jar app.jar
EXPOSE 6161
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 测试

### 单元测试
```bash
mvn test
```

### 集成测试
详细的测试流程请参考：[API测试文档.md](API测试文档.md)

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 版本历史

### v1.0.0 (2025-01-25)
- 项目初始化
- 基础架构搭建
- 用户认证系统
- 竞赛管理基础功能
- 项目报名功能

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

如有问题或建议，请联系项目维护者。

## 致谢

感谢所有为这个项目做出贡献的开发者。

---

**注意**: 这是一个医疗品管竞赛管理系统，请确保在生产环境中正确配置安全设置和数据库连接。