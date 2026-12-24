package com.drivingschool.servlet;

import com.drivingschool.dao.CoachDao;
import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Coach;
import com.drivingschool.entity.Student;
import com.drivingschool.entity.User;
import com.drivingschool.service.ScoreService;
import com.drivingschool.service.UserService;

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
 * 管理员控制器：查看全部用户、登记与查看考试成绩。
 */
@WebServlet(name = "adminServlet", urlPatterns = "/admin")
public class AdminServlet extends HttpServlet {

    private final UserService userService = new UserService();
    private final ScoreService scoreService = new ScoreService();
    private final StudentDao studentDao = new StudentDao();
    private final CoachDao coachDao = new CoachDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User current = checkLogin(request, response);
        if (current == null) {
            return;
        }
        loadModel(request);
        request.getRequestDispatcher("/admin_home.jsp").forward(request, response);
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
        if ("addScore".equals(action)) {
            String studentUserIdStr = request.getParameter("studentId");
            String coachUserIdStr = request.getParameter("coachId");
            String subject = request.getParameter("subject");
            String scoreValueStr = request.getParameter("scoreValue");
            String examDateStr = request.getParameter("examDate");

            Integer studentUserId = parseInt(studentUserIdStr);
            Integer coachUserId = parseInt(coachUserIdStr);
            Integer scoreValue = parseInt(scoreValueStr);
            Date examDate = parseDate(examDateStr);

            String error = scoreService.addScore(studentUserId, coachUserId, subject, scoreValue, examDate);
            request.setAttribute("message", error != null ? error : "成绩登记成功");
        }

        loadModel(request);
        request.getRequestDispatcher("/admin_home.jsp").forward(request, response);
    }

    private void loadModel(HttpServletRequest request) {
        request.setAttribute("users", userService.listAllUsers());
        request.setAttribute("scores", scoreService.listAll());
        List<Student> students = studentDao.findAll();
        List<Coach> coaches = coachDao.findAll();
        request.setAttribute("students", students);
        request.setAttribute("coaches", coaches);
    }

    private User checkLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession();
        User current = (User) session.getAttribute("currentUser");
        if (current == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        if (!"ADMIN".equals(current.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        return current;
    }

    private Integer parseInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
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
