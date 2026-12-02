<%@page import="com.connected.model.Teacher"%>
<%@ page session="false" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Create Google Meet - ConnectEd</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeachersDashboard.css">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css" crossorigin="anonymous" referrerpolicy="no-referrer" />
<style>
  .meet-form-card { max-width: 680px; margin: 30px auto; background: #fff; color: #1f2937; padding: 28px; border-radius: 10px; box-shadow: 0 4px 14px rgba(0,0,0,0.1); }
  .meet-form-card h2 { color: #1976d2; margin-bottom: 16px; }
  .meet-field { margin-bottom: 16px; }
  .meet-field label { display: block; font-weight: 600; margin-bottom: 6px; color: #333; }
  .meet-field input, .meet-field textarea, .meet-field select { width: 100%; padding: 10px 12px; border: 1px solid #ccc; border-radius: 6px; font-size: 14px; box-sizing: border-box; color: #1f2937; background: #fff; }
  .meet-btn-primary { background: #1976d2; color: #fff; border: none; padding: 12px 18px; border-radius: 6px; font-size: 15px; font-weight: 600; cursor: pointer; width: 100%; }
  .meet-btn-primary:hover { background: #1565c0; }
  .google-banner { max-width: 680px; margin: 20px auto 0; padding: 14px 18px; border-radius: 8px; display: flex; justify-content: space-between; align-items: center; gap: 12px; color: #1f2937; }
  .google-banner.ok { background: #e8f5e9; color: #1b5e20; border: 1px solid #a5d6a7; }
  .google-banner.warn { background: #fff8e1; color: #795548; border: 1px solid #ffe082; }
  .result-box { max-width: 680px; margin: 20px auto; padding: 18px; border-radius: 8px; background: #e3f2fd; color: #1f2937; border: 1px solid #90caf9; display: none; }
</style>
</head>
<body>
<%@ include file="Navbar.jsp" %>

<header class="hero">
  <div class="hero-overlay">
    <h1>Create a Google Meet</h1>
    <p>Generate a Meet v2 space, Google Calendar invite, and Pub/Sub attendance subscription</p>
  </div>
</header>

<div id="googleStatusBanner" class="google-banner warn">
  <span id="googleStatusText">Checking Google OAuth 2.0 status...</span>
  <a id="connectGoogleLink" href="${pageContext.request.contextPath}/connect-google"
     style="background:#4285F4;color:#fff;padding:8px 14px;border-radius:6px;text-decoration:none;font-weight:600;display:none;">
    Connect Google Account
  </a>
</div>

<div class="meet-form-card">
  <h2>New Google Meet Session</h2>
  <form id="createMeetingForm" onsubmit="submitCreateMeeting(event)">
    <div class="meet-field">
      <label for="title">Meeting Title</label>
      <input type="text" id="title" name="title" value="ConnectEd Live Doubt Session" required />
    </div>

    <div class="meet-field">
      <label for="description">Meeting Description</label>
      <textarea id="description" name="description" rows="3">Discussing course topics, doubts, and action items.</textarea>
    </div>

    <div class="meet-field">
      <label for="studentEmail">Student Email (Optional - invites student on Google Calendar)</label>
      <input type="email" id="studentEmail" name="studentEmail" placeholder="e.g. aarav@connected.edu" />
    </div>

    <div class="meet-field">
      <label for="startDateTime">Start Date &amp; Time</label>
      <input type="datetime-local" id="startDateTime" name="startDateTime" required />
    </div>

    <div class="meet-field">
      <label for="endDateTime">End Date &amp; Time</label>
      <input type="datetime-local" id="endDateTime" name="endDateTime" required />
    </div>

    <input type="hidden" id="timeZone" name="timeZone" value="Asia/Kolkata" />
    <button type="submit" class="meet-btn-primary">Create Google Meet &amp; Calendar Event</button>
  </form>
</div>

<div id="meetingResultBox" class="result-box"></div>

<%@ include file="Footer.html" %>

<script>
const ctxPath = "${pageContext.request.contextPath}";

window.addEventListener('DOMContentLoaded', async () => {
  const now = new Date();
  const later = new Date(now.getTime() + 45 * 60000);
  const fmt = (d) => {
    const p = (n) => String(n).padStart(2, '0');
    return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate()) + 'T' + p(d.getHours()) + ':' + p(d.getMinutes());
  };
  document.getElementById('startDateTime').value = fmt(now);
  document.getElementById('endDateTime').value = fmt(later);

  try {
    const res = await fetch(ctxPath + '/api/auth/me', { credentials: 'same-origin' });
    if (res.ok) {
      const me = await res.json();
      const banner = document.getElementById('googleStatusBanner');
      const text = document.getElementById('googleStatusText');
      const link = document.getElementById('connectGoogleLink');
      if (me.googleConnected) {
        banner.className = 'google-banner ok';
        text.textContent = 'Google OAuth 2.0 Connected — Meet, Calendar & Pub/Sub ready.';
        link.style.display = 'none';
      } else {
        banner.className = 'google-banner warn';
        text.textContent = 'Google account not linked yet. Connect Google before creating a Meet.';
        link.style.display = 'inline-block';
      }
    }
  } catch (_) {}
});

async function submitCreateMeeting(e) {
  e.preventDefault();
  const startVal = document.getElementById('startDateTime').value;
  const endVal = document.getElementById('endDateTime').value;

  const formData = new URLSearchParams();
  formData.append('title', document.getElementById('title').value);
  formData.append('description', document.getElementById('description').value);
  formData.append('studentEmail', document.getElementById('studentEmail').value);
  formData.append('startDateTime', new Date(startVal).toISOString());
  formData.append('endDateTime', new Date(endVal).toISOString());
  formData.append('timeZone', document.getElementById('timeZone').value);

  const res = await fetch(ctxPath + '/create-meeting', {
    method: 'POST',
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: formData.toString()
  });

  const data = await res.json();
  const box = document.getElementById('meetingResultBox');
  box.style.display = 'block';

  if (data.success) {
    box.innerHTML =
      '<h3 style="color:#1b5e20;margin-top:0;">Meeting Created Successfully</h3>' +
      '<p><strong>Title:</strong> ' + (data.title || '') + '</p>' +
      '<p><strong>Google Meet URL:</strong> <a href="' + data.meetLink + '" target="_blank">' + data.meetLink + '</a></p>' +
      '<p><strong>Meeting Code:</strong> ' + (data.meetingCode || 'N/A') + '</p>' +
      '<p><strong>Space Name:</strong> ' + (data.meetSpaceName || 'N/A') + '</p>' +
      '<p><strong>Pub/Sub Subscription:</strong> ' + (data.workspaceSubscriptionName ? data.workspaceSubscriptionName : ('<span style="color:#b45309;">Not active: ' + (data.workspaceSubscriptionError || 'Unknown error') + '</span>')) + '</p>' +
      '<p><a href="' + ctxPath + '/Teacher/TeacherDashBoard.jsp" style="font-weight:600;color:#1976d2;">&larr; Back to Teacher Dashboard</a></p>';
  } else {
    let connectHtml = '';
    if (data.needsGoogleAuth) {
      connectHtml = '<p><a href="' + ctxPath + '/connect-google" style="background:#4285F4;color:#fff;padding:8px 14px;border-radius:6px;text-decoration:none;font-weight:600;">Connect Google Account</a></p>';
    }
    box.innerHTML =
      '<h3 style="color:#b71c1c;margin-top:0;">Could Not Create Meeting</h3>' +
      '<p>' + (data.message || 'Unknown error') + '</p>' +
      connectHtml;
  }
}

function logout() {
  if (confirm("Logout now ?")) {
    window.location.href = "${pageContext.request.contextPath}/Logout";
  }
}
</script>
</body>
</html>
