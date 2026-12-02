<%@page import="java.text.SimpleDateFormat"%>
<%@page import="com.connected.model.Student"%>
<%@page import="java.util.List"%>
<%@page import="com.connected.model.Teacher"%>
<%@ page session="false" %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Navbar</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeacherNavbar.css">
</head>
<body>
<%
    // --- Session Check (Safe against null session or non-Teacher session objects) ---
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    HttpSession session = request.getSession(false);
    Object userAttr = (session != null) ? session.getAttribute("User") : null;
    Teacher teacher = (userAttr instanceof Teacher) ? (Teacher) userAttr : null;

    if (teacher == null) {
        response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
        return;
    }
    @SuppressWarnings("unchecked")
    List<Student> students = (List<Student>) request.getAttribute("students");
    // --- Data Preparation ---
    SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM, yyyy");
    String joiningDate = (teacher.getJoining() != null) ? sdf.format(teacher.getJoining()) : "N/A";
    
    // Handle potential null values for safety
    String photoUrl = (teacher.getPhotoUrl() != null && !teacher.getPhotoUrl().isBlank()) ? teacher.getPhotoUrl() : "Rohit.jpg";
    String address = (teacher.getAddress() != null && !teacher.getAddress().isEmpty()) ? teacher.getAddress() : "Address not provided";
    String objective = (teacher.getObjective() != null) ? teacher.getObjective() : "N/A";
    String contact = (teacher.getContact() != null) ? teacher.getContact() : "N/A";
    String email = (teacher.getEmail() != null) ? teacher.getEmail() : "N/A";
    String name = (teacher.getName() != null) ? teacher.getName() : "N/A";
    String subject = (teacher.getSubject() != null) ? teacher.getSubject() : "N/A";
    String degree = (teacher.getDegree() != null) ? teacher.getDegree() : "N/A";
    String experience = (teacher.getExperience() != null) ? teacher.getExperience() : "N/A";
    
%>
<nav class="navbar">
    <div class="nav-div">
    <!-- Logo -->
    <div class="logo">
      <a href="../Index.jsp"><img src="${pageContext.request.contextPath}/assets/logo.png" alt="Logo"></a>
    </div>

    <!-- Search Bar -->
    <div class="search-box">
      <input type="text" placeholder="Search...">
      <button><i class="fa-solid fa-magnifying-glass"></i></button>
    </div>

    <!-- Right-side Links -->
    <div class="nav-links">
      <a href="${pageContext.request.contextPath}/Teacher/TeacherDashBoard.jsp">Dashboard</a>
      <a href="${pageContext.request.contextPath}/Teacher/CreateMeeting.jsp">Create Meet</a>
      <a href="${pageContext.request.contextPath}/Teacher/Profile.jsp?User=<%=teacher%>">Profile</a>
      <a href="${pageContext.request.contextPath}/Studentslist">students</a>
      <button class="logout-btn" onclick="logout()" > Logout &nbsp;<i class="fa-solid fa-right-from-bracket"></i></button>
    </div>
    </div>
  </nav>
</body>
</html>