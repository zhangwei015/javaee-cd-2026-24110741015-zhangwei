<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="成绩管理"/>
<%@ include file="header.jspf" %>

<h2>成绩管理</h2>

<c:if test="${param.added == '1'}">
    <div class="alert success">成绩录入成功，录入人已自动记录为当前登录账号。</div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert error">${error}</div>
</c:if>

<div class="panel">
    <h3>录入成绩</h3>
    <p class="rule">业务规则：分数必须在 0—100 之间；录入人取自登录会话，防止冒填。</p>
    <form method="post" action="${pageContext.request.contextPath}/scores/add" class="inline-form">
        <label>学员
            <select name="studentId" required>
                <c:forEach var="s" items="${students}">
                    <option value="${s.id}">${s.name}（${s.phone}）</option>
                </c:forEach>
            </select>
        </label>
        <label>科目
            <select name="subject">
                <option>科目一</option>
                <option>科目二</option>
                <option>科目三</option>
                <option>科目四</option>
            </select>
        </label>
        <label>分数 <input type="number" name="scoreValue" min="0" max="100" required></label>
        <button type="submit" class="primary">提交成绩</button>
    </form>
</div>

<div class="panel">
    <h3>成绩列表（共 ${fn:length(scores)} 条）</h3>
    <table>
        <thead>
        <tr><th>编号</th><th>学员</th><th>科目</th><th>分数</th><th>录入人</th><th>录入时间</th></tr>
        </thead>
        <tbody>
        <c:forEach var="sc" items="${scores}">
            <tr>
                <td>${sc.id}</td>
                <td>${sc.studentName}</td>
                <td>${sc.subject}</td>
                <td>
                    <c:choose>
                        <c:when test="${sc.scoreValue >= 90}"><span class="tag green">${sc.scoreValue}</span></c:when>
                        <c:when test="${sc.scoreValue >= 60}"><span class="tag blue">${sc.scoreValue}</span></c:when>
                        <c:otherwise><span class="tag gray">${sc.scoreValue}</span></c:otherwise>
                    </c:choose>
                </td>
                <td>${sc.examiner}</td>
                <td><fmt:formatDate value="${sc.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty scores}">
            <tr><td colspan="6" class="empty">暂无成绩数据</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<%@ include file="footer.jspf" %>
