package com.drivingschool.dao;

import com.drivingschool.entity.Coach;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 教练 DAO */
public class CoachDao {

    public List<Coach> findAll() throws SQLException {
        String sql = "SELECT id, name, phone, subject, daily_limit, create_time FROM coach ORDER BY id";
        List<Coach> list = new ArrayList<Coach>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Coach findById(Long id) throws SQLException {
        String sql = "SELECT id, name, phone, subject, daily_limit, create_time FROM coach WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Coach map(ResultSet rs) throws SQLException {
        Coach c = new Coach();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setPhone(rs.getString("phone"));
        c.setSubject(rs.getString("subject"));
        c.setDailyLimit(rs.getInt("daily_limit"));
        c.setCreateTime(rs.getTimestamp("create_time"));
        return c;
    }
}
