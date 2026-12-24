<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>驾校学员预约与成绩管理系统 - 登录</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: "Microsoft YaHei", Arial, sans-serif;
            background: linear-gradient(135deg, #4a90d9, #6fb1e8);
            min-height: 100vh;
            display: flex; align-items: center; justify-content: center;
        }
        .login-box {
            background: #fff; border-radius: 12px; padding: 40px 36px;
            width: 360px; box-shadow: 0 10px 30px rgba(0,0,0,.2);
        }
        .login-box h2 { text-align: center; color: #333; margin-bottom: 28px; }
        .field { margin-bottom: 20px; }
        .field label { display: block; color: #555; margin-bottom: 6px; font-size: 14px; }
        .field input {
            width: 100%; padding: 10px 12px; border: 1px solid #ccc;
            border-radius: 6px; font-size: 15px;
        }
        .btn {
            width: 100%; padding: 11px; background: #4a90d9; color: #fff;
            border: none; border-radius: 6px; font-size: 16px; cursor: pointer;
        }
        .btn:hover { background: #3a7cc2; }
        .msg { color: #d9534f; text-align: center; margin-bottom: 16px; font-size: 14px; }
        .tip { text-align: center; color: #999; font-size: 12px; margin-top: 16px; }
    </style>
</head>
<body>
    <div class="login-box">
        <h2>驾校管理系统</h2>
        <c:if test="${not empty message}">
            <div class="msg">${message}</div>
        </c:if>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <div class="field">
                <label>账号</label>
                <input type="text" name="username" placeholder="请输入账号" required>
            </div>
            <div class="field">
                <label>密码</label>
                <input type="password" name="password" placeholder="请输入密码" required>
            </div>
            <button type="submit" class="btn">登 录</button>
        </form>
        <div class="tip">测试账号：admin / coach1 / student1 / student2，密码均为 123456</div>
    </div>
</body>
</html>
