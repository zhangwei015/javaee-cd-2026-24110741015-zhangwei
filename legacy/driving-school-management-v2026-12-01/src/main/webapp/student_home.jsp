<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>学员主页 - 驾校管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", Arial, sans-serif; background: #f2f5f9; color: #333; }
        .topbar { background: #4a90d9; color: #fff; padding: 16px 28px; display: flex; justify-content: space-between; align-items: center; }
        .topbar a { color: #fff; text-decoration: none; margin-left: 16px; }
        .container { max-width: 960px; margin: 24px auto; padding: 0 16px; }
        .card { background: #fff; border-radius: 10px; padding: 22px; margin-bottom: 22px; box-shadow: 0 2px 8px rgba(0,0,0,.08); }
        .card h3 { margin-bottom: 16px; color: #4a90d9; }
        .msg { padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; background: #eef6ff; color: #3a7cc2; }
        form .field { margin-bottom: 14px; }
        form label { display: block; margin-bottom: 6px; font-size: 14px; color: #555; }
        form select, form input {
            padding: 9px 12px; border: 1px solid #ccc; border-radius: 6px; width: 100%; font-size: 15px;
        }
        .btn { padding: 10px 22px; background: #4a90d9; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-size: 15px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 11px 10px; border-bottom: 1px solid #eee; text-align: center; font-size: 14px; }
        th { background: #f7f9fc; color: #555; }
        .status-PENDING { color: #e8a33d; }
        .status-CONFIRMED { color: #3cb371; }
        .status-REJECTED { color: #d9534f; }
    </style>
</head>
<body>
    <div class="topbar">
        <div>学员主页：欢迎，${currentUser.realName}（${currentUser.role}）</div>
        <div><a href="${pageContext.request.contextPath}/logout">退出登录</a></div>
    </div>

    <div class="container">
        <c:if test="${not empty message}">
            <div class="msg">${message}</div>
        </c:if>

        <div class="card">
            <h3>提交练车预约</h3>
            <form action="${pageContext.request.contextPath}/student" method="post">
                <input type="hidden" name="action" value="book">
                <div class="field">
                    <label>选择教练</label>
                    <select name="coachId" required>
                        <option value="">请选择教练</option>
                        <c:forEach var="coach" items="${coaches}">
                            <option value="${coach.userId}">教练（${coach.licenseType} / 教龄${coach.yearsOfExperience}年）</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label>预约日期</label>
                    <input type="date" name="appointDate" required>
                </div>
                <div class="field">
                    <label>预约时段</label>
                    <select name="timeSlot" required>
                        <option value="">请选择时段</option>
                        <option value="上午">上午</option>
                        <option value="下午">下午</option>
                        <option value="晚上">晚上</option>
                    </select>
                </div>
                <button type="submit" class="btn">提交预约</button>
            </form>
        </div>

        <div class="card">
            <h3>我的预约记录</h3>
            <table>
                <thead>
                <tr><th>预约日期</th><th>时段</th><th>状态</th><th>提交时间</th></tr>
                </thead>
                <tbody>
                <c:forEach var="appt" items="${appointments}">
                    <tr>
                        <td><fmt:formatDate value="${appt.appointDate}" pattern="yyyy-MM-dd"/></td>
                        <td>${appt.timeSlot}</td>
                        <td class="status-${appt.status}">
                            <c:choose>
                                <c:when test="${appt.status == 'PENDING'}">待确认</c:when>
                                <c:when test="${appt.status == 'CONFIRMED'}">已确认</c:when>
                                <c:otherwise>已拒绝</c:otherwise>
                            </c:choose>
                        </td>
                        <td><fmt:formatDate value="${appt.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty appointments}">
                    <tr><td colspan="4">暂无预约记录</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
