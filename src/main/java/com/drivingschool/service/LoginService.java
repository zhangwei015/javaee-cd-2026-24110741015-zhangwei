package com.drivingschool.service;

import com.drivingschool.dao.UserDao;
import com.drivingschool.entity.User;
import com.drivingschool.util.PasswordUtil;

import java.sql.SQLException;

/** 登录服务：用户名密码校验，密码比对摘要而不是明文 */
public class LoginService {

    private final UserDao userDao = new UserDao();

    public User login(String username, String rawPassword) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null) {
            return null;
        }
        String digest = PasswordUtil.sha256(rawPassword);
        return digest.equalsIgnoreCase(user.getPassword()) ? user : null;
    }
}
