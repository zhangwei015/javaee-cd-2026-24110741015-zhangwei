package com.drivingschool.service;

import com.drivingschool.dao.AppointmentDao;
import com.drivingschool.dao.CoachDao;
import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Appointment;
import com.drivingschool.entity.Coach;
import com.drivingschool.entity.Student;

import java.util.Date;
import java.util.List;

/**
 * 预约业务层：包含真实业务规则校验。
 * 入参均为系统用户 ID（User.id），由本层解析为学员/教练实体后落库。
 */
public class AppointmentService {

    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final StudentDao studentDao = new StudentDao();
    private final CoachDao coachDao = new CoachDao();

    /**
     * 学员提交预约。
     * 业务规则：
     * 1. 学员、教练必须存在；
     * 2. 预约日期不能为空，且不能早于当前日期；
     * 3. 时段不能为空。
     *
     * @return 校验通过返回 null；否则返回错误提示信息
     */
    public String addAppointment(Integer studentUserId, Integer coachUserId,
                                 Date appointDate, String timeSlot) {
        if (studentUserId == null) {
            return "预约学员不能为空";
        }
        Student student = studentDao.findByUserId(studentUserId);
        if (student == null) {
            return "学员信息不存在";
        }
        if (coachUserId == null) {
            return "请选择授课教练";
        }
        Coach coach = coachDao.findByUserId(coachUserId);
        if (coach == null) {
            return "教练信息不存在";
        }
        if (appointDate == null) {
            return "预约日期不能为空";
        }
        // 业务规则：预约时间不能早于当前日期
        java.sql.Date todaySql = new java.sql.Date(System.currentTimeMillis());
        java.sql.Date appointSql = new java.sql.Date(appointDate.getTime());
        if (appointSql.before(todaySql)) {
            return "预约时间不能早于当前日期";
        }
        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            return "预约时段不能为空";
        }

        Appointment appointment = new Appointment();
        appointment.setStudentId(student.getId());
        appointment.setCoachId(coach.getId());
        appointment.setAppointDate(appointDate);
        appointment.setTimeSlot(timeSlot.trim());
        appointment.setStatus("PENDING");
        appointmentDao.insert(appointment);
        return null;
    }

    /**
     * 查询某学员（按用户 ID）的预约。
     */
    public List<Appointment> listByStudentUserId(Integer userId) {
        Student student = studentDao.findByUserId(userId);
        if (student == null) {
            return new java.util.ArrayList<Appointment>();
        }
        return appointmentDao.findByStudentId(student.getId());
    }

    /**
     * 查询某教练（按用户 ID）收到的预约。
     */
    public List<Appointment> listByCoachUserId(Integer userId) {
        Coach coach = coachDao.findByUserId(userId);
        if (coach == null) {
            return new java.util.ArrayList<Appointment>();
        }
        return appointmentDao.findByCoachId(coach.getId());
    }

    /**
     * 教练确认预约。
     */
    public String confirm(Integer id) {
        if (id == null) {
            return "预约记录不存在";
        }
        appointmentDao.updateStatus(id, "CONFIRMED");
        return null;
    }

    /**
     * 教练拒绝预约。
     */
    public String reject(Integer id) {
        if (id == null) {
            return "预约记录不存在";
        }
        appointmentDao.updateStatus(id, "REJECTED");
        return null;
    }
}
