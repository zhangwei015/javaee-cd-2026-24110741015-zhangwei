# 驾校学员预约与成绩管理系统

JavaEE 课程个人项目：面向驾校的学员、教练、练车预约与考试成绩管理。

- **仓库地址**：https://github.com/zhangwei015/javaee-cd-2026-24110741057-zhangwei
- **仓库命名**：`javaee-cd-年份-学号-姓名拼音` → `javaee-cd-2026-24110741057-zhangwei`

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
javaee-cd-2026-24110741057-zhangwei/
├── src/                  # 主工程源码（完整版实现：过滤链 + Service 校验 + /WEB-INF/views 视图）
├── db/                   # schema.sql 建表 + data.sql 测试数据
├── docs/                 # 运行与部署证据（界面截图、Tomcat 9 部署日志摘录）
├── pom.xml / Dockerfile / docker-compose.yml
├── README.md / DEPLOY.md
├── 实验报告-JavaEE8驾校预约与成绩管理系统.docx   # 八次实验课程报告
└── legacy/
    └── driving-school-management-v2026-12-01/    # 早期版本实现（原样归档，含其 sql/ 与 webapp 根目录 JSP）
```

> `legacy/` 为迁移前的旧仓库 `driving-school-management` 的完整快照，仅供追溯，不参与主工程 Maven 构建；根目录 `src/` 为最终提交版本。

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

> 本项目已由【搭档姓名】在【操作系统 / JDK / Tomcat / MySQL 版本】环境中独立部署成功，证据：<搭档仓库中的部署记录链接或截图路径>。

（该小节按实验六、实验七要求保留，待搭档完成部署后补充真实姓名与环境信息，不得留空提交。）

## 实验报告与证据

- 8 次实验报告：《实验报告-JavaEE8驾校预约与成绩管理系统.docx》（仓库根目录）；
- 界面与部署证据截图：`docs/images/`；
- Tomcat 9 部署日志摘录：`docs/tomcat9-deploy-log-excerpt.txt`。
