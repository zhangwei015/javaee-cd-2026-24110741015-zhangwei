package com.drivingschool.web;

import com.drivingschool.util.DBUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

/**
 * 健康检查页：部署后先用它判断"容器起来了"和"数据库通了"，
 * 是实验七部署加固里增加的探活入口，不参与登录拦截。
 */
@WebServlet(name = "healthServlet", urlPatterns = "/health")
public class HealthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        StringBuilder sb = new StringBuilder();
        sb.append("app=driving-school\n");
        sb.append("java=").append(System.getProperty("java.version")).append('\n');
        sb.append("server=").append(getServletContext().getServerInfo()).append('\n');
        try (Connection conn = DBUtil.getConnection()) {
            sb.append("db=connected\n");
            sb.append("db_url=").append(DBUtil.currentUrl()).append('\n');
            sb.append("status=UP\n");
        } catch (Exception e) {
            sb.append("db=FAILED:").append(e.getMessage()).append('\n');
            sb.append("status=DEGRADED\n");
        }
        resp.getWriter().write(sb.toString());
    }
}
