<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<% List<Job> jobs = (List<Job>) request.getAttribute("jobs"); %>
<h2>Post a Job</h2>
<form method="post" action="<%=ctx%>/recruiter/post-job" class="card">
  <label>Title</label><input name="title" required>
  <label>Description</label><textarea name="description" rows="3"></textarea>
  <label>Location</label><input name="location">
  <label>Package (LPA)</label><input name="packageLpa" type="number" step="0.1" min="0">
  <label>Minimum CGPA</label><input name="minCgpa" type="number" step="0.1" min="0" max="10" value="0">
  <label>Allowed branches (comma separated, or ALL)</label><input name="branches" value="ALL">
  <button>Post Job</button>
</form>
<h2>My Jobs</h2>
<table>
<tr><th>Title</th><th>Min CGPA</th><th>Branches</th><th>Status</th><th>Applicants</th><th></th></tr>
<% for (Job j : jobs) { %>
<tr><td><%=WebUtil.esc(j.getTitle())%></td><td><%=j.getMinCgpa()%></td><td><%=WebUtil.esc(j.getAllowedBranches())%></td>
<td><%=j.getStatus()%></td><td><%=j.getApplicantCount()%></td>
<td><a href="<%=ctx%>/recruiter/applicants?jobId=<%=j.getId()%>">View applicants</a>
<% if (j.isOpen()) { %><form method="post" action="<%=ctx%>/recruiter/close-job"><input type="hidden" name="jobId" value="<%=j.getId()%>"><button>Close</button></form><% } %></td></tr>
<% } if (jobs.isEmpty()) { %><tr><td colspan="6">No jobs posted yet.</td></tr><% } %>
</table>
<%@ include file="/WEB-INF/views/footer.jspf" %>
