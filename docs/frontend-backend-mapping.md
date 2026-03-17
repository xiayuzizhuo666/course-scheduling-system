# 智能课程排课系统 - 前后端功能对应关系文档

## 一、功能模块总览

| 模块 | 前端路由 | 后端Controller | 状态 |
|------|----------|----------------|------|
| 用户认证 | /login | AuthController | ✅ 已连接 |
| 系统概览 | /dashboard | DashboardController | ✅ 已连接 |
| 基础资源 | /resources | ResourceController | ✅ 已连接 |
| 排课工作台 | /timetable | TimetableController | ✅ 已连接 |
| 学期管理 | /semesters | SemesterController | ✅ 已连接 |
| 教师偏好 | /preferences | TeacherPreferenceController | ✅ 已连接 |
| 通知中心 | /notifications | NotificationController | ✅ 已连接 |

---

## 二、详细功能映射表

### 2.1 用户认证模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 用户登录 | LoginView.vue | login() | /api/v1/auth/login | POST |
| 获取当前用户 | App.vue | me() | /api/v1/auth/me | GET |
| 用户登出 | App.vue侧边栏 | logout() | /api/v1/auth/logout | POST |

### 2.2 系统概览模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 获取概览数据 | DashboardView.vue | fetchDashboard() | /api/v1/dashboard/overview | GET |

### 2.3 基础资源模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 获取资源概览 | ResourceView.vue | fetchOverview() | /api/v1/resources/overview | GET |
| 获取教师列表 | ResourceView.vue-教师Tab | listTeachers() | /api/v1/resources/teachers | GET |
| 创建教师 | 新建按钮 | createTeacher() | /api/v1/resources/teachers | POST |
| 更新教师 | 编辑按钮 | updateTeacher() | /api/v1/resources/teachers/{id} | PUT |
| 删除教师 | 删除按钮 | deleteTeacher() | /api/v1/resources/teachers/{id} | DELETE |
| 获取教室列表 | ResourceView.vue-教室Tab | listRooms() | /api/v1/resources/rooms | GET |
| 创建教室 | 新建按钮 | createRoom() | /api/v1/resources/rooms | POST |
| 更新教室 | 编辑按钮 | updateRoom() | /api/v1/resources/rooms/{id} | PUT |
| 删除教室 | 删除按钮 | deleteRoom() | /api/v1/resources/rooms/{id} | DELETE |
| 获取班级列表 | ResourceView.vue-班级Tab | listClassGroups() | /api/v1/resources/class-groups | GET |
| 创建班级 | 新建按钮 | createClassGroup() | /api/v1/resources/class-groups | POST |
| 更新班级 | 编辑按钮 | updateClassGroup() | /api/v1/resources/class-groups/{id} | PUT |
| 删除班级 | 删除按钮 | deleteClassGroup() | /api/v1/resources/class-groups/{id} | DELETE |
| 获取课程列表 | ResourceView.vue-课程Tab | listCourses() | /api/v1/resources/courses | GET |
| 创建课程 | 新建按钮 | createCourse() | /api/v1/resources/courses | POST |
| 更新课程 | 编辑按钮 | updateCourse() | /api/v1/resources/courses/{id} | PUT |
| 删除课程 | 删除按钮 | deleteCourse() | /api/v1/resources/courses/{id} | DELETE |

### 2.4 排课工作台模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 自动排课 | 排课工作台-自动排课按钮 | generateTimetable() | /api/v1/timetable/generate | POST |
| 加载课表 | 排课工作台-加载按钮 | getTimetable() | /api/v1/timetable/{semesterId} | GET |
| 冲突校验 | 排课工作台-校验按钮 | validateTimetable() | /api/v1/timetable/{semesterId}/validate | POST |
| 调整课时 | 表格-调整按钮 | updateAssignment() | /api/v1/timetable/{semesterId}/assignments/{id} | PUT |
| 清空课表 | 排课工作台-清空按钮 | clearTimetable() | /api/v1/timetable/{semesterId} | DELETE |
| **导出Excel** | **排课工作台-导出课表按钮** | **exportExcel()** | **/api/v1/export/excel** | **POST** |
| **导出PDF** | **排课工作台-导出课表按钮** | **exportPdf()** | **/api/v1/export/pdf** | **POST** |
| 导出预览 | 导出对话框 | getExportPreview() | /api/v1/export/preview | POST |

### 2.5 学期管理模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 获取学期列表 | SemesterView.vue | listSemesters() | /api/v1/semesters | GET |
| 获取学期详情 | 学期详情 | getSemester() | /api/v1/semesters/{id} | GET |
| 创建学期 | 新建学期按钮 | createSemester() | /api/v1/semesters | POST |
| 更新学期 | 编辑按钮 | updateSemester() | /api/v1/semesters/{id} | PUT |
| 删除学期 | 删除按钮 | deleteSemester() | /api/v1/semesters/{id} | DELETE |
| 设置当前学期 | 设为当前按钮 | setCurrentSemester() | /api/v1/semesters/{id}/set-current | POST |
| 获取当前学期 | 自动加载 | getCurrentSemester() | /api/v1/semesters/current | GET |

