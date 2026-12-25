# 驾校学员预约与成绩管理系统

JavaEE 课程个人项目：面向驾校的学员、教练、练车预约与考试成绩管理。

- **仓库地址**：https://github.com/zhangwei015/javaee-cd-2026-24110741015-zhangwei
- **仓库命名**：`javaee-cd-年份-学号-姓名拼音` → `javaee-cd-2026-24110741015-zhangwei`
- **姓名 / 学号**：张伟 / 24110741015
- **班级 / 专业**：24软工1 / 软件工程
- **配对搭档**：马家泰

## 文档导航

| 文档 | 用途 |
| --- | --- |
| [需求文档.md](需求文档.md) | 角色与权限、功能需求（FR）、业务规则（BR）、非功能需求（NFR）、验收标准与截图对照 |
| [架构与数据库文档.md](架构与数据库文档.md) | 分层架构与请求链路、类职责、设计决策、E-R 图与 5 张表字段定义、并发与安全设计、部署视图 |
| [AI_LOG.md](AI_LOG.md) | AI 使用记录（prompt 摘要 — AI 输出 — 人工修改 — 运行验证）、与基线的冲突拒绝记录、人工把关清单 |
| [DEPLOY.md](DEPLOY.md) | 可复现部署步骤、验证命令、故障分支 |

**技术栈（严格遵循课程基线）：JavaEE 8（`javax.servlet.*`）+ Tomcat 9 + JDK 8 + Maven 3.9 + MySQL 8 + JSP/JSTL + JDBC。**

- 未使用 Jakarta EE 9+，源码中不存在 `jakarta.*` 包名；
- 未使用 Tomcat 10+，未使用 Spring Boot；
- 项目打包方式为 `war`，上下文路径 `/driving-school`。

## 核心功能

| 模块 | 功能 | 关键业务规则 |
| --- | --- | --- |
| 登录 | 账号密码登录、Session 会话、注销 | 密码以 SHA-256 摘要入库，不存明文 |
| 学员管理 | 学员列表查询、新增学员 | 手机号必须 1 开头 11 位且不可重复 |
| 预约管理 | 新建预约、预约列表、取消预约 | 预约时间不能早于当前时间；同一教练同一天不超过其每日上限；同一学员同一时刻不可重复预约 |
| 成绩管理 | 成绩列表、录入成绩 | 分数 0-100；录入人自动取当前登录账号，成绩留痕 |
| 健康检查 | `/health` 探活页 | 输出 Java 版本、容器版本、数据库连通性 |

## 分层结构

```
浏览器 → Filter(编码/登录) → Servlet(控制器) → Service(业务规则) → DAO(JDBC) → MySQL
                        ↖ JSP + JSTL 视图（/WEB-INF/views，禁止直接访问）
```

```
src/main/java/com/drivingschool
├── entity      实体（User/Student/Coach/Appointment/Score）
├── dao         JDBC DAO，全部使用 PreparedStatement + try-with-resources
├── service     业务校验（ServiceException）
├── web         Servlet 控制器
├── filter      EncodingFilter / AuthFilter
└── util        DBUtil（配置外置）/ PasswordUtil
src/main/webapp
├── WEB-INF/web.xml、WEB-INF/views/*.jsp
├── css/style.css
└── index.jsp
db/schema.sql、db/data.sql
```

## 仓库结构

```
javaee-cd-2026-24110741015-zhangwei/
├── src/                  # 主工程源码（完整版实现：过滤链 + Service 校验 + /WEB-INF/views 视图）
├── db/                   # schema.sql 建表 + data.sql 测试数据
├── docs/                 # 运行与部署证据（界面截图、Tomcat 9 部署日志摘录）
├── pom.xml / Dockerfile / docker-compose.yml
├── README.md / DEPLOY.md
├── 需求文档.md                 # 功能需求、业务规则、验收标准
├── 架构与数据库文档.md          # 架构分层、类职责、E-R 与表结构
├── AI_LOG.md                   # AI 使用四段证据与冲突拒绝记录
└── 实验报告-JavaEE8驾校预约与成绩管理系统.docx   # 八次实验课程报告
```

## 本地开发启动

```bash
# 1. 初始化数据库（MySQL 8）
mysql -u root -p < db/schema.sql
mysql -u root -p driving_school < db/data.sql

# 2. 打包（需 JDK 8）
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_202
mvn clean package

# 3. 部署到 Tomcat 9（war 放进 webapps 即可）
copy target\driving-school.war D:\apache-tomcat-9.0.124\webapps\

# 4. 启动后访问
# http://127.0.0.1:8080/driving-school/login
```

演示账号：`admin / 123456`（另有 `coach01 / 123456`）。

## 部署方式

详细的可复现部署步骤、故障排查与验证命令见 [DEPLOY.md](DEPLOY.md)。

- 首选：独立 Tomcat 9 实例 + 手动投放 WAR（已验证）；
- 备选：Docker（`Dockerfile` + `docker-compose.yml`，本机未安装 Docker，尚未实际验证）。

## 配对部署验证

> 本项目由配对搭档**马家泰**在【操作系统 / JDK / Tomcat / MySQL 版本】环境中独立部署验证，证据：<搭档仓库中的部署记录链接或截图路径>。

（该小节按实验六、实验七要求保留，搭档姓名已填“马家泰”，其部署环境版本与证据链接待搭档完成部署后补充，不得留空提交。）

## 实验报告与证据

- 8 次实验报告：《实验报告-JavaEE8驾校预约与成绩管理系统.docx》（仓库根目录）；
- 界面与部署证据截图：`docs/images/`；
- Tomcat 9 部署日志摘录：`docs/tomcat9-deploy-log-excerpt.txt`。
