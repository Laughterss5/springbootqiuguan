# 数据库表导出方案

根据您的项目配置和提供的截图，您正在使用 Navicat Premium 管理名为 `venue_reservation` 的 MySQL 数据库。以下是几种导出数据库表的常用方法。

## 1. 使用 Navicat 导出 (推荐)

由于您已经在运行 Navicat，这是最直观的方法。

### 导出为 SQL 文件 (包含结构和数据)
1. 在 Navicat 左侧连接树中，右键点击数据库 `venue_reservation` 或特定的表。
2. 选择 **“转储 SQL 文件...” (Dump SQL File...)** -> **“结构和数据” (Structure & Data)**。
3. 选择保存位置并命名文件。
4. 点击 **“开始”** 即可导出完整的 `.sql` 备份。

### 导出为 Excel/CSV 等格式
1. 在 Navicat 中打开具体的表。
2. 点击顶部工具栏的 **“导出向导” (Export Wizard)**。
3. 选择所需的格式（如 Excel 文件 `.xlsx`, CSV 文件 `.csv` 等）。
4. 按照向导步骤选择要导出的列和保存路径，最后点击 **“开始”**。

## 2. 使用命令行导出 (mysqldump)

如果您希望通过命令行进行快速备份，可以使用 MySQL 自带的工具。根据您的 `application.properties` 配置：

- **数据库名**: `venue_reservation`
- **用户名**: `root`
- **密码**: `root`

### 导出整个数据库
打开终端（PowerShell 或 CMD），运行以下命令：
```powershell
mysqldump -u root -p venue_reservation > backup.sql
```
*运行后会提示输入密码，输入 `root` 即可。*

### 导出特定的表
如果您只想导出某几张表（例如 `announcement` 和 `user`）：
```powershell
mysqldump -u root -p venue_reservation announcement user > tables_backup.sql
```

## 3. 注意事项
- **字符集**: 建议在导出时确保使用 `utf8mb4` 或 `utf8` 以防中文乱码。
- **权限**: 确保您的数据库用户有足够的权限执行导出操作（当前 `root` 用户权限通常是足够的）。
- **文件路径**: 在命令行导出时，请确保您有权在当前目录下写入文件。
