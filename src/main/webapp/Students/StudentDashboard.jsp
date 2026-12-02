<%@ page session="false"  %>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/StudentDashboard.css">
</head>
<body>
	<% HttpSession session = request.getSession(false);
	if (session == null || session.getAttribute("User") == null) {
    	response.sendRedirect(request.getContextPath() + "/UniversalLogin.jsp");
    	return;   
	}
	%>
	<% String email = (String) session.getAttribute("User");%>
	<%@ include file="Navbar.jsp" %>
	 <!-- HERO / WELCOME SECTION -->
  <section class="hero">
    <div class="hero-content">
      <h1>Welcome, <span class="username">Student</span></h1>
      <h2>to <span class="brand">ConnectEd</span></h2>
      <p class="quote">"Empowering Minds, Shaping Futures."</p>
    </div>
  </section>

  <!-- BOOK APPOINTMENT SECTION -->
  <section class="appointment">
    <div class="appointment-content">
      <div class="appointment-image">
        <img src="${pageContext.request.contextPath}/assets/onlineEducation.png" alt="Education Image">
      </div>
      <div class="appointment-text">
        <h2>Book Your Appointment</h2>
        <p>"Education is the most powerful weapon which you can use to change the world."</p>
        <button onclick="document.location='${pageContext.request.contextPath}/Students/Teachers.jsp'" class="book-btn">Start Learning &nbsp;<i class="fa-solid fa-arrow-right"></i></button>
      </div>
    </div>
  </section>

  <!-- CLASS SUBJECTS & DOUBT REQUEST SECTION -->
  <section class="appointment" id="doubt-request" style="padding-top:10px;">
    <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));gap:24px;">
      <div style="background:#fff;padding:28px;border-radius:16px;border:1px solid #e2e8f0;box-shadow:0 6px 20px rgba(15,23,42,0.06);">
        <h2 style="color:#0f172a;margin-bottom:14px;">📚 Class Subjects</h2>
        <div id="studentSubjectsList" style="display:grid;gap:12px;">
          <p style="color:#64748b;">Loading class subjects...</p>
        </div>
      </div>

      <div style="background:#fff;padding:28px;border-radius:16px;border:1px solid #e2e8f0;box-shadow:0 6px 20px rgba(15,23,42,0.06);">
        <h2 style="color:#0f172a;margin-bottom:14px;">🙋 Request a Doubt Meeting</h2>
        <form action="${pageContext.request.contextPath}/Students/Message" method="post" style="display:flex;flex-direction:column;gap:12px;">
          <input type="hidden" name="student_Email" value="<%= email %>" />
          <div>
            <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Select Teacher</label>
            <select id="doubtTeacherSelect" name="email" required style="width:100%;padding:10px;border:1px solid #cbd5e1;border-radius:8px;background:#f8fafc;">
              <option value="">Loading teachers...</option>
            </select>
          </div>
          <div>
            <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Class Subject</label>
            <select id="doubtSubjectSelect" name="subjectName" style="width:100%;padding:10px;border:1px solid #cbd5e1;border-radius:8px;background:#f8fafc;">
              <option value="">General Doubt</option>
            </select>
          </div>
          <div>
            <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Preferred Date &amp; Time (Optional)</label>
            <input type="datetime-local" name="preferredDate" style="width:100%;padding:10px;border:1px solid #cbd5e1;border-radius:8px;background:#f8fafc;" />
          </div>
          <div>
            <label style="display:block;font-weight:600;color:#334155;margin-bottom:4px;">Doubt Topic / Question</label>
            <textarea name="topic" rows="3" placeholder="Describe your doubt..." required style="width:100%;padding:10px;border:1px solid #cbd5e1;border-radius:8px;background:#f8fafc;"></textarea>
          </div>
          <button type="submit" class="book-btn" style="width:100%;">Request Doubt Meeting</button>
        </form>
      </div>
    </div>
  </section>

  <!-- LEADERSHIP CARDS SECTION -->
  <section class="leaders">
    <h2>Our Academic Leaders</h2>
    <div class="card-container">
      <div class="card">
        <img src="${pageContext.request.contextPath}/assets/hod.png" alt="HOD">
        <h3>Dr. A. Sharma</h3>
        <p class="designation">Head of Department</p>
        <p class="bio">A passionate educator guiding innovation and excellence in technology-driven learning for over two decades.</p>
      </div>

      <div class="card">
        <img src="${pageContext.request.contextPath}/assets/manager.png" alt="Manager">
        <h3>Mr. R. Singh</h3>
        <p class="designation">Department Manager</p>
        <p class="bio">Dedicated to academic growth and management with a strong belief in empowering education for all students.</p>
      </div>

      <div class="card">
        <img src="${pageContext.request.contextPath}/assets/faculty.png" alt="Faculty Head">
        <h3>Ms. K. Mehta</h3>
        <p class="designation">Faculty Head</p>
        <p class="bio">Leads with compassion, ensuring quality teaching methods and inspiring students to reach their highest potential.</p>
      </div>

      <div class="card">
        <img src="${pageContext.request.contextPath}/assets/minister.png" alt="Education Minister">
        <h3>Dr. P. Iyer</h3>
        <p class="designation">Education Minister</p>
        <p class="bio">Visionary policymaker shaping modern education systems focused on creativity, technology, and inclusivity worldwide.</p>
      </div>
    </div>
  </section>

  <!-- EDUCATION FACTS SECTION -->
  <section class="facts">
    <h2>Interesting Facts About Education</h2>
    <div class="facts-container">
      <div class="fact">💡 Finland has no standardized tests yet ranks among the best education systems globally.</div>
      <div class="fact">📚 An average student reads over 54 books during a 3-year degree program.</div>
      <div class="fact">🎓 AI tools are transforming personalized learning experiences across universities.</div>
      <div class="fact">🌍 Education doubles life opportunities and improves global understanding.</div>
    </div>
  </section>

