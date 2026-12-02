const TEACHERS_VISIBLE_ROWS = 3;
const STUDENTS_VISIBLE_ROWS = 3; 

// This function runs when the page is fully loaded
document.addEventListener('DOMContentLoaded', () => {
    loadDashboardData();
    loadAdminSubjects();
	setupSidebarNavigation();
});

async function loadAdminSubjects() {
    const tbody = document.getElementById('admin-subjects-tbody');
    if (!tbody) return;
    try {
        const res = await fetch(`${baseURL}/api/subjects`, { credentials: 'same-origin' });
        if (!res.ok) return;
        const subjects = await res.json();
        tbody.innerHTML = subjects.length
            ? subjects.map(s => `<tr><td><strong>${escapeHtml(s.code)}</strong></td><td>${escapeHtml(s.name)}</td><td>${escapeHtml(s.department || 'ALL')}</td><td>${escapeHtml(s.teacherName || s.teacherEmail)}</td></tr>`).join('')
            : '<tr><td colspan="4">No class subjects found.</td></tr>';
    } catch (_) {}
}

function showFeedbackModal(message) {
    const modal = document.getElementById('feedback-modal');
    document.getElementById('modal-message').textContent = message;
    modal.style.display = 'block';
}


// Fetches data from our API servlet and calls render functions
async function loadDashboardData() {
    try {
        const response = await fetch(`${baseURL}/AdminDashboardApi`);
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const data = await response.json();

        // Update the UI with the fetched data
		renderStatCards(data);
        renderPendingStudents(data.pendingStudents);
        renderManageTeachers(data.teachers);

    } catch (error) {
        console.error('Failed to load dashboard data:', error);
		showFeedbackModal('Failed to load dashboard data. Check console for details.');
        // You can show an error message on the page here
    }
}

// Renders the count numbers in the top cards
function renderStatCards(data) {
    document.getElementById("total-teachers-count").textContent = data.total_Teacher;
    document.getElementById('total-students-count').textContent = data.total_Student;
    document.getElementById('total-appointments-count').textContent = data.total_Appointments;
}

// Renders the "Pending Student Registrations" table
function renderPendingStudents(pendingStudents) {
    const tbody = document.getElementById('pending-students-tbody');
    tbody.innerHTML = ''; // Clear the "Loading..." message

    if (!pendingStudents || pendingStudents.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3">No pending registrations found.</td></tr>';
		document.getElementById('pending-students-see-more-button').style.display = 'none';
        return;
    }

    pendingStudents.forEach((student, index) => {
        // Create a new row (tr) and add it to the table
        const row = document.createElement('tr');
        row.id = `pending-student-${student.id}`; // Add an ID for easy removal later
		
		// Hiding Logic
		if (index >= STUDENTS_VISIBLE_ROWS) {
	         row.classList.add('row-hidden');
		 }

        
        row.innerHTML = `
            <td>${escapeHtml(student.name)}</td>
            <td>${escapeHtml(student.email)}</td>
            <td>
                <button class="button-approve" onclick="approveStudent(${student.id})">Approve</button>
            </td>
        `;
        tbody.appendChild(row);
    });
setupSeeMoreToggle(
	pendingStudents.length, 
	'pending-students-tbody', 
	'pending-students-see-more-button', 
	'see-more-students-btn', 
	STUDENTS_VISIBLE_ROWS
);

}

