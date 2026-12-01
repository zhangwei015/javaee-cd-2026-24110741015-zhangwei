package com.drivingschool.service;

import com.drivingschool.dao.AppointmentDao;
import com.drivingschool.dao.CoachDao;
import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Appointment;
import com.drivingschool.entity.Coach;
import com.drivingschool.exception.ServiceException;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约业务：这里承载"真实业务规则"，不是简单 CRUD。
 * <ul>
 *   <li>规则1：预约时间不能早于当前时间；</li>
 *   <li>规则2：同一教练同一天的有效预约不能超过其 daily_limit；</li>
 *   <li>规则3：同一学员同一时间点不能重复预约；</li>
 *   <li>规则4：学员必须存在于系统中。</li>
 * </ul>
 */
public class AppointmentService {

    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final CoachDao coachDao = new CoachDao();
    private final StudentDao studentDao = new StudentDao();

    public List<Appointment> list() throws SQLException {
        return appointmentDao.findAll();
    }

    public void create(Long studentId, Long coachId, LocalDateTime appointTime) throws SQLException {
        if (studentId == null || coachId == null || appointTime == null) {
            throw new ServiceException("学员、教练、预约时间都不能为空");
        }
        if (studentDao.findById(studentId) == null) {
            throw new ServiceException("学员不存在，无法预约");
        }
        Coach coach = coachDao.findById(coachId);
        if (coach == null) {
            throw new ServiceException("教练不存在，无法预约");
        }
        // 规则1：不能预约过去的时间
        if (appointTime.isBefore(LocalDateTime.now())) {
            throw new ServiceException("预约时间不能早于当前时间");
        }
        // 规则2：教练每日名额限制
        int used = appointmentDao.countByCoachAndDate(coachId, appointTime.toLocalDate());
        if (used >= coach.getDailyLimit()) {
            throw new ServiceException(String.format("教练 %s 在 %s 的预约已满（上限 %d 人）",
                    coach.getName(), appointTime.toLocalDate(), coach.getDailyLimit()));
        }
        // 规则3：同一学员同一时间不能重复预约
        if (appointmentDao.existsByStudentAndTime(studentId, appointTime)) {
            throw new ServiceException("该学员在同一时间已有预约，请勿重复提交");
        }

        Appointment appointment = new Appointment();
        appointment.setStudentId(studentId);
        appointment.setCoachId(coachId);
        appointment.setAppointTime(java.sql.Timestamp.valueOf(appointTime));
        appointment.setStatus("已预约");
        appointmentDao.insert(appointment);
    }

    public void cancel(Long id) throws SQLException {
        if (id == null) {
            throw new ServiceException("预约编号不能为空");
        }
        appointmentDao.updateStatus(id, "已取消");
    }
}
