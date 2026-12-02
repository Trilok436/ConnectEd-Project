<%@ page session="false" %>
<%@page import="com.connected.model.Teacher"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Teacher Profile</title>
<script>
  <% HttpSession session = request.getSession(false);
  Object uAttr = (session != null) ? session.getAttribute("UserEmail") : null;
  if (uAttr == null && session != null) uAttr = session.getAttribute("User");
  String userEmail = (uAttr != null) ? uAttr.toString() : "null";%>
  const student_Email = '<%=userEmail%>';
  console.log(student_Email);
</script>
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<script src="${pageContext.request.contextPath}/JS/SearchedTeacher.js"></script>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/SearchedTeacher.css">
 </head>
<body>

    <%@ include file="Navbar.jsp" %> 
	<%Teacher teacher = (Teacher) request.getAttribute("teacherDetails");%>
	<div class="container">
   <div class="teacher-card">
  <div class="card-header-section">
    <img src="${pageContext.request.contextPath}/TeacherPhotos/<%=teacher.getPhotoUrl()%>" alt="Teacher Photo" class="teacher-photo">

    <div class="primary-info">
      <h2 class="teacher-name"><%=teacher.getName()%></h2>
      <p class="teacher-id">ID: <%=teacher.getId()%></p>
      <p class="key-stat"><%=teacher.getExperience() %>** years of experience</p>
    </div>
  </div>
  
  <hr> 
  
  <div class="card-body-details">
    <p class="objective-text">*Objective:* <%=teacher.getObjective() %></p>

    <div class="details-grid">
      <p><strong>Subject:</strong> <%=teacher.getSubject() %></p>
      <p><strong>Degree:</strong> <%=teacher.getDegree()%></p>
      <p><strong>Joined:</strong><%=teacher.getJoining() %></p>
      <p><strong>Age:</strong> <%=teacher.getAge() %></p>
    </div>
  </div>
  
  <div class="contact-section">
    <h4>Contact & Location</h4>
    <p><strong>Email:</strong><%=teacher.getEmail() %></p>
    <p><strong>Phone:</strong><%=teacher.getContact() %></p>
    <p><strong>Address:</strong> <%=teacher.getAddress() %></p>
  </div>
  
  <div class="card-footer-action">
    <button class="appointment-button" onclick="bookAppointment('<%=teacher.getName()%>', '<%=teacher.getEmail() %>')">Book an Appointment</button>
  </div>
</div>
</div>
</body>
</html>