<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Student Navbar</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/StudentNavbar.css">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" integrity="sha512-Evv84Mr4kqVGRNSgIGL/F/aIDqQb7xQ2vcrdIwxfjThSH8CSR7PBEakCr51Ck+w+/U6swU2Im1vVX0SVk9ABhg==" crossorigin="anonymous" referrerpolicy="no-referrer" />
<script> const APP_CONTEXT = "${pageContext.request.contextPath}";</script>
<script src="${pageContext.request.contextPath}/JS/StudentNavbar.js"></script>
</head>
<body>
		<!-- Navbar -->
  <nav class="navbar">
    <div class="nav-div">
    <!-- Logo -->
    <div class="logo">
      <a href="${pageContext.request.contextPath}/Index.jsp"><img src="${pageContext.request.contextPath}/assets/logo.png" alt="Logo"></a>
    </div>

    <!-- Search Bar -->
    <div class="search-box">
      <form action="${pageContext.request.contextPath}/TeacherProfileServlet" method="GET">
        <input type="text" 
               name="searchTeacher" 
               id="search-input" 
               placeholder="Search..."
               onkeyup="showSuggestions(this.value)"
               autocomplete="off">
               
        <button type="submit">
            <i class="fa-solid fa-magnifying-glass"></i>
        </button>
    	</form>
    	<div id="suggestion-box"></div>
    </div>

    <!-- Right-side Links -->
    <div class="nav-links">
      <a href="${pageContext.request.contextPath}/Students/Appointment.jsp"> Meeting</a>
      <a href="${pageContext.request.contextPath}/Students/Teachers.jsp">Teachers</a>
      <a href="${pageContext.request.contextPath}/Profile"><i class="fa-solid fa-user"></i> &nbsp; Profile</a>
      <a href="${pageContext.request.contextPath}/Logout">
      	<button class="logout-btn"> Logout &nbsp; <i class="fa-solid fa-right-from-bracket"></i></button>
      </a>
    </div>
    </div>
  </nav>
</body>
</html>