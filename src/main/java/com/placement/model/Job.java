package com.placement.model;

import java.util.Set;
import java.util.TreeSet;

public class Job {
    private int id;
    private int recruiterId;
    private String title;
    private String description;
    private String location;
    private double packageLpa;
    private double minCgpa;
    private String allowedBranches = "ALL";
    private String status = "OPEN";
    private int applicantCount;
    private String companyName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRecruiterId() { return recruiterId; }
    public void setRecruiterId(int recruiterId) { this.recruiterId = recruiterId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public double getPackageLpa() { return packageLpa; }
    public void setPackageLpa(double packageLpa) { this.packageLpa = packageLpa; }
    public double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(double minCgpa) { this.minCgpa = minCgpa; }
    public String getAllowedBranches() { return allowedBranches; }
    public void setAllowedBranches(String allowedBranches) { this.allowedBranches = allowedBranches; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getApplicantCount() { return applicantCount; }
    public void setApplicantCount(int applicantCount) { this.applicantCount = applicantCount; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public boolean isOpen() { return "OPEN".equals(status); }


    public Set<String> getBranchSet() {
        Set<String> set = new TreeSet<>();
        for (String b : allowedBranches.split(",")) {
            if (!b.trim().isEmpty()) set.add(b.trim().toUpperCase());
        }
        return set;
    }

    public boolean isBranchAllowed(String branch) {
        Set<String> set = getBranchSet();
        return set.contains("ALL") || set.contains(branch.toUpperCase());
    }
}
