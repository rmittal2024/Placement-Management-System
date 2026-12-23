package com.placement.controller;

import com.placement.exception.AppException;
import com.placement.model.*;
import com.placement.service.ApplicationService;
import com.placement.service.JobService;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {
    private final JobService jobService = new JobService();
    private final ApplicationService appService = new ApplicationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/dashboard" : req.getPathInfo();
        Student me = (Student) req.getSession().getAttribute("user");
        try {
            List<Application> mine = appService.getByStudent(me.getId());
            if (path.equals("/applications")) {
                req.setAttribute("applications", mine);
                WebUtil.forward(req, resp, "student/applications");
                return;
            }
            Set<Integer> applied = new HashSet<>();
            for (Application a : mine) applied.add(a.getJobId());
            req.setAttribute("jobs", jobService.search(req.getParameter("q"), req.getParameter("sort")));
            req.setAttribute("appliedIds", applied);
            WebUtil.forward(req, resp, "student/dashboard");
        } catch (AppException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Student me = (Student) req.getSession().getAttribute("user");
        if ("/apply".equals(req.getPathInfo())) {
            try {
                appService.apply(me, WebUtil.intParam(req, "jobId", -1));
                WebUtil.success(req, "Application submitted!");
            } catch (AppException e) { 
                WebUtil.error(req, e.getMessage());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/student/dashboard");
    }
}
