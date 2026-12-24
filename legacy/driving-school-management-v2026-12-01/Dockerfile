# 实验五/七：基于 Tomcat9 + JDK11 部署 WAR（JavaEE8 基线，禁止 Tomcat10+ / jakarta）
FROM tomcat:9.0-jdk11

# 先在本机执行 mvn clean package 生成 target/driving-school.war，再构建镜像
COPY target/driving-school.war /usr/local/tomcat/webapps/

EXPOSE 8080

# 容器启动时 Tomcat 自动解压并部署 webapps 下的 WAR
CMD ["catalina.sh", "run"]
