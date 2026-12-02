<%@ page session="false"  %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Appointments List</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/Appointment.css">
<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<!-- SCRIPTS START (Bridge Layer) -->
<script>
  const baseURL = "${pageContext.request.contextPath}";
  <% 
     // Ensure the student's email is available here for fetching data
     HttpSession session = request.getSession(false);
     if (session == null || session.getAttribute("User") == null) {
         response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
         return;
     }
     String userEmail = (session != null && session.getAttribute("User") != null) 
                        ? (String)session.getAttribute("User") 
                        : "null";
  %>
  // *DEFINE GLOBAL VARIABLE HERE*
  const studentEmail = '<%= userEmail %>';
  console.log(studentEmail);
</script>
<script src="${pageContext.request.contextPath}/JS/Appointment.js"></script>
<!-- SCRIPTS END -->

</head>
<body>
    <%@ include file="Navbar.jsp" %>
    <header class="page-header">
        <h1>My Scheduled Appointments</h1>
        <p>A list of your booking requests and confirmed meetings.</p>
    </header>

    <section class="appointments-container">
        <!-- ... rest of your HTML table structure ... -->
        <table id="appointments-table">
            <thead>
                <tr>
                    <th>Type</th>
                    <th>Subject</th>
                    <th>Teacher</th>
                    <th>Meeting Time</th>
                    <th>Topic / Message</th>
                    <th>Status</th>
                    <th>Google Meet</th>
                    <th>Attendance</th>
                </tr>
            </thead>
            <tbody id="appointments-tbody">
                <tr><td colspan="8">Loading appointments...</td></tr>
            </tbody>
        </table>
    </section>
    
    <!-- Load external JS file last -->
    <script src="${pageContext.request.contextPath}/JS/Appointment.js"></script>

    <%@ include file="Footer.html"%>
</body>
</html>