package com.drivingschool.web;

import com.drivingschool.entity.User;
import com.drivingschool.exception.ServiceException;
import com.drivingschool.service.ScoreService;
import com.drivingschool.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/** 成绩控制器：列表 + 录入；录入人取自登录会话，防止用户随意填写 */
@WebServlet(name = "scoreServlet", urlPatterns = {"/scores", "/scores/add"})
public class ScoreServlet extends HttpServlet {

    private final ScoreService scoreService = new ScoreService();
    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("scores", scoreService.list());
            req.setAttribute("students", studentService.list());
            req.getRequestDispatcher("/WEB-INF/views/scores.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询成绩失败：" + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = parseLong(req.getParameter("studentId"));
        String subject = req.getParameter("subject");
        Integer scoreValue = parseInt(req.getParameter("scoreValue"));
        HttpSession session = req.getSession(false);
        User current = session == null ? null : (User) session.getAttribute("loginUser");
        String examiner = current == null ? null : current.getRealName();

        try {
            scoreService.create(studentId, subject, scoreValue, examiner);
            resp.sendRedirect(req.getContextPath() + "/scores?added=1");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        } catch (SQLException e) {
            throw new ServletException("录入成绩失败：" + e.getMessage(), e);
        }
    }

    private Long parseLong(String v) {
        try {
            return v == null || v.trim().isEmpty() ? null : Long.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInt(String v) {
        try {
            return v == null || v.trim().isEmpty() ? null : Integer.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
