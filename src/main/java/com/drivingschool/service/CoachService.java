package com.drivingschool.service;

import com.drivingschool.dao.CoachDao;
import com.drivingschool.entity.Coach;

import java.sql.SQLException;
import java.util.List;

/** 教练服务：页面下拉框与列表使用 */
public class CoachService {

    private final CoachDao coachDao = new CoachDao();

    public List<Coach> list() throws SQLException {
        return coachDao.findAll();
    }
}
