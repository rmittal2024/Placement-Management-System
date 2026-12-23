package com.placement.controller;

import com.placement.exception.AppException;
import com.placement.model.User;
import com.placement.service.AdminService;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<User> users = adminService.getAllUsers();
            Map<String, Integer> summary = adminService.getSummary(users);
            req.setAttribute("users", users);
            req.setAttribute("summary", summary);
            req.setAttribute("placementPct", adminService.placementPercentage(summary));
            req.setAttribute("statusStats", adminService.statusStats());
            req.setAttribute("branchStats", adminService.branchPlacements());
            WebUtil.forward(req, resp, "admin/dashboard");
        } catch (AppException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if ("/approve".equals(req.getPathInfo())) {
            try {
                adminService.setApproval(WebUtil.intParam(req, "userId", -1),
                        Boolean.parseBoolean(req.getParameter("approved")));
                WebUtil.success(req, "User updated.");
            } catch (AppException e) {
                WebUtil.error(req, e.getMessage());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
    }
}
