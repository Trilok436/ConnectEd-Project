const STUDENTS_VISIBLE_ROWS = 10;
let allStudentsData = [];

// --- Initialization ---
document.addEventListener('DOMContentLoaded', () => {
    loadStudentsData();
    setupSidebarNavigation();
});

// --- Utility ---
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

// --- Data Fetching ---
async function loadStudentsData() {
    try {
        const response = await fetch(`${baseURL}/GetStudentsAPI`);
        if (!response.ok) throw new Error('Failed to fetch students data');
        allStudentsData = await response.json();
        renderStudentsTable(allStudentsData);
    } catch (error) {
        console.error('Failed to load students data:', error);
        showFeedbackModal('Failed to load student data.');
    }
}

// --- Table Rendering ---
function renderStudentsTable(students) {
    const tbody = document.getElementById('all-students-tbody');
    tbody.innerHTML = '';

    if (!students || students.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6">No students found.</td></tr>';
        return;
    }

    students.forEach(student => {
        const row = document.createElement('tr');
        row.id = `student-row-${student.id}`;
        row.onclick = () => showStudentDetailsModal(student);

        // Status color
        let statusColor = 'gray';
        if (student.status.toLowerCase() === 'approved') statusColor = 'green';
        else if (student.status.toLowerCase() === 'pending') statusColor = 'orange';
        else if (student.status.toLowerCase() === 'suspended') statusColor = 'red';
	
		// Conditional Approve button
		        let approveButton = '';
		        if (student.status.toLowerCase() === 'pending') {
		            approveButton = `<button class="button-approve"
		                onclick="event.stopPropagation(); approveStudent(${student.id}, this)">Approve</button>`;
		        }
				
        row.innerHTML = `
            <td>${escapeHtml(student.id)}</td>
            <td>${escapeHtml(student.name)}</td>
            <td>${escapeHtml(student.email)}</td>
            <td>${escapeHtml(student.department)}</td>
            <td><span style="color:${statusColor}; font-weight:bold;">${escapeHtml(student.status)}</span></td>
            <td> ${approveButton} <button class="button-delete" onclick="event.stopPropagation(); deleteStudent(${student.id}, this.parentNode.parentNode);">
			                    Delete
			                </button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

// --- Modal Functions ---
function showStudentDetailsModal(student) {
    document.getElementById('detail-id').textContent = student.id;
    document.getElementById('detail-name').textContent = student.name;
    document.getElementById('detail-email').textContent = student.email;
    document.getElementById('detail-phone').textContent = student.phone || 'N/A';
    document.getElementById('detail-class').textContent = student.department;
    document.getElementById('detail-status').textContent = student.status;
    document.getElementById('detail-registered').textContent = student.registered;

    const modalDeleteBtn = document.querySelector('#student-detail-modal .button-delete-modal');
    modalDeleteBtn.dataset.studentId = student.id;

    document.getElementById('student-detail-modal').style.display = 'flex';
}

function closeStudentDetailModal() {
    document.getElementById('student-detail-modal').style.display = 'none';
}

function deleteStudentFromModal() {
    const modalDeleteBtn = document.querySelector('#student-detail-modal .button-delete-modal');
    const studentId = modalDeleteBtn.dataset.studentId;
    const rowElement = document.getElementById(`student-row-${studentId}`);
    deleteStudent(studentId, rowElement);
    closeStudentDetailModal();
}

// --- Delete Student ---
async function deleteStudent(studentId, rowElement) {
    try {
        showFeedbackModal(`Deleting student ID ${studentId}...`);
        const response = await fetch(`${baseURL}/DeleteStudent`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `id=${studentId}`
        });

        const result = await response.json();
        if (result.success) {
            rowElement.style.transition = 'opacity 0.5s';
            rowElement.style.opacity = '0';
            setTimeout(() => rowElement.remove(), 500);
            showFeedbackModal('Student deleted successfully!');
        } else {
            showFeedbackModal('Failed to delete student.');
        }
    } catch (error) {
        console.error('Error deleting student:', error);
        showFeedbackModal('An error occurred. Please try again.');
    }
}

// --- Sidebar Logic ---
function setupSidebarNavigation() {
    const navLinks = document.querySelectorAll('.sidebar nav a');
    navLinks.forEach(link => {
        if (link.textContent.includes('Manage Students')) link.classList.add('active');
        else link.classList.remove('active');
        link.addEventListener('click', function (event) {
            if (this.getAttribute('href') === '#') event.preventDefault();
            navLinks.forEach(item => item.classList.remove('active'));
            this.classList.add('active');
        });
    });
}
// ------------------ APPROVE STUDENT ------------------
async function approveStudent(studentId, buttonElement) {
    try {
        showFeedbackModal(`Approving student ID ${studentId}...`);
        const response = await fetch(`${baseURL}/ApproveStudent`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: `id=${studentId}`
        });

        const result = await response.json();
        if (result.success) {
            showFeedbackModal('Student approved successfully!');
            // Update row UI dynamically
            const row = document.getElementById(`student-row-${studentId}`);
            const statusCell = row.querySelector('td:nth-child(5)');
            statusCell.innerHTML = `<span style="color:green; font-weight:bold;">Approved</span>`;
            buttonElement.remove(); // Remove approve button
        } else {
            showFeedbackModal('Failed to approve student.');
        }
    } catch (error) {
        console.error('Error approving student:', error);
        showFeedbackModal('An error occurred during approval.');
    }
}

// ------------------ SIDEBAR NAV ------------------
function setupSidebarNavigation() {
    const navLinks = document.querySelectorAll('.sidebar nav a');
    navLinks.forEach(link => {
        if (link.textContent.includes('Manage Students')) link.classList.add('active');
        else link.classList.remove('active');
        link.addEventListener('click', function (event) {
            if (this.getAttribute('href') === '#') event.preventDefault();
            navLinks.forEach(item => item.classList.remove('active'));
            this.classList.add('active');
        });
    });
}
