package com.drivingschool.mapper;

import com.drivingschool.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface CoachMapper {
    // 查这个教练收到的所有预约
    @Select("SELECT * FROM appointment WHERE coach_id = #{coachId}")
    List<Appointment> findByCoachId(Integer coachId);

    // 审批通过
    @Update("UPDATE appointment SET status = 'CONFIRMED' WHERE id = #{id}")
    void confirm(Integer id);

    // 拒绝
    @Update("UPDATE appointment SET status = 'REJECTED' WHERE id = #{id}")
    void reject(Integer id);
}