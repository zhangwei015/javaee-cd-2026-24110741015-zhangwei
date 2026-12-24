package com.drivingschool.dao;

import com.drivingschool.entity.Student;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学员表 DAO。
 */
public class StudentDao {

    /**
     * 按用户 ID 查询学员信息。
     */
    public Student findByUserId(Integer userId) {
        String sql = "SELECT id, user_id, student_no, id_card, emergency_phone FROM student WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 查询全部学员。
     */
    public List<Student> findAll() {
        String sql = "SELECT id, user_id, student_no, id_card, emergency_phone FROM student ORDER BY id";
        List<Student> list = new ArrayList<Student>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setUserId(rs.getInt("user_id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setIdCard(rs.getString("id_card"));
        s.setEmergencyPhone(rs.getString("emergency_phone"));
        return s;
    }
}
