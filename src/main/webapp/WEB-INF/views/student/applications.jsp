<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<% List<Application> apps = (List<Application>) request.getAttribute("applications"); %>
<h2>My Applications</h2>
<p><a href="<%=ctx%>/student/dashboard">&larr; Back to jobs</a></p>
<table>
<tr><th>Job</th><th>Company</th><th>Applied on</th><th>Status</th></tr>
<% for (Application a : apps) { %>
<tr><td><%=WebUtil.esc(a.getJobTitle())%></td><td><%=WebUtil.esc(a.getCompanyName())%></td><td><%=a.getAppliedOn()%></td><td><b><%=a.getStatus()%></b></td></tr>
<% } if (apps.isEmpty()) { %><tr><td colspan="4">You have not applied yet.</td></tr><% } %>
</table>
<%@ include file="/WEB-INF/views/footer.jspf" %>
