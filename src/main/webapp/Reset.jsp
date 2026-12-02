<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Forgot Password</title>
<link rel="stylesheet" href="Styles/Reset.css">
</head>
<body>
<%
    String msg = (String) request.getAttribute("msg");
    String error = (String) request.getAttribute("error");
    String showOtp = (String) request.getAttribute("showOtp");
    String designation = (String) request.getAttribute("designation");
    String email = (String) request.getAttribute("email");
%>

<div class="login-container">
    <h1>Forgot Password</h1>

    <!-- Step 1: Enter Email -->
    <form action="SendOtp" method="post">
        <input type="email" name="email" placeholder="Enter your registered email"
               value="<%= email != null ? email : "" %>" required>
        <select name="designation" required>
            <option value="student" <%= "student".equals(designation) ? "selected" : "" %>>Student</option>
            <option value="teacher" <%= "teacher".equals(designation) ? "selected" : "" %>>Teacher</option>
            <option value="admin" <%= "admin".equals(designation) ? "selected" : "" %>>Admin</option>
        </select>
        <button type="submit">Send OTP</button>
    </form>

    <% if (msg != null) { %>
        <p style="color:green;"><%= msg %></p>
    <% } %>

    <% if (error != null) { %>
        <p style="color:red;"><%= error %></p>
    <% } %>

    <% if ("true".equals(showOtp)) { %>
    <!-- Step 2: Enter OTP -->
    <form action="VerifyOtp" method="post" style="margin-top:20px;">
        <input type="hidden" name="email" value="<%= email %>">
        <input type="text" name="otp" placeholder="Enter OTP" required>
        <button type="submit">Verify OTP</button>
    </form>
    <% } %>

</div>
</body>
</html>