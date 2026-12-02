<%@page import="com.connected.model.Teacher"%>
<%@page import="java.text.SimpleDateFormat"%>
<%@page import="java.util.Date"%>
<%@ page session="false" %>

<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Teacher Profile</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeacherProfile.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeachersDashboard.css">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
 </head>
<body>

<%@ include file="Navbar.jsp" %>

<section class="profile-container">
    <div class="profile-Bar">
        
        <div class="profile-banner">
            <div class="profile-image-wrapper">
                <img id="profileImg" src="${pageContext.request.contextPath}/TeacherPhotos/<%= photoUrl %>" alt="Profile Photo">
            </div>
            <div class="banner-info">
                <h2 id="teacherName"><%= name %></h2>
                <p class="role-title">Teacher Profile</p>
                <div class="contact-row">
                    <div class="contact-item">
                        <i class="fas fa-envelope"></i> <span id="teacherEmail"><%= email %></span>
                    </div>
                    <div class="contact-item">
                        <i class="fas fa-phone"></i> <span id="teacherContact"><%= contact %></span>
                    </div>
                    <div class="contact-item">
                        <i class="fas fa-map-marker-alt"></i> <span id="teacherAddress"><%= address %></span>
                    </div>
                </div>
            </div>
        </div>

        <div class="details-section">
            
            <div class="info-grid">
                <div class="info-item"><span>ID:</span> <span id="teacherId"><%= teacher.getId() != null ? teacher.getId() : "N/A" %></span></div>
                <div class="info-item"><span>Subject:</span> <span id="teacherSubject"><%= subject %></span></div>
                <div class="info-item"><span>Degree:</span> <span id="teacherDegree"><%= degree %></span></div>
                <div class="info-item"><span>Experience:</span> <span id="teacherExperience"><%= experience %></span></div>
                <div class="info-item"><span>Joining Date:</span> <span id="teacherJoining"><%= joiningDate %></span></div>
                <div class="info-item"><span>Age:</span> <span id="teacherAge"><%= teacher.getAge() != null ? teacher.getAge() : "N/A" %></span></div>
                <div class="info-item"><span>Salary:</span> <span><%= teacher.getSalary() != null ? teacher.getSalary() : "N/A" %></span></div>
            </div>
            
            <div class="objective-section">
                <h3>Profile Objective</h3>
                <p id="teacherObjective"><%= objective %></p>
            </div>
            
        </div>
    </div>
</section>
<%@ include file="Footer.html" %>

<script>
    // Logout function (Copied from your TeachersDashboard.jsp)
    function logout(){
        if(confirm("Logout now ?")){
            window.location.href = "${pageContext.request.contextPath}/Logout"; // Corrected 'fref' to 'href'
        }
    }
</script>

</body>
</html>