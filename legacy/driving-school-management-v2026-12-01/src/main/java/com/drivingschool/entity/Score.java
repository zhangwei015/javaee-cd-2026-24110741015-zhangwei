package com.drivingschool.entity;

import java.util.Date;

/**
 * 考试成绩记录。
 */
public class Score {
    private Integer id;
    private Integer studentId;
    private Integer coachId;
    /** 科目：科目一 / 科目二 / 科目三 */
    private String subject;
    /** 成绩（0-100） */
    private Integer scoreValue;
    private Date examDate;
    /** 状态：PASS / FAIL */
    private String status;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getCoachId() { return coachId; }
    public void setCoachId(Integer coachId) { this.coachId = coachId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public Integer getScoreValue() { return scoreValue; }
    public void setScoreValue(Integer scoreValue) { this.scoreValue = scoreValue; }

    public Date getExamDate() { return examDate; }
    public void setExamDate(Date examDate) { this.examDate = examDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
