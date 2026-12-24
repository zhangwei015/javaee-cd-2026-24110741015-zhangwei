# 驾校学员预约与成绩管理系统

## 一、项目简介

本系统面向驾校日常管理场景，围绕 **学员、教练、预约、成绩** 四类核心对象，实现登录鉴权与分角色业务操作：

- **管理员**：查看全部用户（管理员 / 教练 / 学员），登记并查看考试成绩；
- **教练**：查看收到的练车预约，确认或拒绝预约；
- **学员**：查看本人预约记录，选择教练、日期与时段提交练车预约。

## 二、技术栈

| 项目 | 选型 |
| --- | --- |
| 语言 | Java（源码保持 Java 8 兼容写法，编译目标 JDK 11） |
| Web 规范 | JavaEE 8，`javax.servlet.*` / `javax.servlet.jsp.*` / `javax.servlet.http.*`（**未使用** `jakarta.*`） |
| 视图 | JSP + JSTL 1.2 + EL |
| 持久层 | JDBC + `PreparedStatement` |
| 数据库 | MySQL 8 |
| 容器 | Tomcat 9（禁止 Tomcat10+） |
| 构建 | Maven 3.8+，WAR 包部署 |

> 分层结构：`entity`（实体）→ `dao`（数据访问）→ `service`（业务规则）→ `servlet`（控制器），视图位于 `src/main/webapp`，统一编码由 `filter.EncodingFilter` 处理。

## 三、核心功能

1. **登录与会话**：账号密码校验，写入 `HttpSession`；按角色进入管理员 / 教练 / 学员主页；未登录访问受保护页面跳转登录页；注销调用 `session.invalidate()`。
2. **学员预约**：选择教练、预约日期与时段提交；查看本人预约记录与状态。
3. **教练审批**：查看收到的预约，对待确认预约执行确认或拒绝。
4. **成绩管理**：管理员登记考试成绩并查看成绩列表；系统按分数自动判定通过 / 未通过。
5. **基础示例**：`/hello` 演示 Servlet 生命周期与请求响应；`/health` 提供部署健康检查。

## 四、目录结构

```
driving-school-management/
├── pom.xml                              # Maven 依赖与 war 打包配置
├── Dockerfile                           # Tomcat9 + JDK11 镜像构建
├── docker-compose.yml                   # MySQL8 + 应用一键编排
├── DEPLOY.md                            # 从零复现的部署说明
├── sql/
│   └── schema.sql                       # 建库、建表与测试数据
└── src/main/
    ├── resources/
    │   └── db.properties.template       # 数据库连接配置模板（密码外置）
    ├── java/com/drivingschool/
    │   ├── entity/                      # User / Coach / Student / Appointment / Score
    │   ├── util/DBUtil.java             # JDBC 连接与资源关闭工具
    │   ├── dao/                         # 各表 JDBC 数据访问对象
    │   ├── service/                     # 业务规则校验
    │   ├── filter/EncodingFilter.java   # 统一 UTF-8 编码过滤器
    │   └── servlet/                     # 登录/学员/教练/管理员/退出/Hello/Health
    └── webapp/
        ├── login.jsp
        ├── student_home.jsp
        ├── coach_home.jsp
        ├── admin_home.jsp
        └── WEB-INF/web.xml
```

## 五、本地开发启动

1. 准备 JDK 11、Maven 3.8+、MySQL 8；
2. 执行 `sql/schema.sql` 初始化数据库（自动建库 `driving_school`、五张表并写入测试数据）；
3. 复制 `src/main/resources/db.properties.template` 为 `db.properties`，填入本机数据库账号密码；
4. 根目录执行 `mvn clean package` 生成 WAR 包；
5. 将 WAR 放入 Tomcat9 的 `webapps` 目录启动，访问：
   - 登录页：`http://localhost:8080/driving-school/login`
   - 基础示例：`http://localhost:8080/driving-school/hello?name=同学`
   - 健康检查：`http://localhost:8080/driving-school/health`

完整的从零部署步骤、Docker Compose 方式与常见问题排查，见 **[DEPLOY.md](DEPLOY.md)**。

## 六、业务规则

1. 登录：账号或密码为空、与数据库记录不匹配时拒绝登录；登录成功后按角色进入对应主页；
2. 预约：预约日期不能为空，且**不能早于当前日期**；时段不能为空；新预约状态为 `PENDING（待确认）`；
3. 审批：教练仅可对待确认预约执行确认（`CONFIRMED`）或拒绝（`REJECTED`）；
4. 成绩：成绩必须在 **0–100** 之间；**60 分及以上判定 `PASS`（通过）**，否则判定 `FAIL（未通过）`。

## 七、测试账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | 123456 |
| 教练 | coach1 | 123456 |
| 学员 | student1 | 123456 |
| 学员 | student2 | 123456 |

## 八、配对部署验证

> 本节用于记录配对编程中，搭档在其独立环境对本项目的部署验证结果。

- 本项目已由【搭档姓名】在【操作系统 / JDK 版本 / Tomcat9 / MySQL8 环境】中依据 `DEPLOY.md` 独立部署：【成功 / 部分成功 / 未成功】。
- 搭档仓库中对本项目的部署记录、issue 链接或截图：【待补充】。
- 部署预判卡点与实际卡点对照、可复现性评分与改进建议：见课程实验报告实验六 / 实验七章节。
