<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<%
  List<User> users = (List<User>) request.getAttribute("users");
  Map<String,Integer> summary = (Map<String,Integer>) request.getAttribute("summary");
  Map<String,Integer> statusStats = (Map<String,Integer>) request.getAttribute("statusStats");
  Map<String,Integer> branchStats = (Map<String,Integer>) request.getAttribute("branchStats");
  double pct = (Double) request.getAttribute("placementPct");
%>
<h2>Admin Dashboard</h2>
<div class="stats">
<% for (Map.Entry<String,Integer> e : summary.entrySet()) { %><div class="stat"><b><%=e.getValue()%></b><%=e.getKey()%></div><% } %>
<div class="stat"><b><%=String.format("%.1f", pct)%>%</b>Placement %</div>
</div>
<div class="card"><b>Applications by status:</b> <%=statusStats%> &nbsp;|&nbsp; <b>Placed by branch:</b> <%=branchStats%></div>
<h3>Users</h3>
<table>
<tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Approved</th><th></th></tr>
<% for (User u : users) { %>
<tr><td><%=u.getId()%></td><td><%=WebUtil.esc(u.getName())%></td><td><%=WebUtil.esc(u.getEmail())%></td><td><%=u.getRole()%></td><td><%=u.isApproved() ? "Yes" : "No"%></td>
<td><% if (!"ADMIN".equals(u.getRole())) { %><form method="post" action="<%=ctx%>/admin/approve">
<input type="hidden" name="userId" value="<%=u.getId()%>"><input type="hidden" name="approved" value="<%=!u.isApproved()%>">
<button><%=u.isApproved() ? "Revoke" : "Approve"%></button></form><% } %></td></tr>
<% } %>
</table>
<%@ include file="/WEB-INF/views/footer.jspf" %>
