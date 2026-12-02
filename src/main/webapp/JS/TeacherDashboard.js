// ✅ Load appointments on page load
document.addEventListener("DOMContentLoaded", () => {
  initQuickMeetDefaults();
  checkGoogleStatus();
  loadSubjects();
  loadAppointments();
});

async function loadSubjects() {
  const select = document.getElementById("qmSubject");
  const tbody = document.getElementById("subjectsBody");
  try {
    const res = await fetch(`${baseURL}/api/subjects`, { credentials: 'same-origin' });
    if (!res.ok) return;
    const subjects = await res.json();
    if (select) {
      select.innerHTML = `<option value="">General / All Subjects</option>` +
        subjects.map(s => `<option value="${s.code} - ${s.name}">${s.code} - ${s.name} (${s.department || 'ALL'})</option>`).join('');
    }
    if (tbody) {
      tbody.innerHTML = subjects.length
        ? subjects.map(s => `
            <tr>
              <td><strong>${s.code}</strong></td>
              <td>${s.name}</td>
              <td>${s.department || 'ALL'}</td>
              <td>${s.teacherName || s.teacherEmail}</td>
              <td><button class="schedule-btn" style="background:#ef4444;" onclick="deleteSubject(${s.id})">Delete</button></td>
            </tr>`).join('')
        : `<tr><td colspan="5">No class subjects added yet.</td></tr>`;
    }
  } catch (_) {}
}

