<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/AdminDashboard.css">
</head>
<body>
	 <div class="dashboard">
    <!-- Sidebar -->
    <aside class="sidebar">
      <h2>Admin</h2>
      <nav>
        <a href="${pageContext.request.contextPath}/Admin/Dashboard.jsp" class="active">📊 Dashboard</a>
        <a href="${pageContext.request.contextPath}/Admin/ManageTeachers.jsp">👩‍🏫 Manage Teachers</a>
        <a href="${pageContext.request.contextPath}/Admin/TotalStudents.jsp">🎓 Manage Students</a>
        <a href="${pageContext.request.contextPath}/Admin/ManageAppointments.jsp" >📅 Appointments</a>
        <a href="${pageContext.request.contextPath}/Teacher/CreateMeeting.jsp">📹 Create Google Meet</a>
        <a href="${pageContext.request.contextPath}/Admin/addTeacher.jsp">⚙ Add Teacher</a>
      </nav>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <header>
        <h1>Admin Dashboard</h1>
        <div class="profile-icon">👤</div>
      </header>

      <!-- Stats Cards -->
      <section class="stats">
        <div class="card" onClick="navigateToManager('students')" >
          <h3>Total Students</h3>
          <p id="total-students-count">--</p>
        </div>
        <div class="card" onClick="navigateToManager('teachers')">
          <h3>Total Teachers</h3>
          <p id="total-teachers-count">--</p>
        </div>
        <div class="card" onClick="navigateToManager('appointments')">
          <h3>Total Appointments</h3>
          <p id="total-appointments-count">--</p>
        </div>
      </section>

      <!-- Pending Registrations -->
      <section class="tables">
        <div class="table-container">
          <h2>Pending Student Registrations</h2>
          <table>
            <thead>
        <tr><th>Name</th><th>Email</th><th>Action</th></tr>
    </thead>
    <!-- The content will be inserted here by JavaScript -->
    <tbody id="pending-students-tbody">
        <tr><td colspan="3">Loading...</td></tr>
    </tbody>
          </table>
          <div class="see-more-container" id="pending-students-see-more-button" style="display: none;">
                <button id="see-more-students-btn" class="see-more-btn">
                    See All Pending Students...
                </button>
          </div>
        </div>

        <!-- Manage Teachers -->
        <div class="table-container">
          <h2>Manage Teachers</h2>
          <table>
            <thead>
        		<tr><th>Name</th><th>Email</th><th>Action</th></tr>
    		</thead>
    		<!-- The content will be inserted here by JavaScript -->
    		<tbody id="manage-teachers-tbody">
     		    <tr><td colspan="3">Loading...</td></tr>
    		</tbody>
          </table>
          <div class="see-more-container" id="manage-teachers-see-more" style="display: none;">
                <button id="see-more-teachers-btn" class="see-more-btn">
                    See All Teachers...
                </button>
          </div>
        </div>
      </section>

      <section class="tables" style="margin-top:24px;">
        <div class="table-container full-width-table">
          <h2>📚 Class Subjects</h2>
          <table>
            <thead>
              <tr><th>Code</th><th>Subject Name</th><th>Department</th><th>Teacher</th></tr>
            </thead>
            <tbody id="admin-subjects-tbody">
              <tr><td colspan="4">Loading class subjects...</td></tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
  <div id="feedback-modal">
      <p id="modal-message"></p>
      <button onclick="document.getElementById('feedback-modal').style.display='none';">OK</button>
  </div>
  <script>
  const baseURL = "${pageContext.request.contextPath}";
</script>
  
<script src="${pageContext.request.contextPath}/JS/AdminDashBoard.js"></script>
</body>
</html>