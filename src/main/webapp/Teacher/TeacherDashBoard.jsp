<%@page import="com.connected.model.Teacher"%>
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
</script>

<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeachersDashboard.css">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" integrity="sha512-Evv84Mr4kqVGRNSgIGL/F/aIDqQb7xQ2vcrdIwxfjThSH8CSR7PBEakCr51Ck+w+/U6swU2Im1vVX0SVk9ABhg==" crossorigin="anonymous" referrerpolicy="no-referrer" />
</head>
<body>
<%-- 	<%
		response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		HttpSession session = request.getSession(false);
		Teacher teacher = (Teacher) session.getAttribute("User");
		String email = teacher != null ? teacher.getEmail() : null;
		String name = teacher != null ? teacher.getName() : null;
		if (teacher == null) {
			request.setAttribute("msg", "Log into Your Account");
			RequestDispatcher rd = request.getRequestDispatcher("UniversalLogin.jsp");
			rd.forward(request, response);
			return;
		}
	%>--%>
	<%@ include file="Navbar.jsp" %>
<!-- ✅ NAVBAR -->
 

  <!-- ✅ HERO / HEADER SECTION -->
  <header class="hero">
    <div class="hero-overlay">
      <h1>Teacher Appointment Management</h1>
      <p>Manage all your scheduled and pending student meetings efficiently</p>
    </div>
  </header>

  <!-- ✅ MAIN CONTAINER -->
  <main class="appointments-container">

    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:10px;padding:14px 18px;background:#fff;color:#1f2937;border-radius:10px;box-shadow:0 2px 8px rgba(0,0,0,0.08);">
      <div>
        <strong id="googleConnLabel" style="color:#1f2937;">Google Meet &amp; Calendar Status: Checking...</strong>
      </div>
      <div style="display:flex;gap:10px;flex-wrap:wrap;">
        <a id="connectGoogleBtn" href="${pageContext.request.contextPath}/connect-google"
           style="display:none;background:#4285F4;color:#fff;padding:8px 14px;border-radius:6px;text-decoration:none;font-weight:600;">
          Connect Google Account
        </a>
        <a href="${pageContext.request.contextPath}/Teacher/CreateMeeting.jsp"
           style="background:#4b0082;color:#fff;padding:8px 14px;border-radius:6px;text-decoration:none;font-weight:600;">
          Open Full Meet Creator
        </a>
      </div>
    </div>

    <!-- CREATE GOOGLE MEET SECTION -->
    <section class="appointment-section">
      <h2>📹 Schedule Class or Doubt Google Meet</h2>
      <form id="quickMeetForm" onsubmit="createDirectMeet(event)" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:14px;align-items:end;">
        <div>
          <label for="qmType" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Meeting Type</label>
          <select id="qmType" style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;background:#fff;">
            <option value="CLASS">Class Meeting (Emails All Dept Students)</option>
            <option value="DOUBT">1-on-1 Doubt Session</option>
          </select>
        </div>
        <div>
          <label for="qmSubject" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Class Subject</label>
          <select id="qmSubject" style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;background:#fff;">
            <option value="">General / All Subjects</option>
          </select>
        </div>
        <div>
          <label for="qmDept" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Target Class / Dept</label>
          <select id="qmDept" style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;background:#fff;">
            <option value="ALL">All Approved Students</option>
            <option value="CSE">CSE</option>
            <option value="ECE">ECE</option>
            <option value="IT">IT</option>
          </select>
        </div>
        <div>
          <label for="qmTitle" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Meeting Title</label>
          <input type="text" id="qmTitle" placeholder="e.g. Trees &amp; Graphs Lecture" required style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <label for="qmStudent" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Specific Student Email (Optional)</label>
          <input type="email" id="qmStudent" placeholder="e.g. aarav@connected.edu" style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <label for="qmStart" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Start Date &amp; Time</label>
          <input type="datetime-local" id="qmStart" required style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <label for="qmEnd" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">End Date &amp; Time</label>
          <input type="datetime-local" id="qmEnd" required style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div style="grid-column:1 / -1;">
          <label for="qmDesc" style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Description / Agenda</label>
          <input type="text" id="qmDesc" value="Live ConnectEd Google Meet session" style="width:100%;padding:9px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <button type="submit" class="confirm-btn" style="font-weight:700;padding:10px 18px;">Create Meet &amp; Email Members</button>
        </div>
      </form>
      <div id="qmResult" style="display:none;margin-top:14px;padding:12px;border-radius:8px;background:#eef2ff;color:#1e293b;border:1px solid #c7d2fe;"></div>
    </section>

    <!-- CLASS SUBJECTS SECTION -->
    <section class="appointment-section">
      <h2>📚 Class Subjects</h2>
      <form onsubmit="addClassSubject(event)" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(160px,1fr));gap:10px;margin-bottom:18px;align-items:end;">
        <div>
          <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Code</label>
          <input type="text" id="subCode" placeholder="e.g. CS402" required style="width:100%;padding:8px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Subject Name</label>
          <input type="text" id="subName" placeholder="e.g. Cloud Computing" required style="width:100%;padding:8px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Department</label>
          <select id="subDept" style="width:100%;padding:8px 10px;border:1px solid #cbd5e1;border-radius:8px;background:#fff;">
            <option value="CSE">CSE</option>
            <option value="ECE">ECE</option>
            <option value="IT">IT</option>
            <option value="ALL">ALL</option>
          </select>
        </div>
        <div>
          <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Course</label>
          <input type="text" id="subCourse" value="B.Tech" style="width:100%;padding:8px 10px;border:1px solid #cbd5e1;border-radius:8px;" />
        </div>
        <div>
          <button type="submit" class="schedule-btn">+ Add Subject</button>
        </div>
      </form>
      <table>
        <thead>
          <tr><th>Code</th><th>Subject Name</th><th>Department</th><th>Teacher</th><th>Action</th></tr>
        </thead>
        <tbody id="subjectsBody">
          <tr><td colspan="5">Loading subjects...</td></tr>
        </tbody>
      </table>
    </section>

    <!-- SCHEDULED SECTION -->
    <!-- ✅ Scheduled Appointments -->
