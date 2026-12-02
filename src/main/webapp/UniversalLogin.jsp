<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/Styles/UniversalLogin.css">

</head>
<body>
	<%String email = (String) request.getAttribute("email"); %>
	<%String msg = (String) request.getAttribute("msg");%>
	<%String notValid = (String) request.getAttribute("notvalid"); %>
	<div class="login-container">
    <h1>Login</h1>
    <form id="loginForm" action='<%= request.getContextPath() %>/loggin' method="post">
      <input type="email" id="email" name="email" <%if(email!=null){ %>value='<%=email%>' <% } %> placeholder="Enter your email" required>
      <input type="password" name="password" id="password" placeholder="Enter your password"  required>
      
      <!-- Role Dropdown -->
      <select id="role" name="designation" required>
        <option value="student" selected>Student</option>
        <option value="teacher">Teacher</option>
        <option value="admin">Admin</option>
      </select>
      
      <button type="submit">Login</button>
      <p>Not registered as a student? <a href="Students/RegisterationPage.jsp">Register here</a></p>
    </form>
   	<p id="error-message" style="color:red; font-size:0.9rem; margin-top:10px;">
   		<% if(msg != null){ %>
   			<a href="Reset.jsp"> <%= msg %></a>
   		<% }else if(notValid != null){ %>
   			<h5><%= notValid %></h5>
   		<%  }%>
   		<% if(request.getParameter("error") != null){ %>
   			<span><%= request.getParameter("error") %></span>
   		<% } %>
   	</p>
    <div style="margin-top: 14px; text-align: center;">
      <a href="<%= request.getContextPath() %>/oauth2/authorization/google"
         style="display:inline-block; width:100%; padding:10px 14px; border-radius:6px; background:#4285F4; color:#fff; font-weight:600; text-decoration:none; box-sizing:border-box;">
        Sign in with Google (OAuth 2.0)
      </a>
    </div>
   	
  </div>
<script src="<%= request.getContextPath() %>/JS/login.js"></script>
</body>
</html>