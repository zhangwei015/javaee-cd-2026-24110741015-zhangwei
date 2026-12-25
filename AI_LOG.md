# AI_LOG：AI 使用记录

> 本文件按课程纪律记录「prompt 摘要 — AI 输出 — 人工修改 — 运行验证」四段证据。
> **记录原则**：只写真实发生的事；prompt 摘要为复盘整理（对话原文不逐字留存），每条都对应仓库中可核对的提交号与证据文件；未验证的结论不写入。

| 项 | 内容 |
| --- | --- |
| 项目 | 驾校学员预约与成绩管理系统（`javaee-cd-2026-24110741015-zhangwei`） |
| 姓名 / 学号 | 张伟 / 24110741015 |
| 使用工具 | AI 编程助手（对话式代码生成 + 终端命令建议） |
| 记录区间 | 2026-11-04 ~ 2026-12-25 |
| 技术基线（不可妥协） | JavaEE 8 / `javax.*` / Tomcat 9 / JDK 8 / Maven / MySQL 8 / JSP+JSTL+JDBC；禁止 Jakarta EE 9+、Tomcat 10+、Spring Boot、MyBatis、JPA、Thymeleaf |

## 1. 使用纪律（自我约束）

1. 实验一至三不借助 AI 完成编码，AI 仅用于环境排错问答；实验四起允许 AI 辅助，但每次都要留四段证据；
2. AI 输出**先进本地分支跑通**（编译 + 部署 + 页面验证）后才提交，跑不通的一律不提交；
3. AI 给出的方案若与基线冲突，**拒绝并记录**（见 §3），不改基线去迁就工具；
4. AI 生成的文件、截图、日志均人工复核，避免把"看起来成功"的结论写进报告。

## 2. 使用记录

### 记录 01｜2026-11-04　工程骨架（被否决，见 §3-①）

| 段 | 内容 |
| --- | --- |
| 任务 | 给出「驾校学员预约与成绩管理系统」的可运行骨架 |
| prompt 摘要 | "用 Java 做一个驾校预约管理系统，能登录、能建学员、能预约、能记成绩，给我完整工程结构" |
| AI 输出 | Spring Boot 3 骨架：`pom.xml`（`spring-boot-starter-web`、`jakarta.*`）、`application.yml`、`@RestController` |
| 人工修改 | 判定违反基线（Spring Boot + Jakarta + 内嵌 Tomcat 10），整体废弃；保留数据模型思路（学员/教练/预约/成绩 + 状态字段） |
| 运行验证 | 未部署（基线不符，直接否决） |
| 对应提交 | `e8ac360`（初始骨架，后由 `cf7f627` 重构替换） |

### 记录 02｜2026-12-01　重构为 JavaEE 8 WAR 工程

| 段 | 内容 |
| --- | --- |
| 任务 | 把骨架改造成课程基线工程：Servlet + JSP + JDBC，war 打包 |
| prompt 摘要 | "改成 JavaEE8 的 war 工程，只用 javax.servlet，Tomcat9 部署，不要 Spring，依赖越少越好，给我 pom 和目录结构" |
| AI 输出 | `pom.xml`：servlet-api 4.0.1（provided）、jsp-api 2.3.3（provided）、jstl 1.2、mysql-connector-java 8.0.33（runtime）、war 打包、编译目标 1.8；`web.xml` 4.0 骨架 |
| 人工修改 | 手工确认 `provided` 的两个依赖不会被打进 WAR（否则与容器类冲突）；`finalName` 定为 `driving-school` 以固定上下文路径；补 `failOnMissingWebXml=false` |
| 运行验证 | `mvn clean package` → `target/driving-school.war`；投放 Tomcat 9 `webapps` 后访问 `/driving-school/login` 正常 |
| 对应提交 | `cf7f627` |

### 记录 03｜2026-12-01　建表脚本与测试数据

