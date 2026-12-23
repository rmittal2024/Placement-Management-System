package com.placement.controller;

import com.placement.exception.AppException;
import com.placement.model.*;
import com.placement.service.AuthService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.equals("/logout")) {
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        HttpSession s = req.getSession(false);
        if (path.equals("/login") && s != null && s.getAttribute("user") != null) {
            resp.sendRedirect(req.getContextPath() + ((User) s.getAttribute("user")).getDashboardPath());
            return;
        }
        WebUtil.forward(req, resp, path.equals("/register") ? "register" : "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getServletPath().equals("/register")) register(req, resp);
        else login(req, resp);
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = auth.login(req.getParameter("email").trim(), req.getParameter("password"));
            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + user.getDashboardPath());
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            WebUtil.forward(req, resp, "login");
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user;
            if ("RECRUITER".equals(req.getParameter("role"))) {
                Recruiter r = new Recruiter();
                r.setCompanyName(req.getParameter("companyName"));
                r.setDescription(req.getParameter("description"));
                user = r;
            } else {
                Student s = new Student();
                s.setBranch(req.getParameter("branch"));
                s.setCgpa(WebUtil.doubleParam(req, "cgpa", -1));
                s.setSkills(req.getParameter("skills"));
                user = s;
            }
            user.setName(req.getParameter("name"));
            user.setEmail(req.getParameter("email").trim());
            auth.register(user, req.getParameter("password"));
            WebUtil.success(req, user instanceof Recruiter
                    ? "Registered! Please wait for admin approval before logging in."
                    : "Registered! You can log in now.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (AppException e) {
            req.setAttribute("error", e.getMessage());
            WebUtil.forward(req, resp, "register");
        }
    }
}
