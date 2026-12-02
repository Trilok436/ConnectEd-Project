<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Manage Teachers</title>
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
        <h1>Manage Teachers</h1>
        <div class="profile-icon">👤</div>
      </header>

      <!-- All Teachers Table -->
      <section class="tables">
        <div class="table-container full-width-table">
          <h2>All Registered Teachers</h2>
          <table>
            <thead>
              <tr>
                <th>ID</th><th>Name</th><th>Email</th><th>Subject</th><th>Salary</th><th>Action</th>
              </tr>
            </thead>
            <tbody id="all-teachers-tbody">
              <tr><td colspan="6">Loading teachers data...</td></tr>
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

  <!-- Teacher Detail Modal -->
  <div id="teacher-detail-modal" class="modal-overlay" style="display:none;">
    <div class="modal-card">
      <span class="modal-close" onclick="closeTeacherDetailModal()">&times;</span>
      <!-- Small profile photo section -->
      <div class="modal-photo">
        <img id="detail-photo" alt="Teacher Photo">
      </div>
      <h3 class="modal-title">Teacher Details: <span id="detail-name"></span></h3>
      <div class="modal-content-grid">
        <div><strong>ID:</strong> <span id="detail-id"></span></div>
        <div><strong>Email:</strong> <span id="detail-email"></span></div>
        <div><strong>Contact:</strong> <span id="detail-contact"></span></div>
        <div><strong>Subject:</strong> <span id="detail-subject"></span></div>
        <div><strong>Degree:</strong> <span id="detail-degree"></span></div>
        <div><strong>Joining Date:</strong> <span id="detail-joining"></span></div>
      </div>
      <button class="button-delete-modal" onclick="deleteTeacherFromModal()">Delete Teacher</button>
    </div>
  </div>

  <script>
    const baseURL = "${pageContext.request.contextPath}";
  </script>
  <script src="${pageContext.request.contextPath}/JS/ManageTeachers.js"></script>
</body>
</html>