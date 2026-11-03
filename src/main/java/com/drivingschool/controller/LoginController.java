package com.drivingschool.controller;

import com.drivingschool.entity.User;
import com.drivingschool.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/doLogin")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        User user = userService.login(username, password);

        if (user != null) {
            session.setAttribute("loginUser", user);
            if ("ADMIN".equals(user.getRole())) {
                return "redirect:/admin/home";
            } else if ("COACH".equals(user.getRole())) {
                return "redirect:/coach/home";
            } else {
                return "redirect:/student/home";
            }
        } else {
            model.addAttribute("error", "账号或密码错误！");
            return "login";
        }
    }
}