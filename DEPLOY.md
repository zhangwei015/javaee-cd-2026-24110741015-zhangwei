# 部署文档 DEPLOY.md

本文件目标是：**一个没有参与开发的人，照着做就能把系统跑起来。**

技术基线：JavaEE 8（javax.*）、Tomcat 9、JDK 8、Maven 3.6+、MySQL 8。

---

## 一、环境前提

| 组件 | 版本要求 | 验证命令 | 本次实际环境 |
| --- | --- | --- | --- |
| JDK | 8（本课程固定） | `java -version` | 1.8.0_202 |
| Maven | 3.6 及以上 | `mvn -v` | 3.9.16 |
| Tomcat | **必须是 9.x**（10+ 使用 jakarta.*，本项目无法运行） | 查看 `logs/catalina.out` 首行 Server version | 9.0.124 |
| MySQL | 8.x | `mysql --version` | 8.0.46 |
| 操作系统 | Windows / Linux 均可 | — | Windows 11 |

> 注意：Tomcat 9 与 10 的包名不同。Tomcat 10 会报 `ClassNotFoundException: javax.servlet.http.HttpServlet`，这不是代码问题，是容器版本问题。

## 二、数据库初始化

```bash
# 建库建表（脚本内已 DROP/CREATE 同名库）
mysql -u root -p < db/schema.sql

# 导入测试数据（默认账号 admin/123456，coach01/123456）
mysql -u root -p driving_school < db/data.sql
```

验证：

```bash
mysql -u root -p -e "USE driving_school; SELECT COUNT(*) FROM student; SELECT username,role FROM sys_user;"
```

## 三、修改数据库连接配置

配置在 `src/main/resources/db.properties`，默认指向本机：

```properties
jdbc.url=jdbc:mysql://127.0.0.1:3306/driving_school?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=123456
```

**推荐用环境变量覆盖，不要把生产密码写进配置文件**（`DBUtil` 的读取优先级是 环境变量 > db.properties）：

```bash
set DB_URL=jdbc:mysql://<host>:3306/driving_school?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
set DB_USER=driving
set DB_PASSWORD=<your-password>
```

## 四、构建

```bash
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_202
mvn clean package -DskipTests
```

产物：`target/driving-school.war`。构建成功的标志是日志末尾出现 `BUILD SUCCESS`。

常见失败：
- `mvn` 使用的是 JDK 17/21/26 → 编译期报 `无效的目标发行版: 1.8` 或字节码版本错误。必须先设置 `JAVA_HOME` 指向 JDK 8。
- 依赖下载失败 → 检查 `~/.m2/settings.xml` 是否配置了可用镜像。

## 五、部署到 Tomcat 9

```bash
# 方式 A：手动投放 WAR（本次采用，脱离 IDE）
copy target\driving-school.war D:\apache-tomcat-9.0.124\webapps\

# 方式 B：Linux 服务器
cp target/driving-school.war /opt/tomcat9/webapps/

# 启动
D:\apache-tomcat-9.0.124\bin\startup.bat        # Windows
/opt/tomcat9/bin/startup.sh                     # Linux
```

启动前确认 `JAVA_HOME` 指向 JDK 8；Tomcat 会以 `-Dcatalina.home` 为基准自动解压 WAR。

## 六、验证

```bash
# 1) 探活（不经过登录拦截）
curl http://127.0.0.1:8080/driving-school/health

# 期望输出
# app=driving-school
# java=1.8.0_202
# server=Apache Tomcat/9.0.124
# db=connected
# status=UP

# 2) 未登录访问受保护页，应 302 到 /login
curl -I http://127.0.0.1:8080/driving-school/students

# 3) 浏览器访问
#    http://127.0.0.1:8080/driving-school/login
#    账号 admin / 123456
```

启动日志中应看到：

```
正在部署web应用程序存档文件[...\webapps\driving-school.war]
web应用程序存档文件[...\webapps\driving-school.war]的部署已在[2,126]ms内完成
```

## 七、常见问题（故障分支）

| 现象 | 可能原因 | 排查与处理 |
| --- | --- | --- |
| 404 访问 `/driving-school` | WAR 名与上下文路径不一致；Tomcat 尚未解压完成 | 确认 `webapps` 下 WAR 名为 `driving-school.war`，等待 10-30 秒让 Tomcat 解压 |
| 500 + `ClassNotFoundException: javax.servlet.*` | 用了 Tomcat 10+ | 换回 Tomcat 9.x（本项目不兼容 Jakarta EE） |
| 页面提示"页面出错了" | JSP 编译错误或 SQL 异常 | 看 `logs/localhost.<日期>.log` 的 `JasperException` 栈顶行 |
| 健康检查 `db=FAILED` | 数据库未启动 / 密码错 / 库未建 | 先用 `mysql -u root -p` 手工连接验证；核对 `db.properties` 或环境变量 |
| 中文乱码 | 连接串缺 `characterEncoding=utf8`，或库不是 utf8mb4 | 连接串补参数；`SHOW CREATE DATABASE driving_school;` 确认字符集 |
| 端口冲突 `Address already in use: bind` | 8080 已被占用 | 改 `conf/server.xml` 的 Connector 端口，或用 `netstat -ano | findstr :8080` 找到占用进程 |
| 登录后立即回到登录页 | 浏览器禁用了 Cookie，或 Session 未生效 | 检查 Cookie；确认未使用 `-Djava.security.egd` 之外的会话异常配置 |
| 部署后登录报 405 | 直接 POST 访问 `/logout` | 注销是 GET 链接，请从页面点击 |

## 八、Docker 备选方案（本机未验证）

```bash
mvn clean package -DskipTests
docker compose up -d --build
# 访问 http://127.0.0.1:8080/driving-school/login
```

说明：`Dockerfile` 基于 `tomcat:9.0-jdk8-temurin`，`docker-compose.yml` 同时拉起 MySQL 8 并挂载 `db/schema.sql`、`db/data.sql` 到 `/docker-entrypoint-initdb.d`。本机未安装 Docker，此方案未实测，仅作为换机部署的备选。
