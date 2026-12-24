package com.drivingschool.dao;

import com.drivingschool.entity.Score;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩表 DAO。
 */
public class ScoreDao {

    /**
     * 新增一条成绩记录。
     */
    public void insert(Score score) {
        String sql = "INSERT INTO score(student_id, coach_id, subject, score_value, exam_date, status) "
                + "VALUES(?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, score.getStudentId());
            ps.setInt(2, score.getCoachId());
            ps.setString(3, score.getSubject());
            ps.setInt(4, score.getScoreValue());
            if (score.getExamDate() != null) {
                ps.setDate(5, new java.sql.Date(score.getExamDate().getTime()));
            } else {
                ps.setDate(5, null);
            }
            ps.setString(6, score.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /**
     * 查询全部成绩。
     */
    public List<Score> findAll() {
        String sql = "SELECT id, student_id, coach_id, subject, score_value, exam_date, status "
                + "FROM score ORDER BY exam_date DESC";
        return query(sql, null);
    }

    /**
     * 查询某个学员的全部成绩。
     */
    public List<Score> findByStudentId(Integer studentId) {
        String sql = "SELECT id, student_id, coach_id, subject, score_value, exam_date, status "
                + "FROM score WHERE student_id = ? ORDER BY exam_date DESC";
        return query(sql, studentId);
    }

    private List<Score> query(String sql, Integer studentId) {
        List<Score> list = new ArrayList<Score>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            if (studentId != null) {
                ps.setInt(1, studentId);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                Score s = new Score();
                s.setId(rs.getInt("id"));
                s.setStudentId(rs.getInt("student_id"));
                s.setCoachId(rs.getInt("coach_id"));
                s.setSubject(rs.getString("subject"));
                s.setScoreValue(rs.getInt("score_value"));
                if (rs.getDate("exam_date") != null) {
                    s.setExamDate(new java.util.Date(rs.getDate("exam_date").getTime()));
                }
                s.setStatus(rs.getString("status"));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }
}
