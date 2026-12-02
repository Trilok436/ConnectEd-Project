<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>EduMeet Features</title>
<!-- Features Page CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/Features.css">
<!-- Font Awesome -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
</head>
<body>

    <!-- ✅ NAVBAR (Generic Public Navbar) -->
    <%@ include file="Navbar.jsp" %>

    <!-- ✅ HERO SECTION -->
    <header class="features-hero">
        <h1>Platform Capabilities</h1>
        <p>A complete ecosystem connecting Students, Teachers, and Administrators for seamless learning.</p>
    </header>

    <!-- ✅ FEATURES GRID -->
    <main class="features-container" >
        <div class="features-grid">

            <!-- 1. STUDENT CARD -->
            <div class="feature-card card-student">
                <div class="icon-wrapper">
                    <i class="fa-solid fa-user-graduate"></i>
                </div>
                <h2>For Students</h2>
                <p>Empowering students to clear their doubts instantly by connecting with the right mentors.</p>
                <ul class="feature-list">
                    <li><i class="fa-solid fa-check"></i> Book Doubt Solving Appointments</li>
                    <li><i class="fa-solid fa-check"></i> View Teacher Profiles</li>
                    <li><i class="fa-solid fa-check"></i> Track Appointment Status</li>
                    <li><i class="fa-solid fa-check"></i> Personalized Feedback</li>
                </ul>
            </div>

            <!-- 2. TEACHER CARD -->
            <div class="feature-card card-teacher">
                <div class="icon-wrapper">
                    <i class="fa-solid fa-chalkboard-user"></i>
                </div>
                <h2>For Teachers</h2>
                <p>Efficiently manage your schedule and focus on what matters most: teaching.</p>
                <ul class="feature-list">
                    <li><i class="fa-solid fa-check"></i> Manage Appointment Requests</li>
                    <li><i class="fa-solid fa-check"></i> Set Availability & Schedule</li>
                    <li><i class="fa-solid fa-check"></i> View Student Details</li>
                    <li><i class="fa-solid fa-check"></i> Digital Dashboard</li>
                </ul>
            </div>

            <!-- 3. ADMIN CARD -->
            <div class="feature-card card-admin">
                <div class="icon-wrapper">
                    <i class="fa-solid fa-user-shield"></i>
                </div>
                <h2>For Admins</h2>
                <p>Complete oversight and control to ensure the platform runs smoothly and securely.</p>
                <ul class="feature-list">
                    <li><i class="fa-solid fa-check"></i> View All Appointments</li>
                    <li><i class="fa-solid fa-check"></i> Manage Users (Students/Teachers)</li>
                    <li><i class="fa-solid fa-check"></i> Make Decisions on Conflicts</li>
                    <li><i class="fa-solid fa-check"></i> System Analytics</li>
                </ul>
            </div>

        </div>
    </main>

  <%@ include file="Footer.jsp" %>

</body>
</html>