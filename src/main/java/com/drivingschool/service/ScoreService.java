package com.drivingschool.service;

import com.drivingschool.dao.ScoreDao;
import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Score;
import com.drivingschool.exception.ServiceException;

import java.sql.SQLException;
import java.util.List;

/** 成绩业务：分数区间校验 + 必须记录录入人 */
public class ScoreService {

    private final ScoreDao scoreDao = new ScoreDao();
    private final StudentDao studentDao = new StudentDao();

    public List<Score> list() throws SQLException {
        return scoreDao.findAll();
    }

    public void create(Long studentId, String subject, Integer scoreValue, String examiner) throws SQLException {
        if (studentId == null || subject == null || subject.trim().isEmpty()) {
            throw new ServiceException("学员和科目不能为空");
        }
        if (scoreValue == null || scoreValue < 0 || scoreValue > 100) {
            throw new ServiceException("分数必须在 0 到 100 之间");
        }
        if (examiner == null || examiner.trim().isEmpty()) {
            throw new ServiceException("录入人不能为空，成绩必须留痕");
        }
        if (studentDao.findById(studentId) == null) {
            throw new ServiceException("学员不存在，无法录入成绩");
        }
        Score score = new Score();
        score.setStudentId(studentId);
        score.setSubject(subject.trim());
        score.setScoreValue(scoreValue);
        score.setExaminer(examiner.trim());
        scoreDao.insert(score);
    }
}
