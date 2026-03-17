# 智能课程排课系统

<p align="center">
  <img src="docs/images/logo.png" alt="智能课程排课系统" width="200">
</p>

<p align="center">
  <strong>基于 Spring Boot + Vue 3 的智能课程排课解决方案</strong>
</p>

<p align="center">
  <a href="#功能特性">功能特性</a> •
  <a href="#技术栈">技术栈</a> •
  <a href="#快速开始">快速开始</a> •
  <a href="#使用指南">使用指南</a> •
  <a href="#api文档">API文档</a> •
  <a href="#贡献指南">贡献指南</a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-orange" alt="Java">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen" alt="Spring Boot">
  <img src="https://img.shields.io/badge/Vue-3.5-brightgreen" alt="Vue">
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="License">
</p>

---

## 目录

- [项目概述](#项目概述)
- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [配置说明](#配置说明)
- [使用指南](#使用指南)
- [API文档](#api文档)
- [数据库设计](#数据库设计)
- [部署指南](#部署指南)
- [性能优化](#性能优化)
- [常见问题](#常见问题)
- [贡献指南](#贡献指南)
- [许可证](#许可证)
- [联系方式](#联系方式)

---

## 项目概述

智能课程排课系统是一个面向高校教务管理的智能化排课解决方案。系统采用贪心算法与规则引擎相结合的方式，自动生成满足各类约束条件的课程表，大幅减轻教务人员的工作负担。

### 核心价值

- **智能排课**: 基于贪心算法自动生成无冲突课表
- **规则引擎**: 支持教师偏好、教室容量、多媒体需求等多维度约束
- **冲突检测**: 实时检测并提示教师、教室、班级冲突
- **可视化展示**: 直观的课表视图，支持多维度查看
- **数据导出**: 支持 Excel/PDF 格式导出课表

---

## 功能特性

### 📚 资源管理

| 模块 | 功能 |
|------|------|
| 教师管理 | 教师信息增删改查、所属院系、职称管理 |
| 教室管理 | 教室信息维护、容量设置、多媒体配置 |
| 班级管理 | 班级信息维护、专业、年级管理 |
| 课程管理 | 课程信息维护、周学时、学生人数 |

### 📅 排课功能

- **自动排课**: 基于贪心算法一键生成课表
- **手动调整**: 支持拖拽式课表调整
- **冲突检测**: 实时检测三类冲突（教师/教室/班级）
- **质量评估**: 排课质量评分与问题识别

### 📊 数据可视化

- **课表视图**: 支持按班级、教师、教室维度查看
- **统计图表**: 资源利用率、排课分布统计
- **Dashboard**: 系统概览与关键指标展示

### 📤 数据导出

- **Excel导出**: 生成格式化的课表Excel文件
- **PDF导出**: 生成可打印的课表PDF文件
- **多维度导出**: 按班级、教师、教室导出

### 🔔 消息通知

- **系统通知**: 排课完成、冲突预警等消息推送
- **消息中心**: 统一的消息查看与管理

---

## 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17+ | 开发语言 |
| Spring Boot | 3.3.5 | 应用框架 |
| Spring Data JPA | 3.3.5 | 数据持久化 |
| Sa-Token | 1.44.0 | 权限认证 |
| Flyway | 10.10.0 | 数据库版本控制 |
| Apache POI | 5.2.5 | Excel处理 |
| iText | 8.0.2 | PDF生成 |
| H2 Database | 2.x | 内存数据库(开发) |
| MySQL | 8.x | 生产数据库 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue.js | 3.5.12 | 前端框架 |
| Vue Router | 4.4.5 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Element Plus | 2.9.1 | UI组件库 |
| Axios | 1.7.7 | HTTP客户端 |
| Vite | 5.4.9 | 构建工具 |
| @antv/g6 | 5.0.51 | 图可视化 |

### 项目架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (Vue 3)                          │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐           │
│  │  Views  │ │ Router  │ │  Store  │ │   API   │           │
│  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘           │
└───────┼──────────┼──────────┼──────────┼───────────────────┘
        │          │          │          │
        └──────────┴──────────┴──────────┘
                       │ HTTP/JSON
        ┌──────────────┴──────────────┐
        │                             │
┌───────┴───────┐           ┌────────┴────────┐
│   API Layer   │           │   Auth Layer    │
│ (Controllers) │           │   (Sa-Token)    │
└───────┬───────┘           └─────────────────┘
        │
┌───────┴───────┐           ┌─────────────────┐
│  Core Layer   │           │  Infra Layer    │
│ (Domain/Rule) │◄─────────►│ (Repository)    │
└───────────────┘           └────────┬────────┘
                                     │
                            ┌────────┴────────┐
                            │    Database     │
                            │   (H2/MySQL)    │
                            └─────────────────┘
```

---

## 环境要求

### 开发环境

| 软件 | 最低版本 | 推荐版本 |
|------|----------|----------|
| JDK | 17 | 21+ |
| Maven | 3.9.0 | 3.9.9 |
| Node.js | 18.0 | 20+ |
| npm | 9.0 | 10+ |

### 生产环境

| 软件 | 说明 |
|------|------|
| MySQL | 8.0+ |
| Redis | 7.0+ (可选) |
| RabbitMQ | 3.12+ (可选) |

### 端口要求

| 端口 | 服务 |
|------|------|
| 8080 | 后端服务 |
| 5173 | 前端开发服务 |
| 3306 | MySQL |
| 5672 | RabbitMQ (可选) |

---

## 快速开始

### 方式一：一键启动（推荐）

Windows 用户可直接运行：

```batch
start-local.bat
```

脚本将自动：
1. 检查环境依赖
2. 检查端口占用
3. 启动后端服务 (H2内存数据库)
4. 启动前端服务

### 方式二：手动启动

#### 1. 克隆项目

```bash
git clone https://github.com/your-org/course-scheduling-system.git
cd course-scheduling-system
```

#### 2. 启动后端

```bash
cd backend
mvn clean install -DskipTests
cd scheduling-api
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

#### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

#### 4. 访问系统

- 前端界面: http://localhost:5173
- 后端API: http://localhost:8080/api/v1
- 健康检查: http://localhost:8080/actuator/health

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 系统管理员 | admin | 123456 |

---

## 项目结构

```
course-scheduling-system/
├── backend/                          # 后端项目
│   ├── scheduling-common/            # 公共模块
│   │   └── src/main/java/
│   │       └── com/ics/edu/scheduling/common/
│   │           ├── exception/        # 异常定义
│   │           └── model/            # 公共模型
│   ├── scheduling-core/              # 核心业务模块
│   │   └── src/main/java/
│   │       └── com/ics/edu/scheduling/core/
│   │           ├── domain/           # 领域模型
│   │           ├── model/            # 业务模型
│   │           ├── rule/             # 规则引擎
│   │           └── service/          # 核心服务
│   ├── scheduling-infrastructure/    # 基础设施模块
│   │   └── src/main/java/
│   │       └── com/ics/edu/scheduling/infrastructure/
│   │           ├── entity/           # JPA实体
│   │           └── repository/       # 数据仓库
│   └── scheduling-api/               # API接口模块
│       └── src/main/java/
│           └── com/ics/edu/scheduling/api/
│               ├── config/           # 配置类
│               ├── controller/       # 控制器
│               └── service/          # 应用服务
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                      # API接口
│   │   ├── components/               # 组件
│   │   ├── store/                    # 状态管理
│   │   ├── views/                    # 页面
│   │   └── router.ts                 # 路由配置
│   └── package.json
├── sql/                              # SQL脚本
│   └── init-mysql.sql                # MySQL初始化
├── docs/                             # 文档
├── start-local.bat                   # 本地启动脚本
├── start-mysql.bat                   # MySQL启动脚本
└── init-mysql.bat                    # MySQL初始化脚本
```

---

## 配置说明

### 后端配置

#### application.yml (默认配置)

```yaml
server:
  port: 8080

spring:
  application:
    name: scheduling-api
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: false
  flyway:
    enabled: true
    baseline-on-migrate: true
```

#### application-local.yml (本地开发)

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:scheduling;DB_CLOSE_DELAY=-1;MODE=MySQL
    driver-class-name: org.h2.Driver
  h2:
    console:
      enabled: true
      path: /h2-console
  flyway:
    enabled: false
```

#### application-mysql.yml (生产环境)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/course_scheduling
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: ${MYSQL_USER:root}
    password: ${MYSQL_PASSWORD:root}
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
```

### 前端配置

#### vite.config.ts

```typescript
export default defineConfig({
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

---

## 使用指南

### 1. 登录系统

1. 访问 http://localhost:5173
2. 输入用户名 `admin` 和密码 `123456`
3. 点击登录进入系统

### 2. 学期管理

1. 进入「学期管理」页面
2. 点击「新建学期」创建新学期
3. 设置当前活跃学期

### 3. 资源维护

1. 进入对应资源管理页面（教师/教室/班级/课程）
2. 进行增删改查操作
3. 确保数据完整性

### 4. 生成课表

1. 进入「排课管理」页面
2. 选择目标学期
3. 点击「生成课表」按钮
4. 系统自动生成无冲突课表

### 5. 查看课表

1. 选择查看维度（班级/教师/教室）
2. 选择具体实体
3. 查看周课表视图

### 6. 导出课表

1. 在课表页面点击「导出」
2. 选择导出格式（Excel/PDF）
3. 下载导出文件

---

## API文档

### 认证接口

#### 登录

```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

**响应:**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "username": "admin",
    "roles": ["SYS_ADMIN"]
  }
}
```

#### 获取当前用户

```http
GET /api/v1/auth/me
Authorization: {token}
```

#### 登出

```http
POST /api/v1/auth/logout
Authorization: {token}
```

### 学期接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/semesters | 获取学期列表 |
| POST | /api/v1/semesters | 创建学期 |
| GET | /api/v1/semesters/{id} | 获取学期详情 |
| PUT | /api/v1/semesters/{id} | 更新学期 |
| DELETE | /api/v1/semesters/{id} | 删除学期 |
| POST | /api/v1/semesters/{id}/set-current | 设置当前学期 |
| GET | /api/v1/semesters/current | 获取当前学期 |

### 资源接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/v1/resources/overview | 获取资源概览 |
| GET | /api/v1/teachers | 获取教师列表 |
| GET | /api/v1/rooms | 获取教室列表 |
| GET | /api/v1/class-groups | 获取班级列表 |
| GET | /api/v1/courses | 获取课程列表 |

### 排课接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/timetable/generate | 生成课表 |
| GET | /api/v1/timetable/{semesterId} | 获取课表 |
| POST | /api/v1/timetable/{semesterId}/validate | 冲突检测 |
| DELETE | /api/v1/timetable/{semesterId} | 清空课表 |

### 导出接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/export/preview | 导出预览 |
| POST | /api/v1/export/excel | 导出Excel |
| POST | /api/v1/export/pdf | 导出PDF |

---

## 数据库设计

### ER图

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   teacher   │     │    room     │     │ class_group │
├─────────────┤     ├─────────────┤     ├─────────────┤
│ id (PK)     │     │ id (PK)     │     │ id (PK)     │
│ name        │     │ code (UQ)   │     │ name        │
│ department  │     │ campus      │     │ major       │
│ title       │     │ capacity    │     │ grade       │
└──────┬──────┘     └──────┬──────┘     └──────┬──────┘
       │                   │                   │
       │    ┌──────────────┼──────────────┐    │
       │    │              │              │    │
       ▼    ▼              ▼              ▼    ▼
┌─────────────────────────────────────────────────┐
│              timetable_assignment               │
├─────────────────────────────────────────────────┤
│ id (PK)                                         │
│ semester_id                                     │
│ course_id (FK) → course.id                      │
│ teacher_id (FK) → teacher.id                    │
│ class_group_id (FK) → class_group.id            │
│ room_id (FK) → room.id                          │
│ day_of_week                                     │
│ period                                          │
└─────────────────────────────────────────────────┘
```

### 主要数据表

| 表名 | 说明 | 主要字段 |
|------|------|----------|
| teacher | 教师信息 | id, name, department, title |
| room | 教室信息 | id, code, campus, capacity, multimedia |
| class_group | 班级信息 | id, name, major, grade |
| course | 课程信息 | id, name, weekly_hours, teacher_id, class_group_id |
| timetable_assignment | 排课安排 | id, semester_id, course_id, day_of_week, period |
| semester | 学期信息 | id, semester_id, name, is_current |
| teacher_preference | 教师偏好 | id, teacher_id, preference_type, day_of_week |
| notification | 消息通知 | id, user_id, title, content, type, is_read |

---

## 部署指南

### Docker部署

```bash
# 构建镜像
docker build -t scheduling-system:latest .

# 运行容器
docker run -d -p 8080:8080 --name scheduling scheduling-system:latest
```

### 传统部署

#### 1. 构建项目

```bash
# 后端
cd backend
mvn clean package -DskipTests

# 前端
cd frontend
npm run build
```

#### 2. 部署后端

```bash
java -jar scheduling-api.jar --spring.profiles.active=mysql
```

#### 3. 部署前端

将 `frontend/dist` 目录部署到 Nginx 或其他静态服务器。

### MySQL部署

```bash
# 1. 初始化数据库
mysql -u root -p < sql/init-mysql.sql

# 2. 启动服务
start-mysql.bat
```

---

## 性能优化

### 已实施的优化

1. **冲突检测优化**: 由全量双循环改为按时段分桶索引
2. **排课算法优化**: 候选教室过滤、最少候选优先、软惩罚启发
3. **数据库索引**: 关键查询字段添加索引
4. **连接池配置**: HikariCP连接池优化

### 性能指标

| 指标 | 数值 |
|------|------|
| 排课生成时间 | < 1s (100门课程) |
| 冲突检测时间 | < 100ms |
| API响应时间 | < 200ms |
| 内存占用 | < 512MB |

---

## 常见问题

### Q1: 端口被占用怎么办？

```bash
# Windows
netstat -ano | findstr :8080
taskkill /F /PID <PID>

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### Q2: MySQL连接失败？

1. 确认MySQL服务正在运行
2. 检查用户名密码是否正确
3. 确认数据库已创建

### Q3: 前端无法访问后端API？

1. 检查后端服务是否启动
2. 确认CORS配置
3. 检查代理配置

### Q4: 排课生成失败？

1. 确认资源数据完整
2. 检查学期是否设置
3. 查看后端日志排查

---

## 贡献指南

我们欢迎所有形式的贡献！

### 开发流程

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

### 代码规范

- Java: 遵循 Google Java Style Guide
- Vue: 遵循 Vue 官方风格指南
- 提交信息: 遵循 Conventional Commits

### 测试要求

- 单元测试覆盖率 > 80%
- 所有测试必须通过
- 新功能需添加对应测试

---

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件。

---

## 联系方式

- **项目主页**: https://github.com/your-org/course-scheduling-system
- **问题反馈**: https://github.com/your-org/course-scheduling-system/issues
- **邮箱**: support@example.com

---

<p align="center">
  Made with ❤️ by ICS EDU Team
</p>
