let allAppointments = [];

document.addEventListener('DOMContentLoaded', () => {
    loadAppointmentsData();
    setupSidebarNavigation();
});

function showFeedbackModal(message) {
    const modal = document.getElementById('feedback-modal');
    document.getElementById('modal-message').textContent = message;
    modal.style.display = 'block';
}

async function loadAppointmentsData() {
    try {
        const response = await fetch(`${baseURL}/ManageAppointments`);
        if (!response.ok) throw new Error('Failed to fetch appointments');
        allAppointments = await response.json();
        renderAppointmentsTable(allAppointments);
    } catch (error) {
        console.error('Error fetching appointments:', error);
        showFeedbackModal('Failed to load appointments.');
    }
}

function renderAppointmentsTable(appointments) {
    const tbody = document.getElementById('appointments-tbody');
    tbody.innerHTML = '';

    if (!appointments || appointments.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7">No appointments found.</td></tr>';
        return;
    }

    appointments.forEach(appt => {
        const row = document.createElement('tr');
		row.id = `appointment-row-${appt.aptmnt_Id}`;
		       row.onclick = () => showAppointmentDetailsModal(appt);

        row.innerHTML = `
            <td>${appt.aptmnt_Id}</td>
            <td>${escapeHtml(appt.topic)}</td>
            <td>${escapeHtml(appt.st_Email)}</td>
            <td>${formatTimestamp(appt.scheduledDate)}</td>
            <td>
				<button class="button-delete" onclick="event.stopPropagation(); deleteAppointment(${appt.aptmnt_Id}, this.closest('tr'))">Delete</button>
            </td>
        `;

        tbody.appendChild(row);
    });
}

// ========== Modal Logic ==========

function showAppointmentDetailsModal(appt) {
    document.getElementById('detail-id').textContent = appt.aptmnt_Id;
    document.getElementById('detail-topic').textContent = appt.topic;
    document.getElementById('detail-student-email').textContent = appt.st_Email;
    document.getElementById('detail-teacher-email').textContent = appt.teacher_email;
    document.getElementById('detail-status').textContent = appt.status;
    document.getElementById('detail-created').textContent = formatTimestamp(appt.created_at);
    document.getElementById('detail-updated').textContent = formatTimestamp(appt.updated_at);
    document.getElementById('detail-scheduled').textContent = formatTimestamp(appt.scheduledDate);
    const meetEl = document.getElementById('detail-meet');
    if (meetEl) {
        meetEl.innerHTML = appt.meetLink ? `<a href="${appt.meetLink}" target="_blank" style="color:#1976d2;font-weight:bold;">Join Google Meet</a>` : 'Not scheduled';
    }

    const modalDeleteBtn = document.querySelector('#appointment-detail-modal .button-delete-modal');

    modalDeleteBtn.dataset.appointmentId = appt.aptmnt_Id;

    document.getElementById('appointment-detail-modal').style.display = 'flex';
}

function closeAppointmentDetailModal() {
    document.getElementById('appointment-detail-modal').style.display = 'none';
}


function escapeHtml(unsafe) {
    if (typeof unsafe !== 'string') return unsafe;
    return unsafe
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

function deleteAppointmentFromModal() {
    const modalDeleteBtn = document.querySelector('#appointment-detail-modal .button-delete-modal');
    const id = modalDeleteBtn.dataset.appointmentId;
    const row = document.getElementById(`appointment-row-${id}`);
    deleteAppointment(id, row);
    closeAppointmentDetailModal();
}



function formatTimestamp(ts) {
    if (!ts) return 'N/A';
    const date = new Date(ts);
    return date.toLocaleString('en-IN', {
        weekday: 'short',
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

async function deleteAppointment(id, rowElement) {
    try {
        showFeedbackModal(`Deleting appointment ID ${id}...`);
        const response = await fetch(`${baseURL}/DeleteAppointment`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `id=${id}`
        });

        const result = await response.json();
        if (result.success) {
            rowElement.style.transition = 'opacity 0.5s';
            rowElement.style.opacity = '0';
            setTimeout(() => rowElement.remove(), 500);
            showFeedbackModal('Appointment deleted successfully!');
        } else {
            showFeedbackModal('Unable to delete appointment.');
        }
    } catch (error) {
        console.error('Error deleting appointment:', error);
        showFeedbackModal('An error occurred.');
    }
}


function setupSidebarNavigation() {
    const navLinks = document.querySelectorAll('.sidebar nav a');
    navLinks.forEach(link => {
        if (link.textContent.includes('Appointments')) link.classList.add('active');
        else link.classList.remove('active');
        link.addEventListener('click', function (event) {
            if (this.getAttribute('href') === '#') event.preventDefault();
            navLinks.forEach(item => item.classList.remove('active'));
            this.classList.add('active');
        });
    });
}