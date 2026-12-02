<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
 <link rel="stylesheet" href="Styles/Index.css">
</head>
<body>
	<%@ include file="Navbar.jsp" %>
  <!-- Carousel -->
<div id="carouselExampleSlidesOnly" class="carousel">
    <div class="carousel-inner">
      <div class="carousel-item active">
        <img src="assets\Carousel.jpg" class="d-block w-100" alt="Slide 1">
      </div>
      <div class="carousel-item">
        <img src="assets\Carousel2.jpg" class="d-block w-100" alt="Slide 2">
      </div>
      <div class="carousel-item">
        <img src="assets/carousel5.jpg" class="d-block w-100" alt="Slide 3">
      </div>
    </div>
  </div>
  <!-- Welcome Section -->
   <section class="welcome-grid">
  <!-- Left Side (Card + Text) -->
  <div class="welcome-card">
    <h2>Welcome</h2>
    <p>
      This platform helps students and teachers stay connected.  
      Easily schedule, communicate, and grow your learning journey with us.  
    </p>
    <a href="Students/StudentDashboard.jsp" class="btn">Get Started</a>
  </div>

  <!-- Right Side (Sticker Image) -->
  <div class="welcome-image">
    <img class="img-tattoo" src="assets/WelcomeTattoo.png" alt="Sticker Illustration">
  </div>
</section>

<div class="borderLine"></div>

<!-- FEATURES -->
 <section class="features">
  <h2 class="section-title">Our Features</h2>
  <div class="features-grid">
    
    <!-- Book Appointment -->
    <div class="feature-card">
      <h3>📅 Book Appointment</h3>
      <p>Schedule your meeting with teachers quickly and manage your study time effectively.</p>
    </div>

    <!-- Appointment Status -->
    <div class="feature-card">
      <h3>✅ Appointment Status</h3>
      <p>Check your appointment status in real-time and get notified of approvals or changes.</p>
    </div>

    <!-- Send Message -->
    <div class="feature-card">
      <h3>💬 Send Message</h3>
      <p>Communicate directly with your teachers anytime with instant messaging support.</p>
    </div>

    <!-- Teachers Directory -->
    <div class="feature-card">
      <h3>👨‍🏫 Teachers Directory</h3>
      <p>Browse and search teachers by department and subject for quick connections.</p>
    </div>

  </div>
</section>

<!-- About Section -->
<section class="about">
  <div class="about-grid">
    <!-- Left Side: Image -->
    <div class="about-image">
      <img src="assets/About.jpg" alt="About EduMeet">
    </div>

    <!-- Right Side: Text -->
    <div class="about-content">
      <h2>About EduMeet</h2>
      <p>
        EduMeet is a smart student–teacher appointment booking system designed 
        to simplify communication and scheduling. Students can easily search teachers, 
        book appointments, send messages, and track their learning journey in one place.
      </p>
      <p>
        With a modern and responsive interface, EduMeet ensures convenience for 
        both students and teachers — making education more accessible and effective.
      </p>
      <a href="Features.jsp" class="btn-about">Explore Features</a>
    </div>
  </div>
</section>

<!-- Call to Action Section -->
<section class="cta">
  <h2>Start Your Learning Journey Today!</h2>
  <p>Connect with teachers, book appointments, and grow smarter every day.</p>
  <a href="UniversalLogin.jsp" class="btn-cta">Get Started</a>
</section>

<!-- Footer -->
<%@ include file="Footer.jsp" %>

  <script src="JS/Home.js"></script>
</body>
</html>