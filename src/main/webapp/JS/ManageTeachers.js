let allTeachersData = [];

document.addEventListener('DOMContentLoaded', () => {
    loadTeachersData();
    setupSidebarNavigation();
});

function showFeedbackModal(message) {
    const modal = document.getElementById('feedback-modal');
    document.getElementById('modal-message').textContent = message;
    modal.style.display = 'block';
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

async function loadTeachersData() {
    try {
        const response = await fetch(`${baseURL}/ManageTeachers`);
        if (!response.ok) throw new Error('Failed to fetch teachers data');
        allTeachersData = await response.json();
        renderTeachersTable(allTeachersData);
    } catch (error) {
        console.error('Failed to load teachers data:', error);
        showFeedbackModal('Failed to load teacher data.');
    }
}

function renderTeachersTable(teachers) {
    const tbody = document.getElementById('all-teachers-tbody');
    tbody.innerHTML = '';

    if (!teachers || teachers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6">No teachers found.</td></tr>';
        return;
    }

    teachers.forEach(teacher => {
        const row = document.createElement('tr');
        row.id = `teacher-row-${teacher.id}`;
        row.onclick = () => showTeacherDetailsModal(teacher);

        row.innerHTML = `
            <td>${escapeHtml(teacher.id)}</td>
            <td>${escapeHtml(teacher.name)}</td>
            <td>${escapeHtml(teacher.email)}</td>
            <td>${escapeHtml(teacher.subject || '')}</td>
            <td>${escapeHtml(teacher.salary != null ? teacher.salary.toString() : 'N/A')}</td>
            <td><button class="button-delete" onclick="event.stopPropagation(); deleteTeacher(${teacher.id}, this.parentNode.parentNode);">Delete</button></td>
        `;
        tbody.appendChild(row);
    });
}

function showTeacherDetailsModal(teacher) {
    document.getElementById('detail-id').textContent = teacher.id;
    document.getElementById('detail-name').textContent = teacher.name;
    document.getElementById('detail-email').textContent = teacher.email;
    document.getElementById('detail-contact').textContent = teacher.contact || 'N/A';
    document.getElementById('detail-subject').textContent = teacher.subject;
    document.getElementById('detail-degree').textContent = teacher.degree;
    document.getElementById('detail-joining').textContent = teacher.joining;

	 // ✅ Set photo or default if missing
	    const photoElement = document.getElementById('detail-photo');
	    if (teacher.photoUrl && teacher.photoUrl.trim() !== "") {
	        photoElement.src = `${baseURL}/TeacherPhotos/${teacher.photoUrl}`;
	    } else {
	        photoElement.src = `${baseURL}/assets/StudentProfile.jpg`;
	    }

	    const modalDeleteBtn = document.querySelector('#teacher-detail-modal .button-delete-modal');
	    modalDeleteBtn.dataset.teacherId = teacher.id;

	    document.getElementById('teacher-detail-modal').style.display = 'flex';
	}
   

function closeTeacherDetailModal() {
    document.getElementById('teacher-detail-modal').style.display = 'none';
}

function deleteTeacherFromModal() {
    const modalDeleteBtn = document.querySelector('#teacher-detail-modal .button-delete-modal');
    const teacherId = modalDeleteBtn.dataset.teacherId;
    const rowElement = document.getElementById(`teacher-row-${teacherId}`);
    deleteTeacher(teacherId, rowElement);
    closeTeacherDetailModal();
}

async function deleteTeacher(teacherId, rowElement) {
    try {
        showFeedbackModal(`Deleting teacher ID ${teacherId}...`);
        const response = await fetch(`${baseURL}/DeleteTeacher`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `id=${teacherId}`
        });

        const result = await response.json();
        if (result.success) {
            rowElement.style.transition = 'opacity 0.5s';
            rowElement.style.opacity = '0';
            setTimeout(() => rowElement.remove(), 500);
            showFeedbackModal('Teacher deleted successfully!');
        } else {
            showFeedbackModal('Teacher have appointment with students');
        }
    } catch (error) {
        console.error('Error deleting teacher:', error);
        showFeedbackModal('An error occurred. Please try again.');
    }
}

function setupSidebarNavigation() {
    const navLinks = document.querySelectorAll('.sidebar nav a');
    navLinks.forEach(link => {
        if (link.textContent.includes('Manage Teachers')) link.classList.add('active');
        else link.classList.remove('active');
        link.addEventListener('click', function (event) {
            if (this.getAttribute('href') === '#') event.preventDefault();
            navLinks.forEach(item => item.classList.remove('active'));
            this.classList.add('active');
        });
    });
}