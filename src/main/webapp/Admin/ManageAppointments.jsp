<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Manage Appointments</title>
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
        <a href="${pageContext.request.contextPath}/Teacher/CreateMeeting.jsp">📹 Create Google Meet</a>
        <a href="${pageContext.request.contextPath}/Admin/addTeacher.jsp">⚙ Add Teacher</a>
      </nav>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <header>
        <h1>Manage Appointments</h1>
        <div class="profile-icon">👤</div>
      </header>

      <section class="tables">
        <div class="table-container full-width-table">
          <h2>All Appointments</h2>
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Topic</th>
                <th>Student Email</th>
                <th>Scheduled Date</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody id="appointments-tbody">
              <tr><td colspan="7">Loading appointments...</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>

 <!-- Feedback Modal -->
  <div id="feedback-modal">
    <p id="modal-message"></p>
    <button onclick="document.getElementById('feedback-modal').style.display='none';">OK</button>
  </div>

  <!-- Appointment Detail Modal -->
  <div id="appointment-detail-modal" class="modal-overlay" style="display:none;">
    <div class="modal-card">
      <span class="modal-close" onclick="closeAppointmentDetailModal()">&times;</span>

      <h3 class="modal-title">Appointment Details</h3>
      <div class="modal-content-grid">
        <div><strong>ID:</strong> <span id="detail-id"></span></div>
        <div><strong>Topic:</strong> <span id="detail-topic"></span></div>
        <div><strong>Student Email:</strong> <span id="detail-student-email"></span></div>
        <div><strong>Teacher Email:</strong> <span id="detail-teacher-email"></span></div>
        <div><strong>Status:</strong> <span id="detail-status"></span></div>
        <div><strong>Created At:</strong> <span id="detail-created"></span></div>
        <div><strong>Updated At:</strong> <span id="detail-updated"></span></div>
        <div><strong>Scheduled Date:</strong> <span id="detail-scheduled"></span></div>
        <div><strong>Google Meet:</strong> <span id="detail-meet"></span></div>
      </div>

      <button class="button-delete-modal" onclick="deleteAppointmentFromModal()">Delete</button>
    </div>
  </div>


  <script>
    const baseURL = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/JS/ManageAppointments.js"></script>
</body>
</html>