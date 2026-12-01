# Tomcat 9 + JDK 8 运行镜像（JavaEE8 / javax.* 应用）
FROM tomcat:9.0-jdk8-temurin

# 清掉示例应用，避免干扰
RUN rm -rf /usr/local/tomcat/webapps/*

ENV DB_URL="jdbc:mysql://mysql:3306/driving_school?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true" \
    DB_USER=driving \
    DB_PASSWORD=driving123 \
    JAVA_OPTS="-Dfile.encoding=UTF-8"

COPY driving-school.war /usr/local/tomcat/webapps/driving-school.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
