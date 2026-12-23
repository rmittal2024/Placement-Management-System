<%@ page contentType="text/html;charset=UTF-8" import="java.util.*,com.placement.model.*,com.placement.controller.WebUtil" %>
<%@ include file="/WEB-INF/views/header.jspf" %>
<h2>Register</h2>
<% String error = (String) request.getAttribute("error"); if (error != null) { %><div class="err"><%=WebUtil.esc(error)%></div><% } %>
<form method="post" action="<%=ctx%>/register" class="card" onsubmit="return checkPw()">
  <label>I am a</label>
  <select name="role" id="role" onchange="toggle()"><option value="STUDENT">Student</option><option value="RECRUITER">Recruiter / Company</option></select>
  <label>Full name</label><input name="name" required>
  <label>Email</label><input type="email" name="email" required>
  <label>Password (min 6 chars)</label><input type="password" name="password" id="pw" required>
  <div id="studentFields">
    <label>Branch (e.g. CSE, IT, ECE)</label><input name="branch">
    <label>CGPA (0-10)</label><input name="cgpa" type="number" step="0.01" min="0" max="10">
    <label>Skills</label><input name="skills" placeholder="Java, SQL, ...">
  </div>
  <div id="companyFields" style="display:none">
    <label>Company name</label><input name="companyName">
    <label>About the company</label><input name="description">
  </div>
  <button>Register</button>
</form>
<p><a href="<%=ctx%>/login">Back to login</a></p>
<script>
function toggle(){var r=document.getElementById('role').value==='STUDENT';
 document.getElementById('studentFields').style.display=r?'block':'none';
 document.getElementById('companyFields').style.display=r?'none':'block';}
function checkPw(){if(document.getElementById('pw').value.length<6){alert('Password must be at least 6 characters');return false;}return true;}
</script>
<%@ include file="/WEB-INF/views/footer.jspf" %>
