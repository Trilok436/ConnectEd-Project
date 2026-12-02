<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../Styles/AddTeacher.css">
</head>
<body>
	<div class="register-container">
    <h1>Add Teacher</h1>

    <form action="../AddTeacher" method="post" enctype="multipart/form-data">
        <div class="grid-container">
        
            <div class="form-group">
                <label for="id">Teacher ID</label>
                <input type="text" id="id" name="id" required>
            </div>

            <div class="form-group">
                <label for="name">Full Name</label>
                <input type="text" id="name" name="name" required>
            </div>

            <div class="form-group">
                <label for="age">Age</label>
                <input type="number" id="age" name="age" min="20" required>
            </div>

            <div class="form-group">
                <label for="experience">Experience (Years)</label>
                <input type="text" id="experience" name="experience" min="0" required>
            </div>

            <div class="form-group">
                <label for="degree">Degree</label>
                <input type="text" id="degree" name="degree" required>
            </div>

            <div class="form-group">
                <label for="joiningDate">Joining Date</label>
                <input type="date" id="joiningDate" name="joiningDate" required>
            </div>

            <div class="form-group">
                <label for="subject">Subject</label>
                <input type="text" id="subject" name="subject" required>
            </div>

            <div class="form-group">
                <label for="salary">Salary (₹)</label>
                <input type="number" id="salary" name="salary" min="0" required>
            </div>

            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" required>
            </div>

            <div class="form-group">
                <label for="contact">Contact</label>
                <input type="tel" id="contact" name="contact" maxlength="10" pattern="[0-9]{10}" required>
            </div>

            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required>
            </div>

            <div class="form-group">
                <label for="photo">Photo</label>
                <input type="file" id="photo" name="photo" accept="image/*" required>
            </div>

            <div class="form-group-full-width">
                <label for="objective">Objective</label>
                <textarea id="objective" name="objective" rows="2" required></textarea>
            </div>

            <div class="form-group-full-width">
                <label for="address">Address</label>
                <textarea id="address" name="address" rows="2" required></textarea>
            </div>

            <div class="form-full">
                <button type="submit">Add Teacher</button>
            </div>
        </div>
    </form>
</div>
	
</body>
</html>