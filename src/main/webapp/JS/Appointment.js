document.addEventListener('DOMContentLoaded', () => {
    // The fetch logic is triggered only after the DOM is ready
    fetchAppointments();
});

async function fetchAppointments() {
    const tbody = document.getElementById('appointments-tbody');
    
    // Use the global variable defined in the JSP
    if (studentEmail === 'null' || studentEmail === 'null') {
        tbody.innerHTML = '<tr><td colspan="4">Please log in to view your appointments.</td></tr>';
        return;
    }

    try {
        // Assume you create a Servlet mapped to /api/StudentAppointments
        // The studentEmail is passed as a URL query parameter
        const response = await fetch(`${baseURL}/AppointmentApi`); 
        
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        
        // Assuming your Servlet returns a JSON array of appointments
        const appointments = await response.json();
        
        if (!appointments || appointments.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4">You have no pending appointments.</td></tr>';
            return;
        }

        // Render the data into the table
        tbody.innerHTML = appointments.map(app => {
            const isClass = (app.meetingType || '').toUpperCase() === 'CLASS';
            const typeBadge = isClass
                ? '<span style="background:#eef2ff;color:#4f46e5;padding:3px 9px;border-radius:999px;font-weight:700;font-size:0.78rem;">CLASS</span>'
                : '<span style="background:#fef3c7;color:#92400e;padding:3px 9px;border-radius:999px;font-weight:700;font-size:0.78rem;">DOUBT</span>';
            return `
            <tr>
                <td>${typeBadge}</td>
                <td>${app.subjectName || 'General'}</td>
                <td>${app.teacher_email}</td>
				<td>${formatDateTime(app.scheduledDate || app.preferredDate)}</td>
                <td>${app.topic}</td>
                <td><span class="status ${(app.status || 'pending').toLowerCase()}">${app.status}</span></td>
                <td>${app.meetLink ? `<a href="${app.meetLink}" target="_blank" style="color:#4f46e5;font-weight:bold;">Join Meet</a>` : 'Pending'}</td>
                <td><button type="button" onclick="viewMeetAttendance(${app.aptmnt_Id})" style="padding:6px 12px;border:none;border-radius:8px;background:#4f46e5;color:#fff;font-weight:600;cursor:pointer;">Attendance</button></td>
            </tr>`;
        }).join('');

    } catch (error) {
        console.error('Failed to load appointments:', error);
        tbody.innerHTML = '<tr><td colspan="4">Error loading data. Check console.</td></tr>';
        Swal.fire('Data Error', 'Could not load appointments from the server.', 'error');
    }
}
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
        return 'Invalid date';
    }
}

async function viewMeetAttendance(apptId) {
    try {
        const res = await fetch(`${baseURL}/api/meetings/${apptId}/attendance`, { credentials: 'same-origin' });
        const logs = await res.json();
        if (!logs || logs.length === 0) {
            Swal.fire('Meet Attendance', 'No join/leave events recorded yet for this meeting.', 'info');
            return;
        }
        const rows = logs.map(l => `<li><strong>${l.participantName || l.participantEmail || 'Participant'}</strong> — ${l.eventType} (${l.joinTime || l.eventTimestamp || ''})</li>`).join('');
        Swal.fire({ title: 'Google Meet Attendance', html: `<ul style="text-align:left;">${rows}</ul>`, icon: 'info' });
    } catch (e) {
        Swal.fire('Error', 'Could not fetch attendance logs.', 'error');
    }
}