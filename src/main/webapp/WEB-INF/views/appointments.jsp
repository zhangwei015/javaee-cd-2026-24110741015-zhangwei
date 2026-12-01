<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="预约管理"/>
<%@ include file="header.jspf" %>

<h2>预约管理</h2>

<c:if test="${param.added == '1'}">
    <div class="alert success">预约成功，已写入数据库。</div>
</c:if>
<c:if test="${param.canceled == '1'}">
    <div class="alert success">预约已取消。</div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert error">${error}</div>
</c:if>

<div class="panel">
    <h3>新建预约</h3>
    <p class="rule">业务规则：预约时间不能早于当前时间；同一教练同一天不超过其每日上限；同一学员同一时间不可重复预约。</p>
    <form method="post" action="${pageContext.request.contextPath}/appointments/add" class="inline-form">
        <label>学员
            <select name="studentId" required>
                <c:forEach var="s" items="${students}">
                    <option value="${s.id}">${s.name}（${s.phone}）</option>
                </c:forEach>
            </select>
        </label>
        <label>教练
            <select name="coachId" required>
                <c:forEach var="co" items="${coaches}">
                    <option value="${co.id}">${co.name}（${co.subject}，日限${co.dailyLimit}人）</option>
                </c:forEach>
            </select>
        </label>
        <label>预约时间 <input type="datetime-local" name="appointTime" required></label>
        <button type="submit" class="primary">提交预约</button>
    </form>
</div>

<div class="panel">
    <h3>预约列表（共 ${fn:length(appointments)} 条）</h3>
    <table>
        <thead>
        <tr><th>编号</th><th>学员</th><th>教练</th><th>预约时间</th><th>状态</th><th>创建时间</th><th>操作</th></tr>
        </thead>
        <tbody>
        <c:forEach var="a" items="${appointments}">
            <tr>
                <td>${a.id}</td>
                <td>${a.studentName}</td>
                <td>${a.coachName}</td>
                <td><fmt:formatDate value="${a.appointTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <c:choose>
                        <c:when test="${a.status == '已预约'}"><span class="tag green">已预约</span></c:when>
                        <c:when test="${a.status == '已完成'}"><span class="tag blue">已完成</span></c:when>
                        <c:otherwise><span class="tag gray">${a.status}</span></c:otherwise>
                    </c:choose>
                </td>
                <td><fmt:formatDate value="${a.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <c:if test="${a.status == '已预约'}">
                        <a class="link-danger" href="${pageContext.request.contextPath}/appointments/cancel?id=${a.id}"
                           onclick="return confirm('确认取消该预约？')">取消</a>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty appointments}">
            <tr><td colspan="7" class="empty">暂无预约数据</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<%@ include file="footer.jspf" %>
