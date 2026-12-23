<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<%
  List<Job> jobs = (List<Job>) request.getAttribute("jobs");
  Set<Integer> applied = (Set<Integer>) request.getAttribute("appliedIds");
  Student me = (Student) session.getAttribute("user");
%>
<h2>Open Jobs</h2>
<p>Your profile: <b><%=WebUtil.esc(me.getBranch())%></b>, CGPA <b><%=me.getCgpa()%></b> &nbsp;|&nbsp;
   <a href="<%=ctx%>/student/applications">My Applications</a></p>
<form method="get" class="card inline">
  <input name="q" placeholder="Search title, company, location" value="<%=WebUtil.esc(request.getParameter("q"))%>">
  <select name="sort"><option value="">Newest</option><option value="salary">Highest package</option><option value="company">Company A-Z</option></select>
  <button>Search</button>
</form>
<table>
<tr><th>Title</th><th>Company</th><th>Location</th><th>LPA</th><th>Min CGPA</th><th>Branches</th><th></th></tr>
<% for (Job j : jobs) { %>
<tr><td><%=WebUtil.esc(j.getTitle())%></td><td><%=WebUtil.esc(j.getCompanyName())%></td><td><%=WebUtil.esc(j.getLocation())%></td>
<td><%=j.getPackageLpa()%></td><td><%=j.getMinCgpa()%></td><td><%=WebUtil.esc(j.getAllowedBranches())%></td>
<td><% if (applied.contains(j.getId())) { %>Applied<% } else { %>
<form method="post" action="<%=ctx%>/student/apply"><input type="hidden" name="jobId" value="<%=j.getId()%>"><button>Apply</button></form><% } %></td></tr>
<% } if (jobs.isEmpty()) { %><tr><td colspan="7">No jobs found.</td></tr><% } %>
</table>
<%@ include file="/WEB-INF/views/footer.jspf" %>