async function addClassSubject(e) {
  e.preventDefault();
  const payload = {
    code: document.getElementById("subCode").value,
    name: document.getElementById("subName").value,
    department: document.getElementById("subDept").value,
    course: document.getElementById("subCourse").value
  };
  const res = await fetch(`${baseURL}/api/subjects`, {
    method: "POST",
    credentials: 'same-origin',
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  if (res.ok) {
    document.getElementById("subCode").value = "";
    document.getElementById("subName").value = "";
    loadSubjects();
  } else {
    alert("Could not add class subject.");
  }
}

async function deleteSubject(id) {
  const res = await fetch(`${baseURL}/api/subjects/${id}`, { method: "DELETE", credentials: 'same-origin' });
  if (res.ok) loadSubjects();
}

function initQuickMeetDefaults() {
  const startEl = document.getElementById("qmStart");
  const endEl = document.getElementById("qmEnd");
  if (!startEl || !endEl) return;
  const now = new Date();
  const later = new Date(now.getTime() + 45 * 60000);
  const fmt = (d) => {
    const p = (n) => String(n).padStart(2, '0');
    return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}`;
  };
  startEl.value = fmt(now);
  endEl.value = fmt(later);
}

async function createDirectMeet(e) {
  e.preventDefault();
  const resultBox = document.getElementById("qmResult");
  const formData = new URLSearchParams();
  formData.append("title", document.getElementById("qmTitle").value);
  formData.append("meetingType", document.getElementById("qmType") ? document.getElementById("qmType").value : "CLASS");
  formData.append("subjectName", document.getElementById("qmSubject") ? document.getElementById("qmSubject").value : "");
  formData.append("department", document.getElementById("qmDept") ? document.getElementById("qmDept").value : "ALL");
  formData.append("description", document.getElementById("qmDesc").value);
  formData.append("studentEmail", document.getElementById("qmStudent").value);
  formData.append("startDateTime", new Date(document.getElementById("qmStart").value).toISOString());
  formData.append("endDateTime", new Date(document.getElementById("qmEnd").value).toISOString());
  formData.append("timeZone", "Asia/Kolkata");

  resultBox.style.display = "block";
  resultBox.innerHTML = "Creating Google Meet &amp; Calendar event...";

  try {
    const res = await fetch(`${baseURL}/create-meeting`, {
      method: "POST",
      credentials: "same-origin",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: formData.toString()
    });
    const data = await res.json();
    if (data.success) {
      const subMsg = data.workspaceSubscriptionName
        ? ` | Pub/Sub: <strong>Active</strong>`
        : ` | <span style="color:#b45309;">Pub/Sub warning: ${data.workspaceSubscriptionError || "Subscription not created"}</span>`;
      resultBox.innerHTML =
        `<strong>Meeting Created!</strong> ` +
        `Meet URL: ${data.meetLink ? `<a href="${data.meetLink}" target="_blank" style="color:#4f46e5;font-weight:bold;">${data.meetLink}</a>` : 'Pending Google Connect'} ` +
        `| Notified: <strong>${data.notifiedCount || 0} members</strong>` +
        ` | Code: <strong>${data.meetingCode || "N/A"}</strong>` + subMsg;
      loadAppointments();
    } else {
      resultBox.innerHTML =
        `<span style="color:#b91c1c;font-weight:600;">${data.message || "Failed to create meeting."}</span>` +
        (data.needsGoogleAuth ? ` <a href="${baseURL}/connect-google" style="color:#1976d2;font-weight:bold;">Connect Google Account</a>` : "");
    }
  } catch (err) {
    resultBox.innerHTML = `<span style="color:#b91c1c;">Network error creating meeting.</span>`;
  }
}

async function checkGoogleStatus() {
  const label = document.getElementById("googleConnLabel");
  const btn = document.getElementById("connectGoogleBtn");
  if (!label) return;
  try {
    const res = await fetch(`${baseURL}/api/auth/me`, { credentials: 'same-origin' });
    if (!res.ok) return;
    const me = await res.json();
    if (me.googleConnected) {
      label.textContent = "Google Meet & Calendar: Connected (" + me.email + ")";
      label.style.color = "#1b5e20";
      if (btn) btn.style.display = "none";
    } else {
      label.textContent = "Google Meet & Calendar: Not Connected (connect Google to auto-create Meet links)";
      label.style.color = "#b45309";
      if (btn) btn.style.display = "inline-block";
    }
  } catch (_) {}
}
let currentStudent = "";
let currentAppointmentId = "";
let currentTopic = "";

function formatDateTime(timestamp) {
    if (!timestamp) return 'N/A';
    try {
        const date = new Date(timestamp);
        return date.toLocaleString('en-IN', {
            weekday: 'short',
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
            hour12: true
        });
    } catch (e) {
        console.error("Invalid timestamp:", timestamp);
        return 'Invalid date';
    }
}
function getDefaultPreferredDate() {
 	const date = new Date();
  	date.setDate(date.getDate() + 1);
  	date.setHours(12, 0, 0, 0);
  	return date;
}
async function loadAppointments() {
	const res = await fetch(`${baseURL}/TeacherAppointment`);
	const data = await res.json();
	console.log(data);
	const scheduledBody = document.getElementById("scheduledBody");
	const pendingBody = document.getElementById("pendingBody");
	
	scheduledBody.innerHTML = "";
	pendingBody.innerHTML = "";
	
	data.forEach(app =>{
		const st = (app.status || "").toLowerCase();
		if(st === "scheduled" || st === "completed" || st === "cancelled")	{
			scheduledBody.innerHTML += `
			<tr>
				<td>${app.st_Email}</td>
		        <td>${app.topic}</td>
				<td>${formatDateTime(app.scheduledDate)}</td>
			    <td><span class="tag scheduled">${app.status}</span></td>
			    <td>${app.meetLink ? `<a href="${app.meetLink}" target="_blank" style="color:#1976d2;font-weight:bold;">Join Meet</a>` : 'N/A'}</td>
			    <td>
			        <button class="schedule-btn" onclick="viewAttendance(${app.aptmnt_Id})">Logs</button>
			        <button class="schedule-btn" onclick="syncAttendance(${app.aptmnt_Id})">Sync</button>
			        <button class="schedule-btn" onclick="viewRecordings(${app.aptmnt_Id})">Recordings</button>
			    </td>
			</tr>`;
		}else{
			pendingBody.innerHTML += `
			<tr id="row-${app.aptmnt_Id}">
			     <td>${app.st_Email}</td>
			     <td>${app.topic}</td>
				 <td><input type="datetime-local" id="date-${app.aptmnt_Id}" value="${formatDateTime(getDefaultPreferredDate())}" class="date-input"></td>
			     <td><button class="schedule-btn" onclick="openScheduleModal(${app.aptmnt_Id}, '${app.st_Email}', '${app.topic}')">Schedule</button></td>
			 </tr>
			`;
		}
	})
}



function openScheduleModal(id, student, topic) {
	currentStudent = student;
	currentAppointmentId = id;
	currentTopic = topic;

  	document.getElementById("studentName").innerText = `Schedule Appointment for ${student}`;
	document.getElementById("date").value = "";
	document.getElementById("time").value = "";
 	document.getElementById("scheduleModal").style.display = "flex";
}

function closeModal(e) {
  if (e.target.id === "scheduleModal"  || e.target.classList.contains("close-btn")) {
    document.getElementById("scheduleModal").style.display = "none";
  }
}



async function confirmSchedule() {
  const date = document.getElementById("date").value;
  const time = document.getElementById("time").value;

  if (!date || !time) {
    alert("⚠ Please select both date and time.");
    return;
  }

  // Combine date + time
  const scheduledDateTime = new Date(`${date}T${time}:00`);

  // Send to backend (optional — only if backend supports it)
  const res = await fetch(`${baseURL}/ScheduleAppointment?Aptmnt_Id=${currentAppointmentId}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      aptmnt_Id: currentAppointmentId,
      scheduledDate: scheduledDateTime.toISOString()
    })
  });

  const data = await res.json();

  if (data.success) {
    // Remove from pending
    document.getElementById(`row-${currentAppointmentId}`).remove();

    // Add to scheduled table
    const scheduledBody = document.getElementById("scheduledBody");
    scheduledBody.innerHTML += `
      <tr>
        <td>${currentStudent}</td>
        <td>${currentTopic}</td>
        <td>${formatDateTime(scheduledDateTime)}</td>
        <td><span class="tag scheduled">Scheduled</span></td>
        <td>${data.meetLink ? `<a href="${data.meetLink}" target="_blank" style="color:#1976d2;font-weight:bold;">Join Meet</a>` : 'N/A'}</td>
        <td>
          <button class="schedule-btn" onclick="viewAttendance(${currentAppointmentId})">Logs</button>
          <button class="schedule-btn" onclick="syncAttendance(${currentAppointmentId})">Sync</button>
          <button class="schedule-btn" onclick="viewRecordings(${currentAppointmentId})">Recordings</button>
        </td>
      </tr>`;

    document.getElementById("scheduleModal").style.display = "none";
  } else {
    alert("❌ Error scheduling appointment!");
  }
}

