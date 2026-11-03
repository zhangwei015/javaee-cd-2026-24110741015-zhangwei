package com.drivingschool.entity;

import java.util.Date;

public class Appointment {
    private Integer id;
    private Integer studentId;
    private Integer coachId;
    private Date appointDate;
    private String timeSlot;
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