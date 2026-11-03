package com.drivingschool.controller;

import com.drivingschool.entity.Appointment;
import com.drivingschool.entity.User;
import com.drivingschool.mapper.AppointmentMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StudentController {

    @Autowired
    private AppointmentMapper appointmentMapper;

    // 学员主页（展示预约列表）
    @GetMapping("/student/home")
    public String studentHome(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("appointments", appointmentMapper.findByStudentId(user.getId()));
        return "student_home";
    }

    // 提交预约表单
    @PostMapping("/student/appoint")
    public String doAppoint(Appointment appointment, HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        appointment.setStudentId(user.getId());
        appointmentMapper.insert(appointment);
        return "redirect:/student/home";
    }
}