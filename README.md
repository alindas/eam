# 智维 EAM 管理系统 —— 新手入门指南

> 欢迎来到这个项目！本文档的目标是帮助你从零开始，一步一步弄清楚这个项目的每一处代码。不需要死记硬背，跟着思路走，你会发现 Java + Spring Boot 并没有那么难。

---

## 目录

1. [这个项目是干什么的？](#一这个项目是干什么的)
2. [先把项目跑起来](#二先把项目跑起来)
3. [项目结构是怎么组织的？](#三项目结构是怎么组织的)
4. [从一个请求开始，读懂整个流程](#四从一个请求开始读懂整个流程)
5. [读代码的顺序建议](#五读代码的顺序建议)
6. [每个模块详细讲解](#六每个模块详细讲解)
7. [数据库表和 Java 类的对应关系](#七数据库表和-java-类的对应关系)
8. [JWT 登录认证是怎么工作的？](#八jwt-登录认证是怎么工作的)
9. [权限控制是怎么做的？](#九权限控制是怎么做的)
10. [常见的 Spring Boot 注解速查](#十常见的-spring-boot-注解速查)
11. [动手练习：自己加一个接口](#十一动手练习自己加一个接口)
12. [遇到报错怎么办？](#十二遇到报错怎么办)

---

## 一、这个项目是干什么的？

**EAM（Enterprise Asset Management）企业资产管理系统**，中文名"智维EAM管理系统"。

简单来说，这个系统帮助企业管理各种资产（机器、设备、厂房、车辆等），主要功能包括：

- 📋 **资产台账**：登记、查询、盘点企业的所有固定资产
- 🔍 **设备点检**：定期检查设备状态，记录检查结果
- 🔧 **维修管理**：设备故障报修、派工、验收
- 📊 **报表分析**：资产折旧、设备可用率、维修成本等数据分析
- 👥 **用户权限**：不同角色（管理员、点检员、财务等）看到和操作不同的功能

**本项目后端已全部完成，包含以下五个阶段：**

**第一阶段：用户认证 + 系统基础**

| 模块 | 包含内容 |
|------|---------|
| 用户认证 | 账号密码登录、JWT Token 签发与验证 |
| 权限管理 | RBAC 角色权限模型、菜单权限、按钮权限 |
| 用户管理 | 用户增删改查、角色分配 |
| 部门管理 | 树形部门结构 |
| 角色管理 | 角色与菜单权限绑定 |
| 菜单管理 | 系统菜单配置 |
| 字典管理 | 系统字典数据维护 |
| 员工管理 | 员工基本信息与技能标签 |
| 系统配置 | 系统参数键值对配置 |
| 操作日志 | 自动记录接口操作日志 |

**第二阶段：资产管理**

| 模块 | 包含内容 |
|------|---------|
| 资产台账 | 资产登记、查询、分类、状态跟踪 |
| 资产调拨 | 调拨申请、审批流程 |
| 资产借用 | 借用申请、审批、归还 |
| 资产报废 | 报废申请与处理 |
| 资产折旧 | 按月自动计算折旧、折旧记录查询 |
| 资产维修 | 故障报修、派工、维修、验收 |

**第三阶段：点检系统**

| 模块 | 包含内容 |
|------|---------|
| 点检标准 | 标准模板定义与管理 |
| 点检项目 | 检查项定义（阈值、方法、标准值） |
| 点检计划 | 周期计划、自动生成任务 |
| 点检任务 | 任务分配、执行跟踪 |
| 点检记录 | 检查结果录入、异常标记 |

**第四阶段：报表分析**

| 模块 | 包含内容 |
|------|---------|
| 资产报表 | 按状态/分类/部门统计资产分布 |
| 折旧趋势 | 按月折旧趋势分析 |
| 点检报表 | 按状态/部门/计划统计点检情况 |
| 健康排行 | 设备健康度排名 |

**第五阶段：基础数据 + 维保管理 + 预警通知**

| 模块 | 包含内容 |
|------|---------|
| 供应商管理 | 供应商信息、信用等级、合作周期 |
| 位置管理 | 树形位置结构（厂区/车间/产线/工位） |
| 备件管理 | 备件台账、出入库、库存预警 |
| 维保计划 | 周期性维保计划、自动生成维修工单 |
| 知识库 | 故障案例、解决方案、点赞浏览 |
| 站内通知 | 消息推送、已读未读管理 |
| 预警检测 | 资产过保/点检超期/维修超时/库存不足/维保到期 |

---

## 二、先把项目跑起来

> 🎯 **原则：先跑起来，再看代码。** 一个能运行的项目比一堆看不懂的代码更有学习价值。

详细的启动步骤请参考 [Start.md](Start.md)。

跑起来后，用 Postman 或浏览器访问登录接口，看到返回 Token 就说明成功了：

```
POST http://localhost:8080/api/auth/login
{ "username": "admin", "password": "admin123" }
```

---

## 三、项目结构是怎么组织的？

这是一个 **Maven 多模块项目**，把不同职责的代码分别放到不同的子模块里：

```
spring-boot/                    ← 根目录（父项目，只管理依赖版本）
├── pom.xml                     ← 父 POM，统一管理所有子模块的依赖版本
│
├── eam-common/                 ← 【公共工具模块】其他所有模块都会用到的工具类
│   └── com.eam.common
│       ├── core/               ← 核心基础类（统一返回体、分页、基础实体）
│       ├── exception/          ← 自定义异常类
│       ├── constant/           ← 常量定义
│       └── annotation/         ← 自定义注解
│
├── eam-framework/              ← 【框架配置模块】Spring 相关的所有配置
│   └── com.eam.framework
│       ├── config/             ← Spring Security、MyBatis、Web 等配置类
│       ├── security/           ← JWT工具类、认证过滤器、登录用户模型
│       └── aspectj/            ← AOP 切面（操作日志自动记录）
│
├── eam-system/                 ← 【业务核心模块】所有业务逻辑在这里
│   └── com.eam.system
│       ├── domain/             ← 实体类（对应数据库表）
│       ├── mapper/             ← 数据访问层（对应数据库操作）
│       ├── service/            ← 业务逻辑层（接口定义）
│       │   └── impl/           ← 业务逻辑层（接口实现）
│       ├── dto/                ← 数据传输对象（接收前端传来的数据）
│       └── vo/                 ← 视图对象（返回给前端的数据）
│
├── eam-admin/                  ← 【启动模块】项目入口，Controller 在这里
│   └── com.eam
│       ├── EamApplication.java ← ⭐ 启动类，整个项目从这里开始运行
│       └── controller/         ← 控制器层（接收 HTTP 请求）
│
└── sql/                        ← 数据库脚本
    ├── 01_create_tables.sql    ← 系统基础表 + 初始数据
    ├── 02_asset_tables.sql     ← 资产管理表 + 菜单数据
    ├── 03_inspect_tables.sql   ← 点检系统表 + 菜单数据
    ├── 04_report_menus.sql     ← 报表分析菜单
    └── 05_base_and_maintain_tables.sql ← 基础数据/维保/通知表
```

### 为什么要分这么多模块？

**类比理解：** 就像一家公司的不同部门——
- `eam-common` = 行政部（提供所有人都用的基础服务）
- `eam-framework` = IT 部（维护基础设施和配置）
- `eam-system` = 业务部门（干具体的活）
- `eam-admin` = 前台（负责对外接待，即接收 HTTP 请求）

**模块依赖关系：**
```
eam-admin → eam-framework → eam-system → eam-common
```
箭头表示"依赖"，比如 `eam-admin` 依赖 `eam-framework`，就能用框架里的所有类。

---

## 四、从一个请求开始，读懂整个流程

> 🎯 **最好的学习方法：跟着一个完整的请求，看它是怎么一步步被处理的。**

以"登录"这个最常用的接口为例，来看一个请求的完整旅程：

```
前端发送请求
     │
     ▼
【HTTP 请求】POST /api/auth/login  { "username": "admin", "password": "123" }
     │
     ▼
【第1关：Spring Security 过滤器链】
│  JwtAuthenticationFilter.java  ←── eam-framework/security/
│  • 检查请求头里有没有 Token
│  • /api/auth/login 是放行路径，直接通过
     │
     ▼
【第2关：Controller 层接收请求】
│  AuthController.java  ←── eam-admin/controller/
│  • @RestController  标注这是一个控制器
│  • @PostMapping("/login")  标注处理 POST /login 请求
│  • 接收 LoginDTO 参数（用户名+密码）
│  • 调用 authService.login() 方法
     │
     ▼
【第3关：Service 层处理业务逻辑】
│  AuthServiceImpl.java  ←── eam-system/service/impl/
│  • 用 Spring Security 的 AuthenticationManager 验证账号密码
│  • 密码使用 BCrypt 加密比对（数据库里存的是加密后的密码）
│  • 验证成功后，调用 JwtUtils 生成 Token
│  • 返回 Token 和用户信息
     │
     ▼
【第4关：数据访问层查询数据库】
│  SysUserMapper.java  ←── eam-system/mapper/
│  • MyBatis Plus 自动生成的 CRUD 方法
│  • 根据用户名查询用户信息
│  • SQL: SELECT * FROM sys_user WHERE username = 'admin'
     │
     ▼
【第5关：返回响应】
│  • 将结果包装进 Result<T> 统一响应体
│  • Result { code: 200, message: "success", data: { token: "xxx" } }
│  • Spring 自动将 Java 对象转为 JSON 返回给前端
     │
     ▼
前端接收到 Token，后续请求带上这个 Token 即可
```

**关键收获：** 每一层只做自己该做的事，Controller 不写数据库操作，Mapper 不写业务逻辑，这叫**职责分离**，是 Spring Boot 项目的核心设计原则。

---

## 五、读代码的顺序建议

> 🎯 **不要从第一行读到最后一行，要按照"从宏观到微观"的顺序。**

### 第一周：跑通主线流程

**Day 1：看懂项目结构**
- 阅读本 README（你现在在做的事 ✅）
- 打开 `pom.xml`，看有哪些依赖（不需要全懂，认识主要的即可）

**Day 2：读公共模块**
- [`eam-common/core/Result.java`](eam-common/src/main/java/com/eam/common/core/Result.java) — 统一响应体，每个接口都返回这个格式
- [`eam-common/core/BaseEntity.java`](eam-common/src/main/java/com/eam/common/core/BaseEntity.java) — 基础实体，所有数据库表对应的实体类都继承它
- [`eam-common/exception/`](eam-common/src/main/java/com/eam/common/exception/) — 全局异常处理，出错时怎么返回

**Day 3：读实体类和数据库**
- 打开 [`sql/01_create_tables.sql`](sql/01_create_tables.sql)，看 `sys_user` 表有哪些字段
- 对比 [`eam-system/domain/SysUser.java`](eam-system/src/main/java/com/eam/system/domain/SysUser.java)，每个字段是如何对应的

**Day 4：跟着登录流程读代码**
- 按照第四节的流程图，依次打开每个文件，结合注释读懂登录逻辑

**Day 5：读权限控制**
- [`eam-framework/config/SecurityConfig.java`](eam-framework/src/main/java/com/eam/framework/config/SecurityConfig.java) — 哪些接口需要登录，哪些不需要
- [`eam-framework/security/JwtAuthenticationFilter.java`](eam-framework/src/main/java/com/eam/framework/security/JwtAuthenticationFilter.java) — Token 是怎么被验证的

### 第二周：读业务逻辑

选一个你最感兴趣的模块，按 `Controller → Service → Mapper → 数据库` 的顺序读完：

- **用户管理**：`SysUserController` → `ISysUserService` → `SysUserServiceImpl` → `SysUserMapper`
- **部门管理**：`SysDeptController` → `ISysDeptService` → `SysDeptServiceImpl` → `SysDeptMapper`

### 第三周：动手改代码

参考第十一节"动手练习"，自己加一个小功能，是检验自己是否真正理解的最好方式。

---

## 六、每个模块详细讲解

### 6.1 eam-common 公共模块

#### `Result<T>` — 统一响应体

每个接口都用这个格式返回数据，前端永远知道该怎么解析响应：

```java
// 成功时：
Result.success(data)
// 返回：{ "code": 200, "message": "success", "data": {...} }

// 失败时：
Result.fail("用户不存在")
// 返回：{ "code": 500, "message": "用户不存在", "data": null }
```

为什么要这样做？因为 HTTP 状态码（200/404/500）只能表达"请求本身是否成功"，但业务上的"找不到用户"也是 200 请求但业务失败，所以需要在响应体里额外定义业务状态码。

#### `BaseEntity` — 基础实体类

所有数据库表都有一些公共字段（创建时间、更新时间、创建人等），把这些字段放到 `BaseEntity` 里，其他实体类继承它就不用重复写了。这叫**代码复用**。

```java
public class SysUser extends BaseEntity {
    // 只需要写 SysUser 自己独有的字段
    private String username;
    private String password;
    // 创建时间、更新时间等从 BaseEntity 继承，不用再写
}
```

#### 全局异常处理 `GlobalExceptionHandler`

不需要在每个方法里写 `try-catch`，Spring 会把所有未捕获的异常统一转发到这里处理，统一返回标准格式的错误响应。

### 6.2 eam-framework 框架配置模块

#### `SecurityConfig` — Spring Security 配置

这里配置了：
- 哪些接口**不需要**登录就能访问（如 `/auth/login`）
- 哪些接口**需要**登录才能访问（大部分业务接口）
- 密码加密方式（BCrypt）
- 注入 JWT 过滤器

#### `JwtUtils` — JWT 工具类

JWT（JSON Web Token）是一种令牌格式，用于在前端和后端之间传递身份信息。

```
Token 的结构：xxxxx.yyyyy.zzzzz
              Header.Payload.Signature
              头部   .载荷  .签名
```

- **Header**：声明加密算法
- **Payload**：存储用户信息（用户名、角色等），Base64编码，**不是加密**，不要存密码
- **Signature**：用密钥对前两部分签名，防止篡改

#### `JwtAuthenticationFilter` — JWT 认证过滤器

每个请求进来时，这个过滤器会：
1. 从请求头中取出 `Authorization: Bearer xxx` 里的 Token
2. 调用 `JwtUtils` 验证 Token 是否合法、是否过期
3. 如果合法，把用户信息放入 Spring Security 的上下文中，后续处理器就知道"当前用户是谁"了

#### `LogAspect` — 操作日志切面

这是一个 **AOP（面向切面编程）** 的典型应用。

不需要在每个 Controller 方法里手动写"记录日志"的代码，只需要在方法上加 `@Log` 注解，切面会**自动**在方法执行前后记录日志：

```java
@Log(title = "用户管理", businessType = BusinessType.INSERT)
@PostMapping
public Result<Void> addUser(@RequestBody SysUserDTO dto) {
    // 只需要写业务代码，日志记录是自动的
}
```

### 6.3 eam-system 业务核心模块

#### domain（实体类）

对应数据库表的 Java 类。规则：
- 类名 = 表名的驼峰形式（`sys_user` → `SysUser`）
- 字段名 = 列名的驼峰形式（`user_name` → `userName`）
- MyBatis Plus 通过 `@TableName`、`@TableField` 注解建立对应关系

#### mapper（数据访问层）

继承 `BaseMapper<T>` 就自动拥有了基本的增删改查方法，不需要写 SQL：

```java
// 这些方法不需要你实现，MyBatis Plus 自动提供：
userMapper.selectById(1L);                    // 按ID查询
userMapper.selectList(new LambdaQueryWrapper<>...); // 条件查询
userMapper.insert(user);                      // 新增
userMapper.updateById(user);                  // 更新
userMapper.deleteById(1L);                    // 删除（逻辑删除）
```

复杂的多表关联查询需要自己写 SQL，放在 `resources/mapper/` 目录下的 XML 文件里。

#### service（业务逻辑层）

- `ISysUserService`（接口）：定义有哪些方法，是"能做什么"的声明
- `SysUserServiceImpl`（实现）：具体怎么做，是"怎么做"的实现

为什么要接口和实现分开？这是 **面向接口编程** 的原则，便于后期替换实现（比如换一种数据库），调用方不需要改代码。

#### dto 和 vo

**DTO（Data Transfer Object，数据传输对象）**：
- 用于接收前端传来的数据
- 可以做字段校验（`@NotBlank`、`@Size` 等）
- 只包含前端需要传的字段，不是完整的数据库实体

**VO（View Object，视图对象）**：
- 用于向前端返回数据
- 可以隐藏不需要返回的字段（比如密码）
- 可以添加计算字段（比如将部门 ID 转为部门名称）

**为什么不直接用 domain 实体类传来传去？**

因为接口接收的字段、数据库存的字段、返回给前端的字段往往不完全一样，用不同的类分开处理，代码更清晰，安全性也更高（避免把密码等字段误返回给前端）。

---

## 七、数据库表和 Java 类的对应关系

打开 [`sql/01_create_tables.sql`](sql/01_create_tables.sql) 对照查看：

**第一阶段：系统基础表**

| 数据库表 | Java 实体类 | 说明 |
|---------|------------|------|
| `sys_user` | `SysUser.java` | 系统用户 |
| `sys_role` | `SysRole.java` | 角色 |
| `sys_menu` | `SysMenu.java` | 菜单/权限 |
| `sys_user_role` | `SysUserRole.java` | 用户与角色的关联（多对多） |
| `sys_role_menu` | `SysRoleMenu.java` | 角色与菜单的关联（多对多） |
| `sys_dept` | `SysDept.java` | 部门（树形结构） |
| `sys_employee` | `SysEmployee.java` | 员工信息 |
| `sys_dict_type` | `SysDictType.java` | 字典类型（如"资产状态"） |
| `sys_dict_data` | `SysDictData.java` | 字典数据（如"在用"、"报废"） |
| `sys_config` | `SysConfig.java` | 系统配置参数 |
| `sys_oper_log` | `SysOperLog.java` | 操作日志 |

**第二阶段：资产管理表**（[sql/02_asset_tables.sql](sql/02_asset_tables.sql)）

| 数据库表 | Java 实体类 | 说明 |
|---------|------------|------|
| `asset_info` | `AssetInfo.java` | 资产基本信息 |
| `asset_transfer` | `AssetTransfer.java` | 资产调拨记录 |
| `asset_borrow` | `AssetBorrow.java` | 资产借用记录 |
| `asset_scrap` | `AssetScrap.java` | 资产报废记录 |
| `asset_depreciation` | `AssetDepreciation.java` | 资产折旧记录 |
| `asset_repair` | `AssetRepair.java` | 资产维修工单 |

**第三阶段：点检系统表**（[sql/03_inspect_tables.sql](sql/03_inspect_tables.sql)）

| 数据库表 | Java 实体类 | 说明 |
|---------|------------|------|
| `inspect_standard` | `InspectStandard.java` | 点检标准模板 |
| `inspect_item` | `InspectItem.java` | 点检检查项 |
| `inspect_plan` | `InspectPlan.java` | 点检计划 |
| `inspect_task` | `InspectTask.java` | 点检任务 |
| `inspect_record` | `InspectRecord.java` | 点检记录 |
| `inspect_record_item` | `InspectRecordItem.java` | 点检记录明细 |

**第五阶段：基础数据/维保/通知表**（[sql/05_base_and_maintain_tables.sql](sql/05_base_and_maintain_tables.sql)）

| 数据库表 | Java 实体类 | 说明 |
|---------|------------|------|
| `base_supplier` | `BaseSupplier.java` | 供应商信息 |
| `base_location` | `BaseLocation.java` | 位置管理（树形结构） |
| `base_spare_part` | `BaseSparePart.java` | 备件库存 |
| `maintain_plan` | `MaintainPlan.java` | 维保计划 |
| `maintain_knowledge` | `MaintainKnowledge.java` | 维保知识库 |
| `sys_notification` | `SysNotification.java` | 站内通知 |

**多对多关系说明：**

一个用户可以有多个角色，一个角色可以分配给多个用户 → 这就是多对多关系，需要一张**中间表** `sys_user_role` 来记录对应关系：

```
sys_user (用户表)          sys_user_role (中间表)    sys_role (角色表)
user_id = 1   ─────────► user_id=1, role_id=1  ◄──── role_id = 1
user_id = 2   ─────────► user_id=1, role_id=2  ◄──── role_id = 2
              ─────────► user_id=2, role_id=1
```

---

## 八、JWT 登录认证是怎么工作的？

```
第一步：登录，获取 Token
┌─────────────────────────────────────────────────────────────┐
│  1. 前端发送 POST /api/auth/login { username, password }    │
│  2. 后端验证账号密码正确后，生成一个 JWT Token               │
│  3. 后端把 Token 返回给前端                                  │
│  4. 前端把 Token 存到 localStorage 或 Cookie 里              │
└─────────────────────────────────────────────────────────────┘

第二步：带着 Token 访问需要权限的接口
┌─────────────────────────────────────────────────────────────┐
│  1. 前端在每个请求的 Header 里加上：                         │
│     Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...           │
│  2. 后端的 JwtAuthenticationFilter 拦截请求                  │
│  3. 过滤器解析 Token，验证签名、检查是否过期                  │
│  4. Token 合法 → 放行，并设置当前用户信息到安全上下文         │
│  5. Token 非法 → 返回 401 未授权错误                         │
└─────────────────────────────────────────────────────────────┘
```

**Token 长什么样？**

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDg2NDAwfQ.xxxxxx
│                   │ │                                                                       │ │      │
└────── Header ─────┘ └───────────────────── Payload ──────────────────────────────────────┘ └─Sig──┘
```

可以把 Payload 部分粘贴到 [https://jwt.io](https://jwt.io) 解码查看里面存了什么。

---

## 九、权限控制是怎么做的？

本项目使用 **RBAC（Role-Based Access Control，基于角色的访问控制）** 模型：

```
用户 (sys_user)
  │ 分配
  ▼
角色 (sys_role)  ← 比如：系统管理员、点检员、财务人员
  │ 拥有
  ▼
权限/菜单 (sys_menu)  ← 比如：用户管理、资产查询、报表导出
```

**在代码层面如何控制？**

方法一：在 `SecurityConfig` 里配置 URL 规则（粗粒度）
```java
// 只有管理员才能访问 /system/** 路径下的接口
.requestMatchers("/system/**").hasRole("ADMIN")
```

方法二：在 Controller 方法上加注解（细粒度）
```java
// 需要有 sys:user:add 这个权限才能调用这个方法
@PreAuthorize("hasAuthority('sys:user:add')")
@PostMapping
public Result<Void> addUser(...) { ... }
```

权限标识符（如 `sys:user:add`）存储在 `sys_menu` 表的 `perms` 字段里，用户登录时会加载该用户所有角色对应的所有权限，存入 Spring Security 上下文，`@PreAuthorize` 注解再从上下文里取出来对比。

---

## 十、常见的 Spring Boot 注解速查

| 注解 | 用在哪 | 作用 |
|------|--------|------|
| `@SpringBootApplication` | 启动类 | 标注这是 Spring Boot 应用的入口 |
| `@RestController` | Controller 类 | 标注这是一个控制器，方法返回值直接序列化为 JSON |
| `@RequestMapping("/xxx")` | Controller 类 | 设置该控制器的基础路径 |
| `@GetMapping` | Controller 方法 | 处理 GET 请求 |
| `@PostMapping` | Controller 方法 | 处理 POST 请求 |
| `@PutMapping` | Controller 方法 | 处理 PUT 请求（修改） |
| `@DeleteMapping` | Controller 方法 | 处理 DELETE 请求（删除） |
| `@PathVariable` | 方法参数 | 从 URL 路径中取参数，如 `/users/{id}` |
| `@RequestBody` | 方法参数 | 从请求体中取 JSON 数据并转为 Java 对象 |
| `@RequestParam` | 方法参数 | 从 URL 查询参数中取值，如 `?page=1` |
| `@Service` | Service 类 | 标注这是一个业务逻辑组件，Spring 会管理它 |
| `@Repository` | Mapper 类 | 标注这是数据访问组件（MyBatis Plus 中不强制要求） |
| `@Autowired` | 字段/构造器 | 让 Spring 自动注入依赖（推荐用构造器注入） |
| `@Transactional` | Service 方法 | 标注这个方法需要事务（出错时自动回滚） |
| `@TableName` | 实体类 | 指定对应的数据库表名 |
| `@TableId` | 实体类字段 | 指定这是主键字段 |
| `@TableField` | 实体类字段 | 指定对应的数据库列名 |
| `@Valid` | 方法参数 | 触发参数校验（配合 `@NotBlank` 等使用） |
| `@NotBlank` | DTO 字段 | 校验字符串不能为空 |
| `@PreAuthorize` | Controller 方法 | 权限校验，没有权限则返回 403 |

---

## 十一、动手练习：自己加一个接口

> 🎯 **真正理解一个项目，最好的方式是在里面加一个功能。**

### 练习：给员工管理添加一个"根据技能标签查询员工"的接口

**目标：** 实现 `GET /system/employee/skill?skill=电工` 接口，返回拥有指定技能的员工列表。

**步骤：**

**Step 1：在 `SysEmployeeMapper` 中添加查询方法**

```java
// 在 SysEmployeeMapper.java 中添加：
List<SysEmployee> selectBySkill(@Param("skill") String skill);
```

**Step 2：在 Mapper XML 中写 SQL**

在 `resources/mapper/SysEmployeeMapper.xml` 中添加：
```xml
<select id="selectBySkill" resultType="com.eam.system.domain.SysEmployee">
    SELECT * FROM sys_employee
    WHERE del_flag = 0
    AND skill_tags LIKE CONCAT('%', #{skill}, '%')
</select>
```

**Step 3：在 `ISysEmployeeService` 接口中声明方法**

```java
List<SysEmployee> listBySkill(String skill);
```

**Step 4：在 `SysEmployeeServiceImpl` 中实现**

```java
@Override
public List<SysEmployee> listBySkill(String skill) {
    return employeeMapper.selectBySkill(skill);
}
```

**Step 5：在 `SysEmployeeController` 中添加接口**

```java
@GetMapping("/skill")
public Result<List<SysEmployee>> listBySkill(@RequestParam String skill) {
    return Result.success(employeeService.listBySkill(skill));
}
```

**Step 6：测试**

```
GET http://localhost:8080/api/system/employee/skill?skill=电工
Authorization: Bearer <你的 Token>
```

完成！你已经独立走完了一个功能的完整开发流程。

---

## 十二、遇到报错怎么办？

### 看日志的方法

1. IDEA 底部 **Run** 面板 → 查看控制台输出
2. 红色文字是错误，找到第一条 `Caused by:` 往后看，那里才是真正的原因
3. 点击日志中蓝色的文件名可以直接跳转到出错的代码行

### 常见报错速查

| 报错信息 | 原因 | 解决方法 |
|---------|------|---------|
| `Failed to configure a DataSource` | 数据库配置有误 | 检查 `application.yml` 中数据库连接信息 |
| `Access denied for user` | 数据库账号密码错误 | 修改 `application.yml` 中的 `username` 和 `password` |
| `Communications link failure` | 数据库未启动 | 启动 MySQL 服务 |
| `RedisConnectionFailureException` | Redis 未启动 | 启动 Redis 服务 |
| `401 Unauthorized` | 请求没有携带 Token | 请求头加上 `Authorization: Bearer <token>` |
| `403 Forbidden` | 没有权限 | 当前用户的角色没有该接口的权限 |
| `NoSuchBeanDefinitionException` | Bean 未找到 | 检查类上是否有 `@Service`、`@Component` 等注解 |
| `NullPointerException` | 空指针 | 看堆栈找到具体行数，检查对象是否为 null |

### 查找资料的方法

1. **看注释**：本项目的代码有大量中文注释，先把注释读完
2. **搜索引擎**：把完整的报错信息（英文部分）粘贴到 Google 或百度搜索
3. **Spring Boot 官方文档**：[https://spring.io/projects/spring-boot](https://spring.io/projects/spring-boot)
4. **MyBatis Plus 文档**：[https://baomidou.com/](https://baomidou.com/)
5. **问 AI**：把报错信息和相关代码一起粘贴给 AI，描述你想做什么

---

## 附：接口清单（全部阶段）

所有接口都需要在 Header 中携带 `Authorization: Bearer <token>`，登录和注册接口除外。

### 一、认证 & 系统管理

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 认证 | POST | `/api/auth/login` | 登录 |
| 用户 | GET | `/api/system/user/list` | 用户列表（分页） |
| 用户 | POST | `/api/system/user` | 新增用户 |
| 用户 | PUT | `/api/system/user` | 修改用户 |
| 用户 | DELETE | `/api/system/user/{id}` | 删除用户 |
| 用户 | GET | `/api/system/user/{id}` | 获取用户详情 |
| 角色 | GET | `/api/system/role/list` | 角色列表 |
| 角色 | POST | `/api/system/role` | 新增角色 |
| 角色 | PUT | `/api/system/role` | 修改角色 |
| 角色 | DELETE | `/api/system/role/{id}` | 删除角色 |
| 菜单 | GET | `/api/system/menu/list` | 菜单树 |
| 菜单 | POST | `/api/system/menu` | 新增菜单 |
| 部门 | GET | `/api/system/dept/list` | 部门树 |
| 部门 | POST | `/api/system/dept` | 新增部门 |
| 字典 | GET | `/api/system/dict/type/list` | 字典类型列表 |
| 字典 | GET | `/api/system/dict/data/{typeCode}` | 获取字典数据 |
| 员工 | GET | `/api/system/employee/list` | 员工列表 |
| 系统配置 | GET | `/api/system/config/list` | 配置列表 |
| 操作日志 | GET | `/api/system/operlog/list` | 操作日志列表 |

### 二、资产管理

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 资产 | GET | `/api/asset/info/list` | 资产列表（分页） |
| 资产 | GET | `/api/asset/info/{id}` | 资产详情 |
| 资产 | POST | `/api/asset/info` | 新增资产 |
| 资产 | PUT | `/api/asset/info` | 修改资产 |
| 资产 | DELETE | `/api/asset/info/{id}` | 删除资产 |
| 资产 | POST | `/api/asset/info/depreciate` | 计算折旧 |
| 调拨 | GET | `/api/asset/transfer/list` | 调拨列表 |
| 调拨 | POST | `/api/asset/transfer` | 新增调拨 |
| 调拨 | PUT | `/api/asset/transfer/approve` | 审批调拨 |
| 借用 | GET | `/api/asset/borrow/list` | 借用列表 |
| 借用 | POST | `/api/asset/borrow` | 新增借用 |
| 借用 | PUT | `/api/asset/borrow/approve` | 审批借用 |
| 借用 | PUT | `/api/asset/borrow/return/{id}` | 归还资产 |
| 报废 | GET | `/api/asset/scrap/list` | 报废列表 |
| 报废 | POST | `/api/asset/scrap` | 新增报废 |
| 维修 | GET | `/api/asset/repair/list` | 维修工单列表 |
| 维修 | GET | `/api/asset/repair/{id}` | 维修工单详情 |
| 维修 | POST | `/api/asset/repair` | 新增维修工单 |
| 维修 | PUT | `/api/asset/repair` | 修改维修工单 |
| 维修 | DELETE | `/api/asset/repair/{id}` | 删除维修工单 |

### 三、点检系统

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 点检标准 | GET | `/api/inspect/standard/list` | 标准列表 |
| 点检标准 | GET | `/api/inspect/standard/{id}` | 标准详情（含检查项） |
| 点检标准 | POST | `/api/inspect/standard` | 新增标准 |
| 点检标准 | PUT | `/api/inspect/standard` | 修改标准 |
| 点检标准 | DELETE | `/api/inspect/standard/{id}` | 删除标准 |
| 点检计划 | GET | `/api/inspect/plan/list` | 计划列表 |
| 点检计划 | POST | `/api/inspect/plan` | 新增计划 |
| 点检计划 | PUT | `/api/inspect/plan` | 修改计划 |
| 点检计划 | DELETE | `/api/inspect/plan/{id}` | 删除计划 |
| 点检计划 | POST | `/api/inspect/plan/generate/{id}` | 生成任务 |
| 点检记录 | GET | `/api/inspect/record/list` | 记录列表 |
| 点检记录 | GET | `/api/inspect/record/{id}` | 记录详情 |
| 点检记录 | POST | `/api/inspect/record` | 提交记录 |

### 四、报表分析

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 资产报表 | GET | `/api/report/asset` | 资产统计（按状态/分类/部门） |
| 折旧趋势 | GET | `/api/report/depreciation` | 折旧趋势分析 |
| 点检报表 | GET | `/api/report/inspect` | 点检统计 |
| 健康排行 | GET | `/api/report/health` | 设备健康度排名 |

### 五、基础数据

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 供应商 | GET | `/api/basedata/supplier/list` | 供应商列表（分页） |
| 供应商 | GET | `/api/basedata/supplier/{id}` | 供应商详情 |
| 供应商 | POST | `/api/basedata/supplier` | 新增供应商 |
| 供应商 | PUT | `/api/basedata/supplier` | 修改供应商 |
| 供应商 | DELETE | `/api/basedata/supplier/{id}` | 删除供应商 |
| 供应商 | DELETE | `/api/basedata/supplier/batch` | 批量删除供应商 |
| 位置 | GET | `/api/basedata/location/tree` | 位置树 |
| 位置 | GET | `/api/basedata/location/list` | 位置列表（扁平） |
| 位置 | GET | `/api/basedata/location/{id}` | 位置详情 |
| 位置 | POST | `/api/basedata/location` | 新增位置 |
| 位置 | PUT | `/api/basedata/location` | 修改位置 |
| 位置 | DELETE | `/api/basedata/location/{id}` | 删除位置 |
| 备件 | GET | `/api/basedata/sparepart/list` | 备件列表（分页） |
| 备件 | GET | `/api/basedata/sparepart/{id}` | 备件详情 |
| 备件 | POST | `/api/basedata/sparepart` | 新增备件 |
| 备件 | PUT | `/api/basedata/sparepart` | 修改备件 |
| 备件 | DELETE | `/api/basedata/sparepart/{id}` | 删除备件 |
| 备件 | DELETE | `/api/basedata/sparepart/batch` | 批量删除备件 |
| 备件 | PUT | `/api/basedata/sparepart/stock-in` | 备件入库 |
| 备件 | PUT | `/api/basedata/sparepart/stock-out` | 备件出库 |
| 备件 | GET | `/api/basedata/sparepart/low-stock` | 库存不足预警 |

### 六、维保管理

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 维保计划 | GET | `/api/maintain/plan/list` | 计划列表（分页） |
| 维保计划 | GET | `/api/maintain/plan/{id}` | 计划详情 |
| 维保计划 | POST | `/api/maintain/plan` | 新增计划 |
| 维保计划 | PUT | `/api/maintain/plan` | 修改计划 |
| 维保计划 | DELETE | `/api/maintain/plan/{id}` | 删除计划 |
| 维保计划 | PUT | `/api/maintain/plan/complete/{id}` | 完成维保 |
| 维保计划 | POST | `/api/maintain/plan/generate/{id}` | 生成维修工单 |
| 维保计划 | GET | `/api/maintain/plan/due` | 到期提醒列表 |
| 知识库 | GET | `/api/maintain/knowledge/list` | 知识列表（分页） |
| 知识库 | GET | `/api/maintain/knowledge/{id}` | 知识详情 |
| 知识库 | POST | `/api/maintain/knowledge` | 新增知识 |
| 知识库 | PUT | `/api/maintain/knowledge` | 修改知识 |
| 知识库 | DELETE | `/api/maintain/knowledge/{id}` | 删除知识 |
| 知识库 | DELETE | `/api/maintain/knowledge/batch` | 批量删除知识 |
| 知识库 | PUT | `/api/maintain/knowledge/like/{id}` | 点赞 |

### 七、通知 & 预警

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 通知 | GET | `/api/notification/list` | 我的通知列表 |
| 通知 | GET | `/api/notification/unread-count` | 未读数量 |
| 通知 | PUT | `/api/notification/read/{id}` | 标记已读 |
| 通知 | PUT | `/api/notification/read-all` | 全部已读 |
| 通知 | DELETE | `/api/notification/{id}` | 删除通知 |
| 预警 | POST | `/api/notification/check-alerts` | 手动执行预警检测 |

---

*🎉 后端全部 5 个阶段开发已完成！共计 35 张数据表，涵盖用户权限、资产管理、点检巡检、报表分析、基础数据、维保管理、预警通知等完整功能模块。*
