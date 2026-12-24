<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>教练主页 - 驾校管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", Arial, sans-serif; background: #f2f5f9; color: #333; }
        .topbar { background: #4a90d9; color: #fff; padding: 16px 28px; display: flex; justify-content: space-between; align-items: center; }
        .topbar a { color: #fff; text-decoration: none; margin-left: 16px; }
        .container { max-width: 960px; margin: 24px auto; padding: 0 16px; }
        .card { background: #fff; border-radius: 10px; padding: 22px; margin-bottom: 22px; box-shadow: 0 2px 8px rgba(0,0,0,.08); }
        .card h3 { margin-bottom: 16px; color: #4a90d9; }
        .msg { padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; background: #eef6ff; color: #3a7cc2; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 11px 10px; border-bottom: 1px solid #eee; text-align: center; font-size: 14px; }
        th { background: #f7f9fc; color: #555; }
        .status-PENDING { color: #e8a33d; }
        .status-CONFIRMED { color: #3cb371; }
        .status-REJECTED { color: #d9534f; }
        .btn { padding: 7px 14px; border: none; border-radius: 6px; cursor: pointer; font-size: 13px; }
        .btn-confirm { background: #3cb371; color: #fff; }
        .btn-reject { background: #d9534f; color: #fff; margin-left: 8px; }
    </style>
</head>
<body>
    <div class="topbar">
        <div>教练主页：欢迎，${currentUser.realName}（${currentUser.role}）</div>
        <div><a href="${pageContext.request.contextPath}/logout">退出登录</a></div>
    </div>

    <div class="container">
        <c:if test="${not empty message}">
            <div class="msg">${message}</div>
        </c:if>

        <div class="card">
            <h3>收到的练车预约</h3>
            <table>
                <thead>
                <tr><th>学员编号</th><th>预约日期</th><th>时段</th><th>状态</th><th>操作</th></tr>
                </thead>
                <tbody>
                <c:forEach var="appt" items="${appointments}">
                    <tr>
                        <td>${appt.studentId}</td>
                        <td><fmt:formatDate value="${appt.appointDate}" pattern="yyyy-MM-dd"/></td>
                        <td>${appt.timeSlot}</td>
                        <td class="status-${appt.status}">
                            <c:choose>
                                <c:when test="${appt.status == 'PENDING'}">待确认</c:when>
                                <c:when test="${appt.status == 'CONFIRMED'}">已确认</c:when>
                                <c:otherwise>已拒绝</c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:if test="${appt.status == 'PENDING'}">
                                <form action="${pageContext.request.contextPath}/coach" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="confirm">
                                    <input type="hidden" name="id" value="${appt.id}">
                                    <button type="submit" class="btn btn-confirm">确认</button>
                                </form>
                                <form action="${pageContext.request.contextPath}/coach" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="reject">
                                    <input type="hidden" name="id" value="${appt.id}">
                                    <button type="submit" class="btn btn-reject">拒绝</button>
                                </form>
                            </c:if>
                            <c:if test="${appt.status != 'PENDING'}">—</c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty appointments}">
                    <tr><td colspan="5">暂无预约</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