| 段 | 内容 |
| --- | --- |
| 任务 | 设计 5 张表（账号/教练/学员/预约/成绩）与测试数据 |
| prompt 摘要 | "帮我写 MySQL8 建表脚本，学员手机号唯一，预约要有教练每日限额字段，成绩要记录录入人，字符集 utf8mb4" |
| AI 输出 | `db/schema.sql`、`db/data.sql`（3 名教练、5 名学员、4 条成绩） |
| 人工修改 | 补 `daily_limit` 默认值与 3 名教练不同限额（便于验证限额规则）；把 `password` 改为 `CHAR(64)` 存 SHA-256 摘要；预约表补 `idx_appoint_time`、`idx_student` 与两个外键 |
| 运行验证 | `mysql -u root -p < db/schema.sql`、`mysql -u root -p driving_school < db/data.sql` 均成功；`SELECT COUNT(*) FROM student` 返回 5 |
| 对应提交 | `134923f` |

### 记录 04｜2026-12-01　实体层

| 段 | 内容 |
| --- | --- |
| 任务 | 按表结构生成 POJO |
| prompt 摘要 | "按这 5 张表生成 Java 实体类，字段用驼峰，加 getter/setter" |
| AI 输出 | `entity` 下 5 个类 |
| 人工修改 | 预约实体补 `studentName`、`coachName` 两个展示用字段（来自联表查询，不对应表列）；时间字段统一用 `java.sql.Timestamp` 承接 `DATETIME` |
| 运行验证 | 编译通过；DAO 联表映射时两个展示字段有值（列表页显示学员名/教练名） |
| 对应提交 | `8aec898` |

### 记录 05｜2026-12-01　DAO 层

| 段 | 内容 |
| --- | --- |
| 任务 | 5 个表的 JDBC 数据访问 |
| prompt 摘要 | "写 JDBC DAO，全部用 PreparedStatement，try-with-resources，预约列表要联表带出学员名和教练名" |
| AI 输出 | 5 个 DAO 类与联表 `BASE_SELECT` |
| 人工修改 | ① 抽出 `DBUtil` 统一取连接（实验三重构）；② 补 `countByCoachAndDate`、`existsByStudentAndTime` 两个为业务规则服务的统计方法；③ 取消预约改为 `updateStatus` 而非 `DELETE`；④ 复核每条 SQL 均有 `?` 占位符，无字符串拼接 |
| 运行验证 | 页面能列出空表（不报错）；插入测试数据后列表正确显示联表字段 |
| 对应提交 | `1faa13f`、`349f156`、`b695bc4` |

### 记录 06｜2026-12-01　Service 业务规则

| 段 | 内容 |
| --- | --- |
| 任务 | 实现 4 类业务校验，失败给出中文提示 |
| prompt 摘要 | "预约要有这些规则：不能约过去时间、教练同一天不能超过限额、同一学员同一时间不能重复；成绩 0-100 且必须记录录入人；错误提示用中文" |
| AI 输出 | `LoginService`、`StudentService`、`AppointmentService`、`ScoreService` + `ServiceException` |
| 人工修改 | ① 校验顺序调整为先"存在性"后"时间/限额"，避免无意义查询；② 限额提示里带教练名、日期与上限值，便于现场排错；③ 录入人改为由 Servlet 从 Session 取 `real_name`，**不接受前端传参**（防冒名）；④ 手机号正则改为 `^1\d{10}$`（AI 初版允许任意 11 位） |
| 运行验证 | 填过去时间 → 提示"预约时间不能早于当前时间"（截图 `docs/images/05-业务规则拦截过去时间.png`）；合法预约 → 列表出现新记录（`06-预约成功.png`）；重复手机号建档被拒（`03-新增学员成功.png` 为成功路径对照） |
| 对应提交 | `7531612`、`d7dff7b`、`f665223`、`cc75bc8` |

### 记录 07｜2026-12-01　过滤器与 web.xml

| 段 | 内容 |
| --- | --- |
| 任务 | 统一编码 + 登录拦截 |
| prompt 摘要 | "加两个过滤器：UTF-8 编码、未登录跳登录页；登录页和静态资源要放行" |
| AI 输出 | `EncodingFilter`、`AuthFilter`、`web.xml` 的 filter/filter-mapping |
| 人工修改 | ① 明确 `filter-mapping` 声明顺序决定链顺序（编码在前）；② 白名单补 `/health`、`/hello`、`/index.jsp`、`/favicon.ico`、`/css/` 前缀；③ 拦截后用 `/login?timeout=1` 提示而非静默跳转；④ 增加 `session-config`（30 分钟、`http-only`）与 404/500 统一错误页 |
| 运行验证 | 未登录访问 `/students` → 302 到登录页并出现"请先登录后再访问该页面"（`01-登录页与未登录拦截.png`）；注销后再访问仍被拦截（`09-注销后再次被拦截.png`） |
| 对应提交 | `d5dbdfe` |

