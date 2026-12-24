# 部署说明（DEPLOY.md）

本文件面向**没有参与开发的人**，照着即可从零把「驾校学员预约与成绩管理系统」部署起来。技术基线固定为 **JavaEE8（`javax.*`）+ Tomcat9 + JDK11 + Maven3.8+ + MySQL8**，不使用 Tomcat10+、不引入 `jakarta.*`。

## 一、环境前提

| 组件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | 8 或 11 | 源码保持 Java 8 兼容写法 |
| Maven | 3.8+ | 构建 WAR 包 |
| 数据库 | MySQL 8.0 | 字符集 utf8mb4 |
| 容器（可选） | Docker + Docker Compose | 方式二使用 |
| 应用服务器 | Tomcat 9.0 | 禁止 Tomcat10+ |

## 二、方式一：本地 Tomcat9 部署

### 1. 构建 WAR 包

在项目根目录（含 `pom.xml`）执行：

```bash
mvn clean package
```

构建成功后，WAR 包位于 `target/driving-school.war`。

### 2. 初始化数据库

方式 A：命令行导入脚本

```bash
mysql -u root -p < sql/schema.sql
```

方式 B：用 Navicat / DBeaver 等客户端，执行 `sql/schema.sql` 中的全部 SQL。

脚本会自动创建数据库 `driving_school`、五张表（`sys_user`、`coach`、`student`、`appointment`、`score`）并写入测试数据。

### 3. 配置数据库连接（密码外置）

复制配置模板：

```bash
cp src/main/resources/db.properties.template src/main/resources/db.properties
```

编辑 `db.properties`，把 `jdbc.user`、`jdbc.password` 改成本机 MySQL 的账号密码：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://localhost:3306/driving_school?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false
jdbc.user=root
jdbc.password=你的数据库密码
```

> 重新执行 `mvn clean package` 后，配置随 WAR 一起打包；`db.properties` 已在 `.gitignore` 中忽略，不会提交密码。
> 服务器/容器部署时，也可用环境变量 `DB_URL`、`DB_USER`、`DB_PASSWORD` 覆盖配置，无需改文件。

### 4. 部署到 Tomcat9

1. 把 `target/driving-school.war` 复制到 Tomcat9 的 `webapps` 目录；
2. 启动 Tomcat：
   - Linux：`bin/startup.sh`
   - Windows：双击 `bin/startup.bat`
3. 等待控制台出现部署成功日志，访问应用。

### 5. 验证访问

- 登录页：`http://localhost:8080/driving-school/login`
- 基础示例（实验一）：`http://localhost:8080/driving-school/hello?name=同学`
- 健康检查：`http://localhost:8080/driving-school/health`

测试账号（密码均为 `123456`）：

| 角色 | 账号 |
| --- | --- |
| 管理员 | admin |
| 教练 | coach1 |
| 学员 | student1 |
| 学员 | student2 |

## 三、方式二：Docker Compose 一键部署

无需本地安装 Tomcat 和 MySQL，容器内自动完成数据库初始化与应用启动。

### 1. 先构建 WAR

```bash
mvn clean package
```

### 2. 启动全部容器

```bash
docker compose up -d --build
```

`mysql` 容器首次启动会自动执行 `sql/schema.sql` 建库建表并写入测试数据；`app` 容器通过服务名 `mysql` 连接数据库。

### 3. 验证

- 健康检查：`http://localhost:8080/driving-school/health` 返回 `OK 时间`；
- 登录页：`http://localhost:8080/driving-school/login`；
- 查看容器日志：`docker compose logs -f app`。

停止并清理：

```bash
docker compose down
```

## 四、部署工件清单（对应仓库实际路径）

| 工件 | 仓库路径 |
| --- | --- |
| Maven 构建配置 | `pom.xml` |
| 数据库初始化脚本 | `sql/schema.sql` |
| 数据库配置模板 | `src/main/resources/db.properties.template` |
| 容器镜像构建文件 | `Dockerfile` |
| 一键编排文件 | `docker-compose.yml` |
| 本部署说明 | `DEPLOY.md` |

## 五、常见问题排查

1. **端口冲突（8080 / 3306 被占用）**
   - 先查占用进程：Linux `ss -lntp | grep 8080`；Windows `netstat -ano | findstr 8080`；
   - 释放端口，或在 Tomcat `conf/server.xml` / `docker-compose.yml` 中改用其他端口。

2. **数据库连接失败（Communications link failure / Access denied）**
   - 确认 MySQL 已启动、`db.properties` 中地址/账号/密码正确；
   - 容器部署确认 `DB_URL` 用的是服务名 `mysql`，而不是 `localhost`；
   - 确认数据库 `driving_school` 已由 `schema.sql` 创建。

3. **Tomcat 版本不对（启动报类找不到、`jakarta` 相关错误）**
   - 必须使用 Tomcat9；本工程依赖 `javax.servlet-api 4.0.1`，Tomcat10+ 已改用 `jakarta.servlet`，二者不兼容。

4. **WAR 包未解压 / 404**
   - 确认 WAR 已放入 `webapps` 且 Tomcat 已启动；查看 `logs/localhost.log` 与 `catalina.log`；
   - 上下文路径默认为 WAR 文件名：`/driving-school`。

5. **中文乱码**
   - 工程已由 `EncodingFilter` 统一设置 UTF-8；浏览器编码选为 UTF-8，数据库连接串带 `characterEncoding=utf8`。

6. **新增表或字段后不生效**
   - 重新执行 `sql/schema.sql`（注意脚本含 `DROP TABLE`），并重新打包部署 WAR。
