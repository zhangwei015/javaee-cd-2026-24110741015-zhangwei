package com.drivingschool.servlet;

import com.drivingschool.entity.User;
import com.drivingschool.service.UserService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录控制器：账号密码校验，按角色跳转到对应主页。
 */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        User user = userService.login(username, password);
        if (user == null) {
            request.setAttribute("message", "账号或密码错误，请重新登录");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("currentUser", user);

        String role = user.getRole();
        if ("ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/admin");
        } else if ("COACH".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/coach");
        } else {
            response.sendRedirect(request.getContextPath() + "/student");
        }
    }
}
