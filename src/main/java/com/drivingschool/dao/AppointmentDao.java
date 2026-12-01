package com.drivingschool.dao;

import com.drivingschool.entity.Appointment;
import com.drivingschool.util.DBUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 预约 DAO：联表查询用于列表展示，另外提供两个统计方法供业务规则使用 */
public class AppointmentDao {

    private static final String BASE_SELECT =
            "SELECT a.id, a.student_id, a.coach_id, a.appoint_time, a.status, a.create_time, "
          + "       s.name AS student_name, c.name AS coach_name "
          + "FROM appointment a "
          + "JOIN student s ON s.id = a.student_id "
          + "JOIN coach c ON c.id = a.coach_id ";

    public List<Appointment> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY a.appoint_time DESC";
        List<Appointment> list = new ArrayList<Appointment>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    /** 某教练某一天的预约数量，用于"每日限额"规则 */
    public int countByCoachAndDate(Long coachId, LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(1) FROM appointment "
                   + "WHERE coach_id = ? AND status = '已预约' "
                   + "  AND appoint_time >= ? AND appoint_time < ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            ps.setTimestamp(2, Timestamp.valueOf(date.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** 同一学员在同一时间点是否已有有效预约，避免重复占用 */
    public boolean existsByStudentAndTime(Long studentId, LocalDateTime time) throws SQLException {
        String sql = "SELECT COUNT(1) FROM appointment "
                   + "WHERE student_id = ? AND status = '已预约' AND appoint_time = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setTimestamp(2, Timestamp.valueOf(time));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int insert(Appointment a) throws SQLException {
        String sql = "INSERT INTO appointment (student_id, coach_id, appoint_time, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getStudentId());
            ps.setLong(2, a.getCoachId());
            ps.setTimestamp(3, Timestamp.valueOf(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(a.getAppointTime()) + ":00"));
            ps.setString(4, a.getStatus() == null ? "已预约" : a.getStatus());
            int rows = ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    a.setId(keys.getLong(1));
                }
            }
            return rows;
        }
    }

    public int updateStatus(Long id, String status) throws SQLException {
        String sql = "UPDATE appointment SET status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate();
        }
    }

    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getLong("id"));
        a.setStudentId(rs.getLong("student_id"));
        a.setCoachId(rs.getLong("coach_id"));
        a.setAppointTime(rs.getTimestamp("appoint_time"));
        a.setStatus(rs.getString("status"));
        a.setCreateTime(rs.getTimestamp("create_time"));
        a.setStudentName(rs.getString("student_name"));
        a.setCoachName(rs.getString("coach_name"));
        return a;
    }
}
