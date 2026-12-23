<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<%
  Job job = (Job) request.getAttribute("job");
  List<Application> list = (List<Application>) request.getAttribute("applicants");
  ApplicationStatus[] statuses = (ApplicationStatus[]) request.getAttribute("statuses");
%>
<h2>Applicants: <%=WebUtil.esc(job.getTitle())%></h2>
<p><a href="<%=ctx%>/recruiter/dashboard">&larr; Back</a></p>
<table>
<tr><th>Name</th><th>Branch</th><th>CGPA</th><th>Status</th><th>Change</th></tr>
<% for (Application a : list) { %>
<tr><td><%=WebUtil.esc(a.getStudentName())%></td><td><%=WebUtil.esc(a.getStudentBranch())%></td><td><%=a.getStudentCgpa()%></td><td><b><%=a.getStatus()%></b></td>
<td><form method="post" action="<%=ctx%>/recruiter/update-status">
<input type="hidden" name="jobId" value="<%=job.getId()%>"><input type="hidden" name="appId" value="<%=a.getId()%>">
<select name="status" style="width:auto"><% for (ApplicationStatus s : statuses) { %><option <%=s == a.getStatus() ? "selected" : ""%>><%=s%></option><% } %></select>
<button>Update</button></form></td></tr>
<% } if (list.isEmpty()) { %><tr><td colspan="5">No applicants yet.</td></tr><% } %>
</table>
<%@ include file="/WEB-INF/views/footer.jspf" %>
