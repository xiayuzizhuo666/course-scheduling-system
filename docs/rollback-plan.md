# 数据库迁移回滚方案

## 一、迁移概述

- **源数据库**: H2 内存数据库
- **目标数据库**: MySQL 8.x
- **迁移方式**: Flyway 数据库版本控制

## 二、回滚触发条件

以下情况需要执行回滚：
1. MySQL连接失败，无法在规定时间内恢复
2. 数据迁移过程中出现数据丢失或损坏
3. 功能测试发现严重缺陷
4. 性能测试未达到预期指标

## 三、回滚步骤

### 方案A: 切换回H2数据库（快速回滚）

1. **停止MySQL版本服务**
   ```batch
   taskkill /F /IM java.exe
   ```

2. **使用H2配置启动**
   ```batch
   start-local.bat
   ```

3. **验证H2版本功能**
   - 访问 http://localhost:5173
   - 登录测试: admin / 123456
   - 验证核心功能

### 方案B: MySQL数据恢复

1. **恢复数据库备份**
   ```sql
   DROP DATABASE IF EXISTS course_scheduling;
   CREATE DATABASE course_scheduling DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   USE course_scheduling;
   SOURCE /path/to/backup.sql;
   ```

2. **重启服务**
   ```batch
   start-mysql.bat
   ```

## 四、备份策略

### 迁移前备份

```bash
# MySQL备份命令
mysqldump -u root -p course_scheduling > backup_$(date +%Y%m%d_%H%M%S).sql

# 或使用PowerShell
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
mysqldump -u root -proot course_scheduling > "backup_$timestamp.sql"
```

### 定期备份脚本

```batch
@echo off
set BACKUP_DIR=C:\backups\mysql
set TIMESTAMP=%date:~0,4%%date:~5,2%%date:~8,2%_%time:~0,2%%time:~3,2%
set BACKUP_FILE=%BACKUP_DIR%\course_scheduling_%TIMESTAMP%.sql

if not exist %BACKUP_DIR% mkdir %BACKUP_DIR%
mysqldump -u root -proot course_scheduling > %BACKUP_FILE%
echo Backup completed: %BACKUP_FILE%
```

## 五、验证检查清单

- [ ] 数据库连接正常
- [ ] 用户登录功能正常
- [ ] 学期管理功能正常
- [ ] 排课生成功能正常
- [ ] 数据导出功能正常
- [ ] 通知功能正常

## 六、联系方式

如遇问题，请检查：
1. MySQL服务状态: `net start MySQL80`
2. 数据库连接配置: `application-mysql.yml`
3. 日志文件: `logs/scheduling-api.log`
