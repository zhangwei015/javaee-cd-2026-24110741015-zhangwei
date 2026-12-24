package com.drivingschool.service;

import com.drivingschool.dao.CoachDao;
import com.drivingschool.dao.ScoreDao;
import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Coach;
import com.drivingschool.entity.Score;
import com.drivingschool.entity.Student;

import java.util.Date;
import java.util.List;

/**
 * 成绩业务层：包含成绩区间等业务规则校验。
 * 入参均为系统用户 ID（User.id），由本层解析为学员/教练实体后落库。
 */
public class ScoreService {

    private final ScoreDao scoreDao = new ScoreDao();
    private final StudentDao studentDao = new StudentDao();
    private final CoachDao coachDao = new CoachDao();

    /**
     * 登记成绩。
     * 业务规则：
     * 1. 学员、教练必须存在；
     * 2. 科目不能为空；
     * 3. 成绩必须在 0-100 之间；
     * 4. 按是否达到 60 分自动判定 PASS / FAIL。
     *
     * @return 校验通过返回 null；否则返回错误提示信息
     */
    public String addScore(Integer studentUserId, Integer coachUserId,
                           String subject, Integer scoreValue, Date examDate) {
        if (studentUserId == null) {
            return "学员不能为空";
        }
        Student student = studentDao.findByUserId(studentUserId);
        if (student == null) {
            return "学员信息不存在";
        }
        if (coachUserId == null) {
            return "教练不能为空";
        }
        Coach coach = coachDao.findByUserId(coachUserId);
        if (coach == null) {
            return "教练信息不存在";
        }
        if (subject == null || subject.trim().isEmpty()) {
            return "考试科目不能为空";
        }
        if (scoreValue == null) {
            return "成绩不能为空";
        }
        if (scoreValue < 0 || scoreValue > 100) {
            return "成绩必须在 0-100 之间";
        }
        // 60 分及以上判定通过
        Score score = new Score();
        score.setStudentId(student.getId());
        score.setCoachId(coach.getId());
        score.setSubject(subject.trim());
        score.setScoreValue(scoreValue);
        score.setExamDate(examDate);
        score.setStatus(scoreValue >= 60 ? "PASS" : "FAIL");
        scoreDao.insert(score);
        return null;
    }

    /**
     * 查询全部成绩。
     */
    public List<Score> listAll() {
        return scoreDao.findAll();
    }

    /**
     * 查询某学员（按用户 ID）成绩。
     */
    public List<Score> listByStudentUserId(Integer userId) {
        Student student = studentDao.findByUserId(userId);
        if (student == null) {
            return new java.util.ArrayList<Score>();
        }
        return scoreDao.findByStudentId(student.getId());
    }
}