async function viewAttendance(apptId) {
  try {
    const res = await fetch(`${baseURL}/api/meetings/${apptId}/attendance`, { credentials: 'same-origin' });
    const logs = await res.json();
    if (!logs || logs.length === 0) {
      alert("No Pub/Sub Meet attendance events recorded yet for appointment #" + apptId);
      return;
    }
    const summary = logs.map(l => `${l.participantName || l.participantEmail || 'Participant'} - ${l.eventType} (${l.joinTime || l.eventTimestamp || ''})`).join('\n');
    alert("Meet Attendance:\n" + summary);
  } catch (e) {
    alert("Could not load attendance logs.");
  }
}

async function syncAttendance(apptId) {
  try {
    const res = await fetch(`${baseURL}/api/meetings/${apptId}/sync`, { method: 'POST', credentials: 'same-origin' });
    const data = await res.json();
    if (res.ok) {
      alert(`Synced ${data.syncedCount || 0} Meet participant records!`);
      viewAttendance(apptId);
    } else {
      alert(data.error || "Sync failed.");
    }
  } catch (e) {
    alert("Could not sync Meet participants.");
  }
}

async function viewRecordings(apptId) {
  try {
    const res = await fetch(`${baseURL}/api/meetings/${apptId}/recordings`, { credentials: 'same-origin' });
    const data = await res.json();
    if (!res.ok) {
      alert(data.error || "Could not fetch Drive recordings.");
      return;
    }
    if (!data || data.length === 0) {
      alert("No MP4 recordings found in Google Drive for appointment #" + apptId);
      return;
    }
    const list = data.map(f => `${f.name}: ${f.webViewLink}`).join('\n');
    alert("Google Drive Recordings:\n" + list);
  } catch (e) {
    alert("Could not load recordings.");
  }
}



