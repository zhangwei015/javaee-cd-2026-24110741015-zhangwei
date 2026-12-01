package com.drivingschool.web;

import com.drivingschool.exception.ServiceException;
import com.drivingschool.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** 学员控制器：列表查询 + 新增 */
@WebServlet(name = "studentServlet", urlPatterns = {"/students", "/students/add"})
public class StudentServlet extends HttpServlet {

    private final StudentService studentService = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("students", studentService.list());
            req.getRequestDispatcher("/WEB-INF/views/students.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("查询学员列表失败：" + e.getMessage(), e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = req.getParameter("name");
        String phone = req.getParameter("phone");
        String licenseType = req.getParameter("licenseType");
        try {
            studentService.create(name, phone, licenseType);
            resp.sendRedirect(req.getContextPath() + "/students?added=1");
        } catch (ServiceException e) {
            // 业务校验失败：回填用户输入并提示，不丢数据
            req.setAttribute("error", e.getMessage());
            req.setAttribute("name", name);
            req.setAttribute("phone", phone);
            req.setAttribute("licenseType", licenseType);
            doGet(req, resp);
        } catch (SQLException e) {
            throw new ServletException("新增学员失败：" + e.getMessage(), e);
        }
    }
}
