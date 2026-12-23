package com.placement.model;

public class Admin extends User {
    @Override public String getRole() { return "ADMIN"; }
    @Override public String getDashboardPath() { return "/admin/dashboard"; }
}
