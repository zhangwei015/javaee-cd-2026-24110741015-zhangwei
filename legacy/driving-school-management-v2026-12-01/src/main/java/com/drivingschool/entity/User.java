package com.drivingschool.entity;

/**
 * 系统用户：管理员 / 教练 / 学员统一账号。
 */
public class User {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    /** 角色：ADMIN / COACH / STUDENT */
    private String role;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
