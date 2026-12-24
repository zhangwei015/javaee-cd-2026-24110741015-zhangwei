package com.drivingschool.entity;

/**
 * 教练信息。
 */
public class Coach {
    private Integer id;
    private Integer userId;
    /** 准驾车型，如 C1 / C2 */
    private String licenseType;
    /** 教龄（年） */
    private Integer yearsOfExperience;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getLicenseType() { return licenseType; }
    public void setLicenseType(String licenseType) { this.licenseType = licenseType; }

    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
}
