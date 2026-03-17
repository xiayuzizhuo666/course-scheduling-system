# 智慧课程排课系统 v2.0 - 部署指南

## 一、系统要求

### 1.1 硬件要求

| 项目 | 最低配置 | 推荐配置 |
|------|----------|----------|
| CPU | 4核 | 8核以上 |
| 内存 | 8GB | 16GB以上 |
| 硬盘 | 50GB | 100GB SSD |

### 1.2 软件要求

| 软件 | 版本要求 |
|------|----------|
| 操作系统 | Windows 10/11 或 Windows Server 2019+ |
| JDK | 17 或更高版本 |
| MySQL | 8.0 或更高版本 |
| Node.js | 18.0 或更高版本 |
| Maven | 3.8 或更高版本 |

## 二、快速部署

### 2.1 一键部署（推荐）

```batch
# 步骤1：初始化MySQL数据库
scripts\init-mysql.bat

# 步骤2：启动系统
scripts\start-mysql.bat
```

### 2.2 手动部署

#### 步骤1：安装MySQL

1. 下载MySQL 8.0：https://dev.mysql.com/downloads/mysql/
2. 安装时设置root密码为 `123456`（或自定义）
3. 确保MySQL服务已启动

#### 步骤2：创建数据库

```sql
CREATE DATABASE scheduling_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'scheduling'@'%' IDENTIFIED BY 'scheduling123';
GRANT ALL PRIVILEGES ON scheduling_db.* TO 'scheduling'@'%';
FLUSH PRIVILEGES;
```

#### 步骤3：配置后端

编辑 `backend/scheduling-api/src/main/resources/application-mysql.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/scheduling_db?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai
    username: root
    password: 123456  # 修改为你的密码
```

#### 步骤4：启动后端

```batch
cd backend
mvn spring-boot:run -pl scheduling-api -Dspring-boot.run.profiles=mysql -DskipTests
```

#### 步骤5：启动前端

```batch
cd frontend
npm install
npm run dev
```

## 三、数据库配置

### 3.1 连接参数

| 参数 | 默认值 | 说明 |
|------|--------|------|
| 主机 | localhost | MySQL服务器地址 |
| 端口 | 3306 | MySQL端口 |
| 数据库 | scheduling_db | 数据库名称 |
| 用户名 | scheduling | 应用用户 |
| 密码 | scheduling123 | 应用密码 |

### 3.2 数据库表结构

系统启动时会自动创建以下表：

| 表名 | 说明 | 初始数据量 |
|------|------|------------|
| teacher | 教师信息 | 45条 |
| room | 教室信息 | 40条 |
| class_group | 班级信息 | 20条 |
| course | 课程信息 | 60条 |
| semester | 学期信息 | 4条 |
| timetable_assignment | 课表安排 | 自动生成 |
| teacher_preference | 教师偏好 | 可配置 |
| notification | 通知消息 | 系统生成 |

### 3.3 性能优化建议

```sql
-- 添加索引（已自动创建）
CREATE INDEX idx_teacher_department ON teacher(department);
CREATE INDEX idx_room_status ON room(status);
CREATE INDEX idx_course_teacher_class ON course(teacher_id, class_group_id);

-- 定期优化表
OPTIMIZE TABLE teacher, room, class_group, course, timetable_assignment;
```

## 四、系统配置

### 4.1 JVM参数配置

创建 `setenv.bat`（Windows）：

```batch
set JAVA_OPTS=-Xms2g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

### 4.2 日志配置

日志文件位置：`logs/scheduling-api.log`

日志级别配置：
```yaml
logging:
  level:
    root: INFO
    com.ics.edu.scheduling: DEBUG
    org.hibernate.SQL: WARN
```

### 4.3 端口配置

| 服务 | 默认端口 | 修改位置 |
|------|----------|----------|
| 后端API | 8080 | application-mysql.yml |
| 前端Dev | 5173 | vite.config.ts |

## 五、访问系统

### 5.1 访问地址

- 前端界面：http://localhost:5173
- 后端API：http://localhost:8080
- API文档：http://localhost:8080/swagger-ui.html

### 5.2 默认账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | 123456 | 系统管理员 |
| teacher | 123456 | 教师 |
| student | 123456 | 学生 |

## 六、常见问题

### 6.1 端口被占用

```batch
# 查看端口占用
netstat -ano | findstr :8080

# 结束进程
taskkill /F /PID <进程ID>
```

### 6.2 MySQL连接失败

1. 检查MySQL服务是否启动
2. 确认用户名密码正确
3. 检查防火墙设置

### 6.3 前端启动失败

```batch
# 清除缓存重新安装
cd frontend
rmdir /s /q node_modules
del package-lock.json
npm install
```

### 6.4 PDF导出中文乱码

系统会自动检测系统字体，如仍有问题：
1. 确保系统安装了中文字体（如微软雅黑）
2. 或将字体文件放入 `backend/scheduling-api/src/main/resources/fonts/`

## 七、备份与恢复

### 7.1 数据库备份

```batch
mysqldump -u root -p scheduling_db > backup_%date%.sql
```

### 7.2 数据库恢复

```batch
mysql -u root -p scheduling_db < backup_20250316.sql
```

## 八、版本更新

### 8.1 更新步骤

1. 备份数据库
2. 停止服务
3. 更新代码
4. 执行数据库迁移（如有）
5. 重启服务

### 8.2 数据库迁移

系统使用Flyway管理数据库版本，启动时自动执行迁移脚本。

---

**文档版本：** v2.0  
**更新日期：** 2025-03-16
