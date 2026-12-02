<%@page import="com.connected.model.Student"%>
<%@ page session="false"  %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Student Profile</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/Profile.css">
</head>
<body>

<%@ include file="Navbar.jsp"%>

<%
    HttpSession session = request.getSession(false);
	Student student = (Student) request.getAttribute("detail");
	if (session == null || session.getAttribute("User") == null || student == null) {
        response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
        return;
    }
%>

<section class="profile-container">
    <div class="profile-Bar">
        
        <div class="profile-banner">
            <div class="profile-image-wrapper">
                <img id="profileImg" src="${pageContext.request.contextPath}/assets/StudentProfile.jpg" alt="Profile Photo">
            </div>
            <div class="banner-info">
                <h2 id="studentName"></h2>
                <p class="role-title">Student Profile</p>
                <div class="contact-row">
                    <div class="contact-item">
                        <i class="fas fa-envelope"></i> <span id="studentEmail"></span>
                    </div>
                    <div class="contact-item">
                        <i class="fas fa-phone"></i> <span id="studentContact"></span>
                    </div>
                    <div class="contact-item">
                        <i class="fas fa-map-marker-alt"></i> <span id="studentAddress"></span>
                    </div>
                </div>
            </div>
        </div>

        <div class="details-section">
            
            <div class="info-grid">
                <div class="info-item"><span>ID:</span> <span id="studentId"></span></div>
                <div class="info-item"><span>Department:</span> <span id="studentDepartment"></span></div>
                <div class="info-item"><span>Course:</span> <span id="studentCourse"></span></div>
                <div class="info-item"><span>Year:</span> <span id="studentYear"></span></div>
                <div class="info-item"><span>Age:</span> <span id="studentAge"></span></div>
            </div>
            </div>
    </div>
</section>

<%@ include file="Footer.html" %>

<script>
    // Convert JSP student object to JS object
    const student = {
        id: "<%= student.getId() %>",
        name: "<%= student.getName() %>",
        email: "<%= student.getEmail() %>",
        contact: "<%= student.getContact() %>",
        department: "<%= student.getDepartment() %>",
        course: "<%= student.getCourse() %>",
        year: "<%= student.getYear() %>",
        age: "<%= student.getAge() %>",
        address: "<%= student.getAddress() %>"
    };

    // Populate HTML with student data
    document.getElementById('studentName').textContent = student.name;
    document.getElementById('studentEmail').textContent = student.email;
    document.getElementById('studentId').textContent = student.id;
    document.getElementById('studentContact').textContent = student.contact;
    document.getElementById('studentDepartment').textContent = student.department;
    document.getElementById('studentCourse').textContent = student.course;
    document.getElementById('studentYear').textContent = student.year;
    document.getElementById('studentAge').textContent = student.age;
    document.getElementById('studentAddress').textContent = student.address;
</script>

</body>
</html>