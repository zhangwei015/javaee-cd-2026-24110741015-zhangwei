package com.drivingschool.controller;

import com.drivingschool.entity.User;
import com.drivingschool.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/admin/home")
    public String adminHome(Model model) {
        List<User> userList = userMapper.findAllUsers();
        model.addAttribute("userList", userList);
        return "admin_home";
    }
}