package com.placement.model;

public class Student extends User {
    private String branch;
    private double cgpa;
    private String skills;

    public Student() { setApproved(true); }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    @Override public String getRole() { return "STUDENT"; }
    @Override public String getDashboardPath() { return "/student/dashboard"; }
}
