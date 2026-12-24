package com.drivingschool.servlet;

import com.drivingschool.entity.User;
import com.drivingschool.service.AppointmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 教练控制器：查看收到的预约，确认或拒绝预约。
 */
@WebServlet(name = "coachServlet", urlPatterns = "/coach")
public class CoachServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User current = checkLogin(request, response);
        if (current == null) {
            return;
        }
        loadModel(request, current);
        request.getRequestDispatcher("/coach_home.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User current = checkLogin(request, response);
        if (current == null) {
            return;
        }

        String action = request.getParameter("action");
        String idStr = request.getParameter("id");
        Integer id = null;
        if (idStr != null && !idStr.trim().isEmpty()) {
            id = Integer.valueOf(idStr);
        }

        String error = null;
        if ("confirm".equals(action)) {
            error = appointmentService.confirm(id);
            request.setAttribute("message", error != null ? error : "已确认该预约");
        } else if ("reject".equals(action)) {
            error = appointmentService.reject(id);
            request.setAttribute("message", error != null ? error : "已拒绝该预约");
        }

        loadModel(request, current);
        request.getRequestDispatcher("/coach_home.jsp").forward(request, response);
    }

    private void loadModel(HttpServletRequest request, User current) {
        request.setAttribute("appointments", appointmentService.listByCoachUserId(current.getId()));
    }

    private User checkLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User current = (User) session.getAttribute("currentUser");
        if (current == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        if (!"COACH".equals(current.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        return current;
    }
}
