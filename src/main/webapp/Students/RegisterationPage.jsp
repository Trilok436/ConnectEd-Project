<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../Styles/Registration.css">
</head>
<body>
	<% String msg = (String) request.getAttribute("error"); %>
	    <div class="register-container">
    <h1>Student Registration</h1>
    <%
	if (msg != null) {
	%>
  <div class="red-alert">
	<h6 >
		<%=msg%>
		<br>
	</h6>
  </div>
	<%
	}
	%>
    <form id="registerForm" action='../registerr' method="post" class="grid-container">
      
      <!-- Account Credentials -->
      <div class="form-group">
        <label>Email</label> 
        <input type="email" name="email" id="email" placeholder="Enter Your Email" required>
      </div>
      <div class="form-group">
        <label>Password</label>
        <input type="password" name="password" id="password" placeholder="Enter a Strong Password" required>
      </div>
      <div class="form-group">
        <label>Confirm Password</label>
        <input type="password" id="confirmPassword" name="password" placeholder="Re-Enter Your Password" required>
      </div>
      <!-- Personal Information -->
      <div class="form-group">
        <label>Full Name</label>
        <input type="text" name="name" id="fullName" placeholder="Enter Your Full Name" required>
      </div>
      <div class="form-group">
        <label>Student ID</label>
        <input type="text" name="studentId" placeholder="Enter Your Colledge ID" id="studentId" required>
      </div>
      <div class="form-group">
        <label>Contact</label>
        <input type="text" id="contact" name="contact" placeholder="Contact Number" required>
      </div>
      <div class="form-group">
        <label>Age</label>
        <input type="number" name="age" id="age" placeholder="Enter Your Age" required>
      </div>
      <div class="form-group-full-width">
        <label>Address</label>
        <textarea name="address" id="address" placeholder="Your Address" required></textarea>
      </div>

      <!-- Academic Information -->
      <div class="form-group">
        <label>Program</label>
        <select name="program" id="program" required>
            <option value="" disabled selected>Course/Program</option>
          <option value="B.Sc" >B.Sc</option>
          <option value="M.Sc">M.Sc</option>
          <option value="B.Tech">B.Tech/BE</option>
        </select>
      </div>

      <div class="form-group" id="departmentGroup" style="display:none;">
        <label>Department</label>
        <select name="department" id="department"></select>
      </div>

      <div class="form-group"  id="yearGroup" style="display:none;">
        <label>Year</label>
        <select id="year" name="year"></select>
      </div>

      <div class="form-full">
        <button type="submit">Register</button>
      </div>
    </form>
    <p id="error-message" style="color:red; margin-top:10px;"></p>
  </div>
	  <script src="../JS/registration.js"></script>
</body>
</html>