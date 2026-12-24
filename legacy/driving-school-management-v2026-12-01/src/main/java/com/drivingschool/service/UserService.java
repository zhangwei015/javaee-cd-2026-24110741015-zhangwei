package com.drivingschool.service;

import com.drivingschool.dao.UserDao;
import com.drivingschool.entity.User;

/**
 * 用户业务层：登录校验。
 */
public class UserService {

    private final UserDao userDao = new UserDao();

    /**
     * 账号密码登录。
     *
     * @return 校验通过返回 User；账号密码为空或不匹配返回 null
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return null;
        }
        return userDao.login(username.trim(), password);
    }

    /**
     * 查询全部用户（管理员视图）。
     */
    public java.util.List<User> listAllUsers() {
        return userDao.findAll();
    }
}
