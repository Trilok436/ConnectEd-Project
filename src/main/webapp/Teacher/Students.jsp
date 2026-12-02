<%@page import="com.connected.model.Teacher"%>
<%@ page session="false" %>
<%@page import="java.util.List"%>
<%@page import="com.connected.model.Student"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Student List</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/TeachersDashboard.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/Styles/Students.css">
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.7.2/css/all.min.css">
</head>
<body>

<!-- --- Navbar --- -->
<%@ include file="Navbar.jsp" %>

<!-- --- Main Page Content --- -->
<main class="page-container">
    <h1 class="page-header">Student Management</h1>
    
    <div class="student-table-wrapper">
        <table class="student-table">
            <thead>
                <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Department</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
            <%
                if (students != null && !students.isEmpty()) {
                    for (Student s : students) {
                        String status = (s.getStatus() != null) ? s.getStatus() : "N/A";
                        String statusClass = "status-default";
                        if ("Active".equalsIgnoreCase(status)) {
                            statusClass = "status-active";
                        } else if ("Inactive".equalsIgnoreCase(status)) {
                            statusClass = "status-inactive";
                        } else if ("Pending".equalsIgnoreCase(status)) {
                            statusClass = "status-pending";
                        }
            %>
                <tr onclick="openModal(this)"
                    data-id="<%= s.getId() %>"
                    data-name="<%= (s.getName() != null) ? s.getName() : "N/A" %>"
                    data-email="<%= (s.getEmail() != null) ? s.getEmail() : "N/A" %>"
                    data-contact="<%= (s.getContact() != null) ? s.getContact() : "N/A" %>"
                    data-department="<%= (s.getDepartment() != null) ? s.getDepartment() : "N/A" %>"
                    data-course="<%= (s.getCourse() != null) ? s.getCourse() : "N/A" %>"
                    data-year="<%= s.getYear() %>"
                    data-age="<%= s.getAge() %>"
                    data-address="<%= (s.getAddress() != null) ? s.getAddress() : "N/A" %>"
                    data-status="<%= status %>"
                >
                    <td><%= (s.getName() != null) ? s.getName() : "N/A" %></td>
                    <td><%= (s.getEmail() != null) ? s.getEmail() : "N/A" %></td>
                    <td><%= (s.getDepartment() != null) ? s.getDepartment() : "N/A" %></td>
                    <td>
                        <span class="status-pill <%= statusClass %>">
                            <%= status %>
                        </span>
                    </td>
                </tr>
            <% 
                    } // end for loop
                } else {
            %>
                <tr>
                    <td colspan="4" class="empty-message">No students found.</td>
                </tr>
            <%
                } // end if-else
            %>
            </tbody>
        </table>
    </div>
</main>


<!-- --- The Popup Modal (Hidden by default) --- -->
<div id="studentModal" class="modal-overlay" onclick="closeModal(event)">
    <div class="modal-card">
        <div class="modal-header">
            <h3 id="modalNameHeader">Student Details</h3>
            <span class="modal-close-btn" onclick="closeModal(event)">&times;</span>
        </div>
        <div class="modal-body">
            <div class="info-grid">
                <div class="info-item"><span>ID:</span> <span id="modalId"></span></div>
                <div class="info-item"><span>Name:</span> <span id="modalName"></span></div>
                <div class="info-item"><span>Email:</span> <span id="modalEmail"></span></div>
                <div class="info-item"><span>Contact:</span> <span id="modalContact"></span></div>
                <div class="info-item"><span>Department:</span> <span id="modalDepartment"></span></div>
                <div class="info-item"><span>Course:</span> <span id="modalCourse"></span></div>
                <div class="info-item"><span>Year:</span> <span id="modalYear"></span></div>
                <div class="info-item"><span>Age:</span> <span id="modalAge"></span></div>
                <div class="info-item"><span>Status:</span> <span id="modalStatus"></span></div>
                <div class="info-item"><span>Address:</span> <span id="modalAddress"></span></div>
            </div>
        </div>
    </div>
</div>

<%@ include file="Footer.html" %>
<script>
    const appBaseURL = "${pageContext.request.contextPath}";
</script>

<!-- Load the external JavaScript file -->
<script src="${pageContext.request.contextPath}/JS/Students.js"></script>

</body>
</html>