<%@ include file="Footer.html"%>
	<script src="https://cdn.jsdelivr.net/npm/sweetalert2@11"></script>
<script>
document.addEventListener('DOMContentLoaded', function() {
    const urlParams = new URLSearchParams(window.location.search);
    const status = urlParams.get('status');

    if (status === 'success') {
        Swal.fire({
            icon: 'success',
            title: 'Appointment Request Sent! ✅',
            html: 'Your message has been successfully sent to the teacher. Please wait for the teacher\'s response.',
            confirmButtonText: 'OK'
        });
        
        // OPTIONAL BUT RECOMMENDED: Clean the URL so the alert doesn't show on refresh
        if (history.replaceState) {
            const cleanUrl = window.location.pathname;
            history.replaceState(null, null, cleanUrl);
        }
        
    } else if (status === 'failure') {
        Swal.fire({
            icon: 'error',
            title: 'Request Failed 🙁',
            text: 'We could not send your appointment request. Please try again later or contact support.',
            confirmButtonText: 'Dismiss'
        });
        
        if (history.replaceState) {
            const cleanUrl = window.location.pathname;
            history.replaceState(null, null, cleanUrl);
        }
    }

    loadStudentSubjectsAndTeachers();
});

async function loadStudentSubjectsAndTeachers() {
    const ctx = "${pageContext.request.contextPath}";
    try {
        const subRes = await fetch(ctx + '/api/subjects', { credentials: 'same-origin' });
        if (subRes.ok) {
            const subs = await subRes.json();
            const listEl = document.getElementById('studentSubjectsList');
            const selEl = document.getElementById('doubtSubjectSelect');
            if (listEl) {
                listEl.innerHTML = subs.length
                    ? subs.map(s => '<div style="padding:12px;border:1px solid #e2e8f0;border-radius:10px;background:#f8fafc;">' +
                        '<strong style="color:#4f46e5;">' + s.code + ' - ' + s.name + '</strong>' +
                        '<div style="font-size:0.86rem;color:#475569;margin-top:4px;">Dept: ' + (s.department || 'ALL') + ' | Teacher: ' + (s.teacherName || s.teacherEmail) + '</div>' +
                        '</div>').join('')
                    : '<p style="color:#64748b;">No class subjects available.</p>';
            }
            if (selEl) {
                selEl.innerHTML = '<option value="">General Doubt</option>' +
                    subs.map(s => '<option value="' + s.code + ' - ' + s.name + '">' + s.code + ' - ' + s.name + '</option>').join('');
            }
        }
        const dashRes = await fetch(ctx + '/StudentDashboardApi', { credentials: 'same-origin' });
        if (dashRes.ok) {
            const dash = await dashRes.json();
            const tSel = document.getElementById('doubtTeacherSelect');
            if (tSel && dash.teacher) {
                tSel.innerHTML = dash.teacher.map(t =>
                    '<option value="' + t.email + '">' + t.name + ' (' + (t.subject || 'Faculty') + ')</option>'
                ).join('');
            }
        }
    } catch (_) {}
}
</script>
</body>
</html>