<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="学员管理"/>
<%@ include file="header.jspf" %>

<h2>学员管理</h2>

<c:if test="${param.added == '1'}">
    <div class="alert success">学员新增成功，已写入数据库。</div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert error">${error}</div>
</c:if>

<div class="panel">
    <h3>新增学员</h3>
    <form method="post" action="${pageContext.request.contextPath}/students/add" class="inline-form">
        <label>姓名 <input type="text" name="name" value="${name}" required maxlength="32"></label>
        <label>手机号 <input type="text" name="phone" value="${phone}" required pattern="1\d{10}" title="1 开头的 11 位数字"></label>
        <label>车型
            <select name="licenseType">
                <option value="C1" ${licenseType == 'C1' ? 'selected' : ''}>C1</option>
                <option value="C2" ${licenseType == 'C2' ? 'selected' : ''}>C2</option>
            </select>
        </label>
        <button type="submit" class="primary">提交</button>
    </form>
</div>

<div class="panel">
    <h3>学员列表（共 ${fn:length(students)} 条）</h3>
    <table>
        <thead>
        <tr><th>编号</th><th>姓名</th><th>手机号</th><th>报考车型</th><th>状态</th><th>登记时间</th></tr>
        </thead>
        <tbody>
        <c:forEach var="s" items="${students}" varStatus="st">
            <tr>
                <td>${s.id}</td>
                <td>${s.name}</td>
                <td>${s.phone}</td>
                <td>${s.licenseType}</td>
                <td>
                    <c:choose>
                        <c:when test="${s.status == '在学'}"><span class="tag green">在学</span></c:when>
                        <c:otherwise><span class="tag gray">${s.status}</span></c:otherwise>
                    </c:choose>
                </td>
                <td><fmt:formatDate value="${s.createTime}" pattern="yyyy-MM-dd HH:mm"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty students}">
            <tr><td colspan="6" class="empty">暂无学员数据</td></tr>
        </c:if>
        </tbody>
    </table>
</div>

<%@ include file="footer.jspf" %>
