package com.drivingschool.entity;

import java.util.Date;

/**
 * 练车预约记录。
 */
public class Appointment {
    private Integer id;
    private Integer studentId;
    private Integer coachId;
    private Date appointDate;
    /** 时段：上午 / 下午 / 晚上 */
    private String timeSlot;
    /** 状态：PENDING / CONFIRMED / REJECTED */
    private String status;
    private Date createdAt;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getCoachId() { return coachId; }
    public void setCoachId(Integer coachId) { this.coachId = coachId; }

    public Date getAppointDate() { return appointDate; }
    public void setAppointDate(Date appointDate) { this.appointDate = appointDate; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
