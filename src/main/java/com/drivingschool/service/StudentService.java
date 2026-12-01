package com.drivingschool.service;

import com.drivingschool.dao.StudentDao;
import com.drivingschool.entity.Student;
import com.drivingschool.exception.ServiceException;

import java.sql.SQLException;
import java.util.List;

/** 学员业务：姓名、手机号校验，手机号唯一 */
public class StudentService {

    private final StudentDao studentDao = new StudentDao();

    public List<Student> list() throws SQLException {
        return studentDao.findAll();
    }

    public void create(String name, String phone, String licenseType) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("学员姓名不能为空");
        }
        if (phone == null || !phone.matches("^1\\d{10}$")) {
            throw new ServiceException("手机号必须是 1 开头的 11 位数字");
        }
        if (studentDao.existsByPhone(phone)) {
            throw new ServiceException("该手机号已登记过学员，请勿重复添加");
        }
        Student s = new Student();
        s.setName(name.trim());
        s.setPhone(phone);
        s.setLicenseType(licenseType == null || licenseType.isEmpty() ? "C1" : licenseType);
        s.setStatus("在学");
        studentDao.insert(s);
    }
}
