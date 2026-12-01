<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>登录 - 驾校学员预约与成绩管理系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="login-page">
<div class="login-card">
    <h1>驾校学员预约与成绩管理系统</h1>
    <p class="subtitle">JavaEE8 / javax.servlet / Tomcat9 / MySQL8</p>
    <c:if test="${not empty error}">
        <div class="alert error">${error}</div>
    </c:if>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <label>用户名
            <input type="text" name="username" value="${username}" placeholder="admin" required>
        </label>
        <label>密码
            <input type="password" name="password" placeholder="123456" required>
        </label>
        <button type="submit" class="primary">登录</button>
    </form>
    <p class="hint">演示账号：admin / 123456（密码在数据库中为 SHA-256 摘要）</p>
</div>
</body>
</html>
