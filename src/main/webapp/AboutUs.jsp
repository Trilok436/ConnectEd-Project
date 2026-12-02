<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<!-- About Page CSS -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/AboutUs.css">
<!-- Font Awesome -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
<title>Insert title here</title>
</head>
<body>
       <%@ include file="Navbar.jsp" %> 
    <!-- ✅ HERO SECTION -->
    <header class="about-hero">
        <h1>Building the Future of Education</h1>
        <p>We are a team of passionate developers and educators dedicated to bridging the gap between learning and guidance.</p>
    </header>

    <main class="about-container">
        
        <!-- ✅ MISSION STATEMENT -->
        <section class="mission-section">
            <h2>Our Mission</h2>
            <p>
                At ConnectEd, we believe that every student deserves timely guidance. 
                Our platform eliminates the friction of scheduling, allowing teachers to focus on teaching 
                and students to focus on learning. We aim to create a seamless digital ecosystem 
                where knowledge transfer happens effortlessly.
            </p>
        </section>

        <!-- ✅ TEAM SECTION -->
        <section class="team-section">
            <h2>Meet the Creators</h2>
            <div class="team-grid">
                
                <!-- Team Member 1 -->
                <div class="team-card">
                    <div class="team-img-wrapper">
                        <!-- Replace src with actual image or keep generic -->
                        <img src="${pageContext.request.contextPath}/TeacherPhotos/Rohit.jpg" alt="Team Member">
                    </div>
                    <div class="team-info">
                        <h3>John Musk</h3>
                        <span>Lead Developer</span>
                        <div class="social-links">
                            <a href="#"><i class="fa-brands fa-linkedin"></i></a>
                            <a href="#"><i class="fa-brands fa-github"></i></a>
                            <a href="#"><i class="fa-solid fa-envelope"></i></a>
                        </div>
                    </div>
                </div>

                <!-- Team Member 2 (Placeholder) -->
                <div class="team-card">
                    <div class="team-img-wrapper">
                         <!-- Using a placeholder image service for demo -->
                        <img src="${pageContext.request.contextPath}/TeacherPhotos/Arjun.jpg" alt="Team Member">
                    </div>
                    <div class="team-info">
                        <h3>Alex Johnson</h3>
                        <span>UI/UX Designer</span>
                        <div class="social-links">
                            <a href="#"><i class="fa-brands fa-linkedin"></i></a>
                            <a href="#"><i class="fa-brands fa-dribbble"></i></a>
                        </div>
                    </div>
                </div>

                <!-- Team Member 3 (Placeholder) -->
                <div class="team-card">
                    <div class="team-img-wrapper">
                        <img src="${pageContext.request.contextPath}/TeacherPhotos/Radhika.jpg" alt="Team Member">
                    </div>
                    <div class="team-info">
                        <h3>Sarah Lee</h3>
                        <span>Backend Engineer</span>
                        <div class="social-links">
                            <a href="#"><i class="fa-brands fa-linkedin"></i></a>
                            <a href="#"><i class="fa-brands fa-github"></i></a>
                        </div>
                    </div>
                </div>

            </div>
        </section>

        <!-- ✅ STATS ROW -->
        <div class="stats-row">
            <div class="stat-item">
                <h3>500+</h3>
                <p>Students</p>
            </div>
            <div class="stat-item">
                <h3>50+</h3>
                <p>Teachers</p>
            </div>
            <div class="stat-item">
                <h3>1000+</h3>
                <p>Appointments</p>
            </div>
        </div>

    </main>

<%@ include file="Footer.jsp" %>
</body>
</html>