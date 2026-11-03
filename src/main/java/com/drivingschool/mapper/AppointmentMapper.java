package com.drivingschool.mapper;

import com.drivingschool.entity.Appointment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface AppointmentMapper {
    // 学员提交预约
    @Insert("INSERT INTO appointment(student_id, coach_id, appoint_date, time_slot, status) VALUES(#{studentId}, #{coachId}, #{appointDate}, #{timeSlot}, 'PENDING')")
    void insert(Appointment appointment);

    // 查某个学员的所有预约
    @Select("SELECT * FROM appointment WHERE student_id = #{studentId}")
    List<Appointment> findByStudentId(Integer studentId);
}