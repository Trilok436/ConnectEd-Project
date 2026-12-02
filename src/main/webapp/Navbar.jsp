<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="Styles/HomeNavbar.css">
</head>
<body>
	<nav>
		<div class="nav-div">
    <div class="logo"><img src="assets/logo.png" alt="Logo"></div>

    <!-- Search Bar -->
    <div class="search-bar">
      <input type="text" placeholder="Search teacher...">
    </div>

    <!-- Nav Links -->
    <ul class="nav-links">
      <li><a href="Index.jsp">Home</a></li>
      <li><a href="Features.jsp">Feature</a></li>
      <li><a href="AboutUs.jsp">About Us</a></li>
      <li><a href="UniversalLogin.jsp">Login</a></li>
    </ul>

    <!-- Mobile Menu -->
    <div class="menu-toggle" onclick="toggleMenu()">☰</div>
    </div>
  </nav>
  <script src="JS/HomeNavbar.js"></script>
</body>
</html>