// Renders the "Manage Teachers" table
function renderManageTeachers(teachers) {
    const tbody = document.getElementById('manage-teachers-tbody');
    tbody.innerHTML = ''; // Clear the "Loading..." message

    if (!teachers || teachers.length === 0) {
        tbody.innerHTML = '<tr><td colspan="3">No teachers found.</td></tr>';
		document.getElementById('manage-teachers-see-more').style.display = 'none';
        return;
    }

	teachers.forEach((teacher, index) => {
	    const row = document.createElement('tr');
		// Hiding Logic
		if (index >= TEACHERS_VISIBLE_ROWS) {
		    row.classList.add('row-hidden');
		}

	    row.innerHTML = `
	       <td>${escapeHtml(teacher.name)}</td>
	       <td>${escapeHtml(teacher.email)}</td>
			<td>
	       <button class="button-delete">Delete</button>
	       </td>
	   `;
	        tbody.appendChild(row);
	});
	setupSeeMoreToggle(
		teachers.length, 
		'manage-teachers-tbody', 
		'manage-teachers-see-more', 
		'see-more-teachers-btn', 
		TEACHERS_VISIBLE_ROWS
	   );		
	}

	// --- Generic See More Toggle Logic ---
	function setupSeeMoreToggle(totalRows, tbodyId, footerId, buttonId, visibleCount) {
	    const footer = document.getElementById(footerId);
	    const button = document.getElementById(buttonId);

	    if (totalRows > visibleCount) {
	        footer.style.display = 'block';
	    } else {
	        footer.style.display = 'none';
	        return;
	    }

	    button.addEventListener('click', () => {
	        const tbody = document.getElementById(tbodyId);
	        const hiddenRows = tbody.querySelectorAll('.row-hidden'); 
	        
	        hiddenRows.forEach(row => {
	            row.classList.remove('row-hidden');
	        });
	        
	        footer.style.display = 'none';
	    });
	}


	function setupSidebarNavigation() {
	    // Select all navigation links in the sidebar
	    const navLinks = document.querySelectorAll('.sidebar nav a');
	    
	    navLinks.forEach(link => {
	        link.addEventListener('click', function(event) {
	            // If the link's href is '#' (like the dashboard and other placeholders)
	            // we prevent default navigation to stay on the page while changing the active state.
	            if (this.getAttribute('href') === '#') {
	                 event.preventDefault();
	            }

	            // 1. Remove 'active' class from all links
	            navLinks.forEach(item => {
	                item.classList.remove('active');
	            });

	            // 2. Add 'active' class to the clicked link
	            this.classList.add('active');
	        });
	    });
	}

	// --- NEW: Stat Card Navigation Logic ---
	
	function navigateToManager(type) {
	    const basePath = `${baseURL}/Admin/`; // Base path for admin management pages
	    let targetPage = '';

	    switch (type) {
	        case 'students':
	            targetPage = 'TotalStudents.jsp'; 
	            break;
	        case 'teachers':
	            targetPage = 'ManageTeachers.jsp'; 
	            break;
	        case 'appointments':
	            targetPage = 'ManageAppointments.jsp';
	            break;
	        default:
	            console.error('Unknown manager type:', type);
	            return;
	    }

	    // Redirect to the new page
	    window.location.href = basePath + targetPage;
	}



// This function is called when an "Approve" button is clicked
function confirmApproval(studentId, rowElement) {
    console.log(`Simulating confirmation for approval of student ID: ${studentId}`);
    approveStudent(studentId, rowElement);
}

async function approveStudent(studentId, rowElement) {
    try {
        showFeedbackModal(`Approving student ID ${studentId}...`);
        
        const response = await fetch(`${baseURL}/ApproveStudent`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: `id=${studentId}`
        });

        const result = await response.json();

        if (result.success) {
            if (rowElement) {
                rowElement.style.transition = 'opacity 0.5s';
                rowElement.style.opacity = '0';
                setTimeout(() => rowElement.remove(), 500);
            }
            showFeedbackModal('Student approved successfully!');
        } else {
            showFeedbackModal('Failed to approve student: ' + result.message);
        }
    } catch (error) {
        console.error('Error approving student:', error);
        showFeedbackModal('An error occurred. Please try again.');
    }
}

// A helper function to prevent XSS attacks by escaping HTML
function escapeHtml(unsafe) {
    if (typeof unsafe !== 'string') return unsafe;
    return unsafe
         .replace(/&/g, "&amp;")
         .replace(/</g, "&lt;")
         .replace(/>/g, "&gt;")
         .replace(/"/g, "&quot;")
         .replace(/'/g, "&#039;");
 }
