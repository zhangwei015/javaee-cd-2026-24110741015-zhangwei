package com.drivingschool.servlet;

import com.drivingschool.dao.CoachDao;
import com.drivingschool.entity.Coach;
import com.drivingschool.entity.User;
import com.drivingschool.service.AppointmentService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 学员控制器：查看本人预约、提交练车预约。
 */
@WebServlet(name = "studentServlet", urlPatterns = "/student")
public class StudentServlet extends HttpServlet {

    private final AppointmentService appointmentService = new AppointmentService();
    private final CoachDao coachDao = new CoachDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User current = checkLogin(request, response);
        if (current == null) {
            return;
        }
        loadModel(request, current);
        request.getRequestDispatcher("/student_home.jsp").forward(request, response);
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
        if ("book".equals(action)) {
            String coachUserIdStr = request.getParameter("coachId");
            String dateStr = request.getParameter("appointDate");
            String timeSlot = request.getParameter("timeSlot");

            Integer coachUserId = null;
            if (coachUserIdStr != null && !coachUserIdStr.trim().isEmpty()) {
                coachUserId = Integer.valueOf(coachUserIdStr);
            }
            Date appointDate = parseDate(dateStr);

            String error = appointmentService.addAppointment(current.getId(), coachUserId, appointDate, timeSlot);
            if (error != null) {
                request.setAttribute("message", error);
            } else {
                request.setAttribute("message", "预约提交成功，等待教练确认");
            }
        }

        loadModel(request, current);
        request.getRequestDispatcher("/student_home.jsp").forward(request, response);
    }

    /**
     * 加载学员本人预约列表与可选教练列表。
     */
    private void loadModel(HttpServletRequest request, User current) {
        request.setAttribute("appointments", appointmentService.listByStudentUserId(current.getId()));
        List<Coach> coaches = coachDao.findAll();
        request.setAttribute("coaches", coaches);
    }

    /**
     * 校验登录状态与学员角色。
     */
    private User checkLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User current = (User) session.getAttribute("currentUser");
        if (current == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        if (!"STUDENT".equals(current.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        return current;
    }

    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.setLenient(false);
            return sdf.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
}
