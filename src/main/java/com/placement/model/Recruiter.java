package com.placement.model;

public class Recruiter extends User {
    private String companyName;
    private String description;

    public Recruiter() { setApproved(false); } 
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override public String getRole() { return "RECRUITER"; }
    @Override public String getDashboardPath() { return "/recruiter/dashboard"; }
}
