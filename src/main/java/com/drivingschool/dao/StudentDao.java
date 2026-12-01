package com.drivingschool.dao;

import com.drivingschool.entity.Student;
import com.drivingschool.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** 学员 DAO：列表查询与新增 */
public class StudentDao {

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, name, phone, license_type, status, create_time FROM student ORDER BY id DESC";
        List<Student> list = new ArrayList<Student>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean existsByPhone(String phone) throws SQLException {
        String sql = "SELECT COUNT(1) FROM student WHERE phone = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Student s) throws SQLException {
        String sql = "INSERT INTO student (name, phone, license_type, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getPhone());
            ps.setString(3, s.getLicenseType());
            ps.setString(4, s.getStatus());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getLong(1));
                }
            }
            return rows;
        }
    }

    public Student findById(Long id) throws SQLException {
        String sql = "SELECT id, name, phone, license_type, status, create_time FROM student WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getLong("id"));
        s.setName(rs.getString("name"));
        s.setPhone(rs.getString("phone"));
        s.setLicenseType(rs.getString("license_type"));
        s.setStatus(rs.getString("status"));
        s.setCreateTime(rs.getTimestamp("create_time"));
        return s;
    }
}
