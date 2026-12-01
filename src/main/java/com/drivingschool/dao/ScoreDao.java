package com.drivingschool.dao;

import com.drivingschool.entity.Score;
import com.drivingschool.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** 成绩 DAO：列表联表显示学员姓名，新增时写入录入人 */
public class ScoreDao {

    private static final String BASE_SELECT =
            "SELECT sc.id, sc.student_id, sc.subject, sc.score_value, sc.examiner, sc.create_time, "
          + "       st.name AS student_name "
          + "FROM score sc JOIN student st ON st.id = sc.student_id ";

    public List<Score> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY sc.create_time DESC";
        List<Score> list = new ArrayList<Score>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Score s) throws SQLException {
        String sql = "INSERT INTO score (student_id, subject, score_value, examiner) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getStudentId());
            ps.setString(2, s.getSubject());
            ps.setInt(3, s.getScoreValue());
            ps.setString(4, s.getExaminer());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getLong(1));
                }
            }
            return rows;
        }
    }

    private Score map(ResultSet rs) throws SQLException {
        Score s = new Score();
        s.setId(rs.getLong("id"));
        s.setStudentId(rs.getLong("student_id"));
        s.setSubject(rs.getString("subject"));
        s.setScoreValue(rs.getInt("score_value"));
        s.setExaminer(rs.getString("examiner"));
        s.setCreateTime(rs.getTimestamp("create_time"));
        s.setStudentName(rs.getString("student_name"));
        return s;
    }
}
