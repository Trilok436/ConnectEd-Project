<%@ page session="false"  %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
 <script>
  const baseURL = "${pageContext.request.contextPath}";
  <% HttpSession session = request.getSession(false);
  Object uAttr = (session != null) ? session.getAttribute("UserEmail") : null;
  if (uAttr == null && session != null) uAttr = session.getAttribute("User");
  String userEmail = (uAttr != null) ? uAttr.toString() : "null";%>
  const student_Email = '<%=userEmail%>';
</script>
  <!-- SweetAlert2 Library -->
    <script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<link rel="stylesheet" href="../Styles/Teachers.css">
</head>
<body>
    <%@ include file="Navbar.jsp" %>
    <header class="page-header">
    <h1>Meet Our Teachers</h1>
    <p>Dedicated educators guiding your academic journey</p>
  </header>

  <!-- Teacher Cards Section -->
  <section class="teacher-container" id="teacher-container">
  </section>

  <!-- Popup Modal -->
  <div id="teacherPopup" class="popup-overlay" onclick="closePopup(event)">
    <div class="popup-card">
      <img id="popup-photo" src="" alt="Teacher Photo">
      <h2 id="popup-name"></h2>
      <p id="popup-degree"></p>
      <p><strong>Experience:</strong> <span id="popup-exp"></span> years</p>
      <p><strong>Joined:</strong> <span id="popup-joining"></span></p>
      <p><strong>Subject:</strong> <span id="popup-subject"></span></p>
      <p><strong>Contact:</strong> <span id="popup-contact"></span></p>
      <p class="popup-message" id="popup-message"></p>

      <button class="appointment-btn" id="appointmentmsg" >Book Appointment</button>
    </div>
  </div>

  <script src="../JS/Teachers.js"></script>
</body>
</html>