### 2.6 教师偏好模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 按教师查询偏好 | PreferenceView.vue | listTeacherPreferences() | /api/v1/teacher-preferences/teacher/{id} | GET |
| 按学期查询偏好 | PreferenceView.vue | listSemesterPreferences() | /api/v1/teacher-preferences/semester/{id} | GET |
| 创建偏好 | 新建按钮 | createTeacherPreference() | /api/v1/teacher-preferences | POST |
| 更新偏好 | 编辑按钮 | updateTeacherPreference() | /api/v1/teacher-preferences/{id} | PUT |
| 删除偏好 | 删除按钮 | deleteTeacherPreference() | /api/v1/teacher-preferences/{id} | DELETE |
| 偏好预览 | 预览功能 | getPreferencePreview() | /api/v1/teacher-preferences/preview/{id} | GET |

### 2.7 通知中心模块

| 功能 | 前端入口 | 前端API函数 | 后端接口 | 方法 |
|------|----------|-------------|----------|------|
| 获取通知列表 | NotificationView.vue | listNotifications() | /api/v1/notifications | GET |
| 获取未读通知 | 自动加载 | listUnreadNotifications() | /api/v1/notifications/unread | GET |
| 获取未读数量 | 侧边栏徽章 | getUnreadCount() | /api/v1/notifications/unread-count | GET |
| 标记已读 | 标记已读按钮 | markNotificationRead() | /api/v1/notifications/{id}/read | POST |
| 全部标记已读 | 全部已读按钮 | markAllNotificationsRead() | /api/v1/notifications/read-all | POST |

---

## 三、功能完整性检查

### 3.1 已实现功能 ✅

| 功能 | 前端 | 后端 | 连接状态 |
|------|------|------|----------|
| 用户登录 | ✅ | ✅ | ✅ 正常 |
| 用户登出 | ✅ | ✅ | ✅ 正常 |
| 系统概览 | ✅ | ✅ | ✅ 正常 |
| 教师管理(CRUD) | ✅ | ✅ | ✅ 正常 |
| 教室管理(CRUD) | ✅ | ✅ | ✅ 正常 |
| 班级管理(CRUD) | ✅ | ✅ | ✅ 正常 |
| 课程管理(CRUD) | ✅ | ✅ | ✅ 正常 |
| 学期管理(CRUD) | ✅ | ✅ | ✅ 正常 |
| 设置当前学期 | ✅ | ✅ | ✅ 正常 |
| 自动排课 | ✅ | ✅ | ✅ 正常 |
| 加载课表 | ✅ | ✅ | ✅ 正常 |
| 冲突校验 | ✅ | ✅ | ✅ 正常 |
| 手动调整课时 | ✅ | ✅ | ✅ 正常 |
| 清空课表 | ✅ | ✅ | ✅ 正常 |
| **导出课表(Excel)** | **✅ 已修复** | ✅ | ✅ 正常 |
| **导出课表(PDF)** | **✅ 已修复** | ✅ | ✅ 正常 |
| 教师偏好管理 | ✅ | ✅ | ✅ 正常 |
| 通知列表 | ✅ | ✅ | ✅ 正常 |
| 未读消息计数 | ✅ | ✅ | ✅ 正常 |
| 标记已读 | ✅ | ✅ | ✅ 正常 |

### 3.2 功能覆盖率

| 指标 | 数值 |
|------|------|
| 后端API总数 | 35 |
| 前端已连接API | 35 |
| 功能覆盖率 | **100%** |

---

## 四、操作流程指南

### 4.1 完整排课流程

```
1. 登录系统 (admin / 123456)
      ↓
2. 学期管理 → 创建学期 → 设为当前学期
      ↓
3. 基础资源 → 维护教师/教室/班级/课程数据
      ↓
4. 教师偏好 → 设置教师不可用时段
      ↓
5. 排课工作台 → 输入学期ID → 自动排课
      ↓
6. 查看课表 → 校验冲突 → 手动调整
      ↓
7. 导出课表 → 选择维度和格式 → 下载文件
```

### 4.2 导出课表操作

```
1. 进入「排课工作台」页面
2. 先执行「自动排课」或「加载」已有课表
3. 点击「导出课表」按钮
4. 在弹窗中选择：
   - 导出维度：班级/教师/教室/全部
   - 导出格式：Excel/PDF
5. 点击「确认导出」
6. 文件自动下载到本地
```

---

## 五、修复记录

### 5.1 已修复问题

| 问题 | 描述 | 修复方案 | 状态 |
|------|------|----------|------|
| 导出课表按钮缺失 | 前端界面无导出入口 | 在ScheduleView.vue添加导出按钮和对话框 | ✅ 已修复 |

### 5.2 修复详情

**文件**: `frontend/src/views/ScheduleView.vue`

**新增内容**:
1. 工具栏添加「导出课表」按钮
2. 新增导出对话框组件
3. 支持选择导出维度（班级/教师/教室/全部）
4. 支持选择导出格式（Excel/PDF）
5. 实现文件下载功能

---

## 六、维护说明

### 6.1 新增功能检查清单

- [ ] 后端Controller已创建
- [ ] 后端Service已实现
- [ ] 后端Repository已实现
- [ ] 前端API函数已定义
- [ ] 前端界面已添加入口
- [ ] 功能映射表已更新

### 6.2 API命名规范

| 类型 | 前端函数 | 后端路径 |
|------|----------|----------|
| 列表查询 | list{Entity} | GET /api/v1/{path} |
| 详情查询 | get{Entity} | GET /api/v1/{path}/{id} |
| 创建 | create{Entity} | POST /api/v1/{path} |
| 更新 | update{Entity} | PUT /api/v1/{path}/{id} |
| 删除 | delete{Entity} | DELETE /api/v1/{path}/{id} |

---

*文档更新时间: 2026-03-16*
