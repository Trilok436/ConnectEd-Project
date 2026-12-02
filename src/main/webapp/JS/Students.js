
let modal = null;
let baseURL = "/"; 

document.addEventListener('DOMContentLoaded', () => {
    modal = document.getElementById('studentModal');
    
    if (typeof appBaseURL !== 'undefined') {
        baseURL = appBaseURL;
    }
});

function logout() {
    if (confirm("Logout now ?")) {
        window.location.href = baseURL + "/Logout";
    }
}

/**
 * Opens the modal and populates it with data from the clicked row.
 * @param {HTMLElement} row - The <tr> element that was clicked.
 */
function openModal(row) {
    if (!modal) {
        console.error("Modal element not found.");
        return;
    }

    // Get data from the row's 'data-' attributes
    const data = row.dataset;

    // Populate the modal's <span> elements
    document.getElementById('modalId').textContent = data.id;
    document.getElementById('modalName').textContent = data.name;
    document.getElementById('modalNameHeader').textContent = data.name; // Set header
    document.getElementById('modalEmail').textContent = data.email;
    document.getElementById('modalContact').textContent = data.contact;
    document.getElementById('modalDepartment').textContent = data.department;
    document.getElementById('modalCourse').textContent = data.course;
    document.getElementById('modalYear').textContent = data.year;
    document.getElementById('modalAge').textContent = data.age;
    document.getElementById('modalAddress').textContent = data.address;
    document.getElementById('modalStatus').textContent = data.status;

    // Show the modal
    modal.classList.add('open');
}

/**
 * Closes the modal.
 * Can be called by the 'x' button or by clicking the overlay.
 */
function closeModal(event) {
    if (!modal) {
        console.error("Modal element not found.");
        return;
    }
    
    // Check if the click was on the overlay background or the close button
    if (event.target === modal || event.target.classList.contains('modal-close-btn')) {
        modal.classList.remove('open');
    }
}