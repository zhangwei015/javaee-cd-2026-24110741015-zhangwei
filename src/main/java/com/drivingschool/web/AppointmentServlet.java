package com.drivingschool.web;

import com.drivingschool.exception.ServiceException;
import com.drivingschool.service.AppointmentService;
import com.drivingschool.service.CoachService;
import com.drivingschool.service.StudentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** 预约控制器：列表、新增、取消；业务规则全部在 Service 中，Servlet 只做参数解析与页面跳转 */
@WebServlet(name = "appointmentServlet", urlPatterns = {"/appointments", "/appointments/add", "/appointments/cancel"})
public class AppointmentServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();
    private final StudentService studentService = new StudentService();
    private final CoachService coachService = new CoachService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/appointments/cancel".equals(path)) {
            try {
                appointmentService.cancel(parseLong(req.getParameter("id")));
                resp.sendRedirect(req.getContextPath() + "/appointments?canceled=1");
            } catch (ServiceException e) {
                req.setAttribute("error", e.getMessage());
                showPage(req, resp);
            } catch (SQLException e) {
                throw new ServletException("取消预约失败：" + e.getMessage(), e);
            }
            return;
        }
        showPage(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Long studentId = parseLong(req.getParameter("studentId"));
        Long coachId = parseLong(req.getParameter("coachId"));
        String timeText = req.getParameter("appointTime");
        try {
            LocalDateTime appointTime = LocalDateTime.parse(timeText);
            appointmentService.create(studentId, coachId, appointTime);
            resp.sendRedirect(req.getContextPath() + "/appointments?added=1");
        } catch (ServiceException e) {
            req.setAttribute("error", e.getMessage());
            showPage(req, resp);
        } catch (DateTimeParseException e) {
            req.setAttribute("error", "预约时间格式不正确，应为 yyyy-MM-ddTHH:mm");
            showPage(req, resp);
        } catch (SQLException e) {
            throw new ServletException("新增预约失败：" + e.getMessage(), e);
        }
    }

    /** 组装页面数据并转发；SQL 异常统一在这里转成 ServletException 交给容器记录日志 */
    private void showPage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("appointments", appointmentService.list());
            req.setAttribute("students", studentService.list());
            req.setAttribute("coaches", coachService.list());
            req.getRequestDispatcher("/WEB-INF/views/appointments.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("加载预约页面失败：" + e.getMessage(), e);
        }
    }

    private Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
