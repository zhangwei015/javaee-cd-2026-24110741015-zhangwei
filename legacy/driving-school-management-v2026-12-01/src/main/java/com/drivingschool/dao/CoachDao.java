package com.drivingschool.dao;

import com.drivingschool.entity.Coach;
import com.drivingschool.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 教练表 DAO。
 */
public class CoachDao {

    /**
     * 按用户 ID 查询教练信息。
     */
    public Coach findByUserId(Integer userId) {
        String sql = "SELECT id, user_id, license_type, years_of_experience FROM coach WHERE user_id = ?";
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
     * 查询全部教练。
     */
    public List<Coach> findAll() {
        String sql = "SELECT id, user_id, license_type, years_of_experience FROM coach ORDER BY id";
        List<Coach> list = new ArrayList<Coach>();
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

    private Coach mapRow(ResultSet rs) throws SQLException {
        Coach c = new Coach();
        c.setId(rs.getInt("id"));
        c.setUserId(rs.getInt("user_id"));
        c.setLicenseType(rs.getString("license_type"));
        c.setYearsOfExperience(rs.getInt("years_of_experience"));
        return c;
    }
}
