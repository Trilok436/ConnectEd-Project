<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Manage Students</title>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/AdminDashboard.css">
</head>
<body>
	 <div class="dashboard">
    <!-- Sidebar -->
    <aside class="sidebar">
      <h2>Admin</h2>
      <nav>
        <a href="${pageContext.request.contextPath}/Admin/Dashboard.jsp">📊 Dashboard</a>
        <a href="${pageContext.request.contextPath}/Admin/ManageTeachers.jsp">👩‍🏫 Manage Teachers</a>
        <a href="${pageContext.request.contextPath}/Admin/TotalStudents.jsp">🎓 Manage Students</a>
        <a href="${pageContext.request.contextPath}/Admin/ManageAppointments.jsp" class="active">📅 Appointments</a>
        <a href="${pageContext.request.contextPath}/Admin/addTeacher.jsp">⚙ Add Teacher</a>
      </nav>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <header>
        <h1>Manage Students</h1>
        <div class="profile-icon">👤</div>
      </header>

      <!-- All Students Table -->
      <section class="tables">
        <div class="table-container full-width-table">
          <h2>All Registered Students</h2>
          <table>
            <thead>
                <!-- Columns for the main view -->
                <tr><th>ID</th><th>Name</th><th>Email</th><th>Department</th><th>status</th> <th>Action</th> </tr>
            </thead>
            <!-- The content will be inserted here by JavaScript -->
            <tbody id="all-students-tbody">
                <tr><td colspan="5">Loading students data...</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  
  <!-- Custom Modal for Alerts/Confirmations (REPLACING alert() and confirm()) -->
  <div id="feedback-modal">
      <p id="modal-message"></p>
      <button onclick="document.getElementById('feedback-modal').style.display='none';">OK</button>
  </div>
  
  <!-- Student Detail Modal (New Feature) -->
  <div id="student-detail-modal" class="modal-overlay" style="display: none;">
      <div class="modal-card">
          <span class="modal-close" onclick="closeStudentDetailModal()">&times;</span>
          <h3 class="modal-title">Student Details: <span id="detail-name"></span></h3>
          <div class="modal-content-grid">
              <div><strong>Student ID:</strong> <span id="detail-id"></span></div>
              <div><strong>Email:</strong> <span id="detail-email"></span></div>
              <div><strong>Phone:</strong> <span id="detail-phone"></span></div>
              <div><strong>Department:</strong> <span id="detail-class"></span></div>
              <div><strong>Status:</strong> <span id="detail-status"></span></div>
              <div><strong>Registered Date:</strong> <span id="detail-registered"></span></div>
          </div>
          <button class="button-delete-modal" onclick="deleteStudentFromModal()">Delete Student</button>
      </div>
  </div>

  <script>
    // Global variable setup (as per original code)
    const baseURL = "${pageContext.request.contextPath}";
  </script>
  
<script src="${pageContext.request.contextPath}/JS/TotalStudents.js"></script>
</body>
</html>