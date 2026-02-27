# 启动指南

## 环境要求

| 工具 | 版本要求 |
|------|---------|
| JDK | 17 |
| IntelliJ IDEA | 2023.x 或更高版本（Community/Ultimate 均可） |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| Maven | 3.8+（IDEA 内置，无需单独安装） |

---

## 第一步：导入项目

1. 打开 IntelliJ IDEA → **File → Open**
2. 选择本项目根目录（即包含 `pom.xml` 的文件夹）
3. 弹出提示时选择 **"Open as Project"**
4. 等待右下角 Maven 索引加载完成（底部进度条消失后继续下一步）

---

## 第二步：配置 JDK 17

1. 菜单栏 **File → Project Structure → Project**
2. SDK 下拉框选择 **Java 17**
   - 如果列表中没有，点击 **Download JDK**，选择版本 `17`，厂商选 `Eclipse Temurin` 或 `Oracle OpenJDK`，点击下载
3. Language Level 同样选 **17**
4. 点击 **OK** 保存

---

## 第三步：准备 MySQL 数据库

打开任意 MySQL 客户端（Navicat、DataGrip、命令行均可），依次执行：

**1. 创建数据库**

```sql
CREATE DATABASE eam_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**2. 按顺序执行建表脚本**

依次打开并执行 `sql/` 目录下的所有脚本文件：

| 顺序 | 文件名 | 内容 |
|------|--------|------|
| 1 | `sql/01_create_tables.sql` | 系统基础表（用户/角色/菜单/部门/字典等11张表）+ 初始管理员数据 |
| 2 | `sql/02_asset_tables.sql` | 资产管理表（资产/调拨/借用/报废/折旧/维修共6张表）+ 菜单权限 |
| 3 | `sql/03_inspect_tables.sql` | 点检系统表（标准/项目/计划/任务/记录共6张表）+ 菜单权限 |
| 4 | `sql/04_report_menus.sql` | 报表分析菜单权限 |
| 5 | `sql/05_base_and_maintain_tables.sql` | 基础数据/维保/通知表（供应商/位置/备件/维保计划/知识库/通知共6张表）+ 菜单权限 + 字典数据 |

> ⚠️ **必须按顺序执行！** 后面的脚本可能依赖前面的表和数据。

---

## 第四步：准备 Redis

- **Windows**：下载 [Redis for Windows](https://github.com/microsoftarchive/redis/releases)，解压后双击 `redis-server.exe` 启动
- **WSL / Linux**：执行 `redis-server` 启动

默认配置为 `localhost:6379`，无需密码，与项目配置一致。

---

## 第五步：修改数据库连接配置

打开 `eam-admin/src/main/resources/application.yml`，找到数据库配置部分，修改为你本地的信息：

```yaml
datasource:
  url: jdbc:mysql://localhost:3306/eam_db?useUnicode=true&characterEncoding=utf8&...
  username: root        # ← 改为你的 MySQL 用户名
  password: root        # ← 改为你的 MySQL 密码
```

---

## 第六步：运行项目

1. 在左侧项目树中展开：`eam-admin → src/main/java → com.eam`
2. 找到 **`EamApplication.java`**，右键 → **Run 'EamApplication'**
3. 查看底部 **Run** 面板的控制台输出，出现以下内容代表启动成功：

```
Started EamApplication in x.xxx seconds
```

---

## 第七步：验证接口

启动成功后，使用以下方式测试登录接口：

**接口地址：** `POST http://localhost:8080/api/auth/login`

**请求体（JSON）：**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**推荐测试工具：**
- **Postman**：[下载地址](https://www.postman.com/downloads/)
- **IDEA HTTP Client**：在 IDEA 中新建 `.http` 文件，直接写请求并点击运行
- **curl 命令行**：
  ```bash
  curl -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}'
  ```

成功响应示例：
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "admin",
    "roles": ["ROLE_ADMIN"]
  }
}
```

后续请求需要在 Header 中携带 Token：
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## 常见问题排查

| 现象 | 原因 | 解决方法 |
|------|------|---------|
| Maven 依赖爆红 | 依赖未下载完成 | 右键根目录 `pom.xml` → **Maven → Reload Project** |
| 找不到 JDK 17 | 未安装 JDK 17 | File → Project Structure → SDK → Download JDK 选 17 |
| 端口 8080 被占用 | 其他应用占用了端口 | 修改 `application.yml` 中 `server.port` 为其他端口（如 `9090`） |
| 数据库连接失败 | 账号密码或数据库名错误 | 检查 `application.yml` 中 datasource 配置 |
| Redis 连接失败 | Redis 未启动 | 启动 Redis，或临时注释掉 `application.yml` 中 Redis 相关配置 |
| 找不到主类 | Maven 模块未加载 | 等待 IDEA 底部索引完成，或执行 Maven Reload |
