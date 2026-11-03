package com.drivingschool.controller;

import com.drivingschool.entity.User;
import com.drivingschool.mapper.CoachMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class CoachController {

    @Autowired
    private CoachMapper coachMapper;

    // 教练主页
    @GetMapping("/coach/home")
    public String coachHome(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/login";
        // 注意：这里为了简单，把 user的id 当成了教练id（作业演示没问题）
        model.addAttribute("appointments", coachMapper.findByCoachId(user.getId()));
        return "coach_home";
    }

    @GetMapping("/coach/confirm/{id}")
    public String confirm(@PathVariable Integer id) {
        coachMapper.confirm(id);
        return "redirect:/coach/home";
    }

    @GetMapping("/coach/reject/{id}")
    public String reject(@PathVariable Integer id) {
        coachMapper.reject(id);
        return "redirect:/coach/home";
    }
}