### 记录 08｜2026-12-01　视图层

| 段 | 内容 |
| --- | --- |
| 任务 | JSP + JSTL 页面（登录、学员、预约、成绩、错误页） |
| prompt 摘要 | "写 JSP 页面，用 JSTL 循环渲染列表，表单 POST 到对应 Servlet，页面要能显示错误提示" |
| AI 输出 | `WEB-INF/views/*.jsp`、`header.jspf`、`footer.jspf`、`style.css` |
| 人工修改 | ① 视图集中放 `WEB-INF/views`，杜绝浏览器直接访问；② 抽取 header/footer 片段，避免 4 个页面重复导航；③ 预约时间输入用 `datetime-local` 并对齐 `yyyy-MM-ddTHH:mm` 解析格式；④ 输出仍为 EL 直接插值（未引入 `c:out`），未做 HTML 转义，此缺口已在需求文档 §8 与架构文档 §6 如实登记为已知风险 |
| 运行验证 | 浏览器逐页走查，中文不乱码；列表字段与联表结果一致（`02-学员列表.png`、`04-预约列表页.png`、`07-成绩列表含录入人.png`） |
| 对应提交 | `cb34643` |

### 记录 09｜2026-12-01　部署与探活

| 段 | 内容 |
| --- | --- |
| 任务 | 脱离 IDE 部署 + 部署后自检 |
| prompt 摘要 | "怎么把 war 丢进 Tomcat9 跑起来？再给我一个能确认数据库通了的接口" |
| AI 输出 | 部署命令、`HealthServlet`（输出 app/java/server/db/status）、`Dockerfile`、`docker-compose.yml` |
| 人工修改 | ① 健康检查改为 GET + `text/plain`，避免被登录拦截（加入白名单）；② 数据库失败时输出 `db=FAILED:<原因>` 与 `status=DEGRADED`，而非直接 500；③ 把配置改为 `DBUtil` 读 `db.properties` 并允许环境变量覆盖；④ Docker 方案因本机未装 Docker 标注为"未实测备选"，不写成已验证 |
| 运行验证 | `copy target\driving-school.war ...\webapps\` 后启动 Tomcat 9，`/health` 输出 `status=UP`、`db=connected`（`08-健康检查页.png`）；部署日志见 `docs/tomcat9-deploy-log-excerpt.txt` 与 `11-Tomcat9部署成功日志.png` |
| 对应提交 | `81c049e`、`9d28d0e` |

### 记录 10｜2026-12-01　实验一：Servlet 生命周期演示

| 段 | 内容 |
| --- | --- |
| 任务 | 为实验一提供可观察的 Servlet 生命周期证据 |
| prompt 摘要 | "加一个 hello 接口，能看到 init/service/destroy 和当前会话次数" |
| AI 输出 | `HelloServlet`（`loadOnStartup=1`） |
| 人工修改 | 加入 `AuthFilter` 白名单（否则演示页会被拦）；输出内容精简为可截图的几行文本 |
| 运行验证 | 访问 `/driving-school/hello` 输出正常（`12-hello接口输出.png`） |
| 对应提交 | `222f646` |

### 记录 11｜2026-12-24　仓库更名与证据整理

| 段 | 内容 |
| --- | --- |
| 任务 | 仓库名不符合课程规范、缺少部署与实验证据 |
| prompt 摘要 | "仓库名要按 javaee-cd-年份-学号-姓名拼音 命名，补部署文档、运行截图和实验报告" |
| AI 输出 | 仓库迁移到 `javaee-cd-2026-24110741015-zhangwei`；新增 `DEPLOY.md`、`docs/images/` 12 张截图、`docs/tomcat9-deploy-log-excerpt.txt`、`Dockerfile`/`docker-compose.yml`、实验报告 docx |
| 人工修改 | ① 学号从旧值更正为 **24110741015**；② 移除此前误引入的他人仓库快照，只保留本项目自有代码与自测证据；③ 逐张核对截图与页面实际内容是否一致，删掉与代码不符的描述 |
| 运行验证 | 仓库迁移后 `git push` 成功，线上目录结构与本地一致；截图与 `/health`、列表页输出逐项对应 |
| 对应提交 | `df04f5f`、`0639668`、`0b34576` |

### 记录 12｜2026-12-25　补齐评审要求的必须文件（本次）

| 段 | 内容 |
| --- | --- |
| 任务 | 评审反馈：缺少 `AI_LOG`、需求文档、架构与数据库文档 |
| prompt 摘要 | "补三份必须文件：AI_LOG、需求文档、架构与数据库文档，内容必须和仓库里的真实代码、表结构、提交记录对得上，不要写没验证过的结论" |
| AI 输出 | `AI_LOG.md`（本文件）、`需求文档.md`（角色/功能/业务规则/非功能/验收对照）、`架构与数据库文档.md`（分层、请求链路、E-R、5 张表字段、并发与安全、部署视图） |
| 人工修改 | ① 逐条对照源码校正规则编号与实现位置（BR-05～BR-08 在 `AppointmentService`）；② 把"未做角色级授权""列表未分页""限额校验无事务"等**已知不足明确写出**，不美化；③ 删除 AI 初稿中"已实现 RBAC""已解决高并发"两类无证据表述；④ README 增加文档导航与命名声明 |
| 运行验证 | 文档中引用的文件路径、类名、表名、截图名逐一在仓库中存在性核对；本轮未改动业务代码，故不重新跑部署，`/health`、登录、预约、成绩四张关键截图沿用 12-24 已核对的证据 |
| 对应提交 | 本次提交（见 `git log` 最新一条） |

## 3. AI 建议与基线冲突的拒绝记录

| 编号 | AI 的建议 | 冲突点 | 处理 | 依据 |
| --- | --- | --- | --- | --- |
| ① | 用 Spring Boot 3 + `jakarta.*` 快速搭 Web 工程 | 基线要求 JavaEE 8 + `javax.*`，且禁止 Spring Boot | **拒绝**，骨架整体废弃，改为 Servlet/JSP/JDBC | `cf7f627` |
| ② | 升级到 Tomcat 10+ 以获得新特性 | Tomcat 10 使用 `jakarta.*`，本项目 `javax.servlet` 会 `ClassNotFoundException` | **拒绝**，固定 Tomcat 9.0.x；在 `DEPLOY.md` 写入该故障分支 | `DEPLOY.md` §七 |
| ③ | 用 Hibernate/JPA 简化 DAO | 基线要求 JDBC + `PreparedStatement` | **拒绝**，保留手写 DAO | `pom.xml` 无 ORM 依赖 |
| ④ | 前端用 Thymeleaf 模板 | 基线要求 JSP + JSTL | **拒绝**，视图仍为 JSP | `cb34643` |
| ⑤ | 引入 Lombok 减少样板代码 | 会影响 JDK 8 编译与 IDE 注解处理，且非课程要求 | **拒绝**，实体手写 getter/setter | `pom.xml` |
| ⑥ | 连接池换成 HikariCP | 非必需，增加依赖与配置面 | **暂缓**，记录为演进项（§8 架构文档） | — |

## 4. 人工把关清单（每次 AI 输出后执行）

- [ ] 编译：`mvn clean package` 通过，产物为 `target/driving-school.war`；
- [ ] 依赖检查：`grep -r "jakarta" src/` 无结果；`pom.xml` 无 Spring/MyBatis/JPA/Thymeleaf；
- [ ] 注入检查：DAO 中无字符串拼接 SQL，全部 `?` 占位符；
- [ ] 越权检查：新增页面/接口是否误加入 `AuthFilter` 白名单；
- [ ] 转义检查：JSP 输出未做 HTML 转义（已知缺口，见需求文档 §8），新增页面不得再引入新的未校验输出；
- [ ] 证据检查：截图/日志与页面实际输出一致，未使用占位图或未跑通的记录；
- [ ] 文档检查：需求编号、类名、表名与代码一致（本次三份文档逐项核对）。

## 5. 局限与声明

1. 本文件中的 prompt 摘要是复盘整理，**不是对话原文的逐字转录**；判断 AI 使用是否属实的依据是提交记录与仓库内可复现的证据文件；
2. 未亲自跑通的方案（如 Docker 部署）在文中一律标注"未实测"，不作为结论；
3. AI 仅用于编码辅助与排错，业务规则、数据库结构与验收结论由本人确认并对结果负责。
