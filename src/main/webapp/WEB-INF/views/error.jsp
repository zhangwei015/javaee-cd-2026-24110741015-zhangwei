<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>页面出错</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="container">
    <div class="panel">
        <h2>页面出错了</h2>
        <p>请返回首页重试，或联系管理员查看 Tomcat 日志 <code>logs/localhost.*.log</code>。</p>
        <a class="primary button" href="${pageContext.request.contextPath}/students">返回学员列表</a>
    </div>
</div>
</body>
</html>