<section class="appointment-section scheduled">
  <h2>📅 Scheduled Appointments</h2>
  <table>
    <thead>
      <tr>
        <th>Student</th>
        <th>Topic</th>
        <th>Scheduled Date</th>
        <th>Status</th>
        <th>Google Meet</th>
        <th>Attendance</th>
      </tr>
    </thead>
    <tbody id="scheduledBody">
      <!-- JS will insert rows here -->
    </tbody>
  </table>
</section>

  <div class="borderLine"></div>
    <!-- PENDING SECTION -->
    <!-- ✅ Pending Appointments -->
<section class="appointment-section pending">
  <h2>⏳ Pending Appointment Requests</h2>
  <table>
    <thead>
      <tr>
        <th>Student</th>
        <th>Topic</th>
        <th>Preferred Date</th>
        <th>Action</th>
      </tr>
    </thead>
    <tbody id="pendingBody">
      <!-- JS will insert rows here -->
    </tbody>
  </table>
</section>

  </main>

  <!-- ✅ POPUP MODAL -->
  <div id="scheduleModal" class="modal-overlay" onclick="closeModal(event)">
    <div class="modal-card">
      <h3 id="studentName">Schedule Appointment</h3>
      <label for="date">Select Date:</label>
      <input type="date" id="date" required>
      <label for="time">Select Time:</label>
      <input type="time" id="time" required>
      <button class="confirm-btn" onclick="confirmSchedule()">Confirm Schedule</button>
    </div>
  </div>

<%@ include file="Footer.html" %>
<script > 
	function logout(){
		if(confirm("Logout now ?")){
			window.location.href = "${pageContext.request.contextPath}/Logout";
		}
	}
</script>
<script src="${pageContext.request.contextPath}/JS/TeacherDashboard.js"></script>
</body>
</html>