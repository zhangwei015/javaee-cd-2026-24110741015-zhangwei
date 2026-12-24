package com.drivingschool.dao;

import com.drivingschool.entity.Appointment;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约表 DAO。
 */
public class AppointmentDao {

    /**
     * 新增一条预约，状态默认为 PENDING，记录创建时间。
     */
    public void insert(Appointment appointment) {
        String sql = "INSERT INTO appointment(student_id, coach_id, appoint_date, time_slot, status, created_at) "
                + "VALUES(?, ?, ?, ?, 'PENDING', ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, appointment.getStudentId());
            ps.setInt(2, appointment.getCoachId());
            if (appointment.getAppointDate() != null) {
                ps.setDate(3, new java.sql.Date(appointment.getAppointDate().getTime()));
            } else {
                ps.setDate(3, null);
            }
            ps.setString(4, appointment.getTimeSlot());
            ps.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    /**
     * 查询某个学员的全部预约。
     */
    public List<Appointment> findByStudentId(Integer studentId) {
        String sql = "SELECT id, student_id, coach_id, appoint_date, time_slot, status, created_at "
                + "FROM appointment WHERE student_id = ? ORDER BY appoint_date DESC";
        return query(sql, studentId);
    }

    /**
     * 查询某个教练收到的全部预约。
     */
    public List<Appointment> findByCoachId(Integer coachId) {
        String sql = "SELECT id, student_id, coach_id, appoint_date, time_slot, status, created_at "
                + "FROM appointment WHERE coach_id = ? ORDER BY appoint_date DESC";
        return query(sql, coachId);
    }

    /**
     * 更新预约状态（CONFIRMED / REJECTED）。
     */
    public void updateStatus(Integer id, String status) {
        String sql = "UPDATE appointment SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps);
        }
    }

    private List<Appointment> query(String sql, Integer param) {
        List<Appointment> list = new ArrayList<Appointment>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, param);
            rs = ps.executeQuery();
            while (rs.next()) {
                Appointment a = new Appointment();
                a.setId(rs.getInt("id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setCoachId(rs.getInt("coach_id"));
                if (rs.getDate("appoint_date") != null) {
                    a.setAppointDate(new java.util.Date(rs.getDate("appoint_date").getTime()));
                }
                a.setTimeSlot(rs.getString("time_slot"));
                a.setStatus(rs.getString("status"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) {
                    a.setCreatedAt(new java.util.Date(ts.getTime()));
                }
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }
}
