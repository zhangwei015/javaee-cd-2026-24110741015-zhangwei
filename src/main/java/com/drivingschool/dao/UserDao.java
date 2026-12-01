package com.drivingschool.dao;

import com.drivingschool.entity.User;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** 账号 DAO：只负责 SQL，不处理业务规则 */
public class UserDao {

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, real_name, role, create_time FROM sys_user WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // 使用占位符而不是字符串拼接，杜绝 SQL 注入
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
                return null;
            }
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRealName(rs.getString("real_name"));
        u.setRole(rs.getString("role"));
        u.setCreateTime(rs.getTimestamp("create_time"));
        return u;
    }
}
