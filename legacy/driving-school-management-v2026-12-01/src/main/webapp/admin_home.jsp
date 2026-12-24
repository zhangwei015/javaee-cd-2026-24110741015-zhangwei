<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <title>管理员主页 - 驾校管理系统</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: "Microsoft YaHei", Arial, sans-serif; background: #f2f5f9; color: #333; }
        .topbar { background: #4a90d9; color: #fff; padding: 16px 28px; display: flex; justify-content: space-between; align-items: center; }
        .topbar a { color: #fff; text-decoration: none; margin-left: 16px; }
        .container { max-width: 1000px; margin: 24px auto; padding: 0 16px; }
        .card { background: #fff; border-radius: 10px; padding: 22px; margin-bottom: 22px; box-shadow: 0 2px 8px rgba(0,0,0,.08); }
        .card h3 { margin-bottom: 16px; color: #4a90d9; }
        .msg { padding: 10px 14px; border-radius: 6px; margin-bottom: 16px; background: #eef6ff; color: #3a7cc2; }
        .form-grid { display: flex; flex-wrap: wrap; gap: 16px; }
        .field { flex: 1 1 180px; }
        .field label { display: block; margin-bottom: 6px; font-size: 14px; color: #555; }
        .field select, .field input {
            padding: 9px 12px; border: 1px solid #ccc; border-radius: 6px; width: 100%; font-size: 15px;
        }
        .btn { padding: 10px 22px; background: #4a90d9; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-size: 15px; margin-top: 16px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 11px 10px; border-bottom: 1px solid #eee; text-align: center; font-size: 14px; }
        th { background: #f7f9fc; color: #555; }
        .status-PASS { color: #3cb371; }
        .status-FAIL { color: #d9534f; }
    </style>
</head>
<body>
    <div class="topbar">
        <div>管理员主页：欢迎，${currentUser.realName}（${currentUser.role}）</div>
        <div><a href="${pageContext.request.contextPath}/logout">退出登录</a></div>
    </div>

    <div class="container">
        <c:if test="${not empty message}">
            <div class="msg">${message}</div>
        </c:if>

        <div class="card">
            <h3>用户列表</h3>
            <table>
                <thead>
                <tr><th>账号</th><th>姓名</th><th>联系电话</th><th>角色</th></tr>
                </thead>
                <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td>${u.username}</td>
                        <td>${u.realName}</td>
                        <td>${u.phone}</td>
                        <td>${u.role}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty users}">
                    <tr><td colspan="4">暂无用户</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>

        <div class="card">
            <h3>登记考试成绩</h3>
            <form action="${pageContext.request.contextPath}/admin" method="post">
                <input type="hidden" name="action" value="addScore">
                <div class="form-grid">
                    <div class="field">
                        <label>学员</label>
                        <select name="studentId" required>
                            <option value="">请选择学员</option>
                            <c:forEach var="s" items="${students}">
                                <option value="${s.userId}">学员编号 ${s.studentNo}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label>教练</label>
                        <select name="coachId" required>
                            <option value="">请选择教练</option>
                            <c:forEach var="c" items="${coaches}">
                                <option value="${c.userId}">教练（${c.licenseType} / 教龄${c.yearsOfExperience}年）</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field">
                        <label>科目</label>
                        <select name="subject" required>
                            <option value="">请选择科目</option>
                            <option value="科目一">科目一</option>
                            <option value="科目二">科目二</option>
                            <option value="科目三">科目三</option>
                            <option value="科目四">科目四</option>
                        </select>
                    </div>
                    <div class="field">
                        <label>成绩（0-100）</label>
                        <input type="number" name="scoreValue" min="0" max="100" required>
                    </div>
                    <div class="field">
                        <label>考试日期</label>
                        <input type="date" name="examDate" required>
                    </div>
                </div>
                <button type="submit" class="btn">登记成绩</button>
            </form>
        </div>

        <div class="card">
            <h3>成绩列表</h3>
            <table>
                <thead>
                <tr><th>学员编号</th><th>教练编号</th><th>科目</th><th>成绩</th><th>考试日期</th><th>结果</th></tr>
                </thead>
                <tbody>
                <c:forEach var="sc" items="${scores}">
                    <tr>
                        <td>${sc.studentId}</td>
                        <td>${sc.coachId}</td>
                        <td>${sc.subject}</td>
                        <td>${sc.scoreValue}</td>
                        <td><fmt:formatDate value="${sc.examDate}" pattern="yyyy-MM-dd"/></td>
                        <td class="status-${sc.status}">${sc.status == 'PASS' ? '通过' : '未通过'}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty scores}">
                    <tr><td colspan="6">暂无成绩记录</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</body>
</html>
