package com.placement.controller;

import com.placement.exception.AppException;
import com.placement.model.*;
import com.placement.service.ApplicationService;
import com.placement.service.JobService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/recruiter/*")
public class RecruiterServlet extends HttpServlet {
    private final JobService jobService = new JobService();
    private final ApplicationService appService = new ApplicationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/dashboard" : req.getPathInfo();
        Recruiter me = (Recruiter) req.getSession().getAttribute("user");
        try {
            if (path.equals("/applicants")) {
                int jobId = WebUtil.intParam(req, "jobId", -1);
                try {
                    req.setAttribute("job", jobService.getOwnedJob(jobId, me.getId()));
                } catch (AppException e) {
                    WebUtil.error(req, e.getMessage());
                    resp.sendRedirect(req.getContextPath() + "/recruiter/dashboard");
                    return;
                }
                req.setAttribute("applicants", appService.getApplicants(jobId));
                req.setAttribute("statuses", ApplicationStatus.values());
                WebUtil.forward(req, resp, "recruiter/applicants");
            } else {
                req.setAttribute("jobs", jobService.getByRecruiter(me.getId()));
                WebUtil.forward(req, resp, "recruiter/dashboard");
            }
        } catch (AppException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Recruiter me = (Recruiter) req.getSession().getAttribute("user");
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        String redirect = "/recruiter/dashboard";
        try {
            switch (path) {
                case "/post-job":
                    Job j = new Job();
                    j.setRecruiterId(me.getId());
                    j.setTitle(req.getParameter("title"));
                    j.setDescription(req.getParameter("description"));
                    j.setLocation(req.getParameter("location"));
                    j.setPackageLpa(WebUtil.doubleParam(req, "packageLpa", 0));
                    j.setMinCgpa(WebUtil.doubleParam(req, "minCgpa", 0));
                    j.setAllowedBranches(req.getParameter("branches"));
                    jobService.post(j);
                    WebUtil.success(req, "Job posted.");
                    break;
                case "/close-job":
                    jobService.close(WebUtil.intParam(req, "jobId", -1), me.getId());
                    WebUtil.success(req, "Job closed.");
                    break;
                case "/update-status":
                    int jobId = WebUtil.intParam(req, "jobId", -1);
                    appService.updateStatus(WebUtil.intParam(req, "appId", -1), jobId,
                            ApplicationStatus.valueOf(req.getParameter("status")), me.getId());
                    WebUtil.success(req, "Status updated.");
                    redirect = "/recruiter/applicants?jobId=" + jobId;
                    break;
                default:
                    break;
            }
        } catch (AppException | IllegalArgumentException e) {
            WebUtil.error(req, e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + redirect);
    }
}
