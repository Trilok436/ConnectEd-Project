<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="Styles/Update.css">
<script src="JS/Update.js" defer></script>
</head>
<body>
<%
    String designation = (String) request.getAttribute("designation"); //role of user
    String email = (String) request.getAttribute("email"); // received from OTP verification
%>

<div class="reset-container">
    <h1>Reset Password</h1>

    <form action='ResetPassword' method='post' onsubmit="return validatePassword()">

        <!-- Hidden email from session -->
        <input type="hidden" name="email" value="<%= email %>">
		<input type="hidden" name ="designation" value="<%= designation %>">
        <!-- New Password -->
        <input type="password" id="newPassword" name="newPassword" placeholder="Enter new password" required>

        <!-- Confirm Password -->
        <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm new password" required>

        <!-- Strength Meter -->
        <div id="strengthMessage"></div>

        <button type="submit">Reset Password</button>
        
    </form>
</div>
</body>
</html>