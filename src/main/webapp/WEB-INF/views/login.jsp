<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<h2>Login</h2>
<% String error = (String) request.getAttribute("error"); if (error != null) { %><div class="err"><%=WebUtil.esc(error)%></div><% } %>
<form method="post" action="<%=ctx%>/login" class="card">
  <label>Email</label><input type="email" name="email" required>
  <label>Password</label><input type="password" name="password" required>
  <button>Login</button>
</form>
<p>New here? <a href="<%=ctx%>/register">Register</a></p>
<%@ include file="/WEB-INF/views/footer.jspf" %>
