<%@page import="com.connected.model.Student"%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>User Registration Roadmap</title>
  <style>
   body {
  font-family: "Poppins", sans-serif;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 50px;
  background: #d2acea;
}

h2 {
  color: #242121;
  margin-bottom: 40px;
}

.roadmap {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 80%;
  max-width: 600px;
  margin: 0 auto;
}

/* Grey line behind circles */
.roadmap::before {
  content: "";
  position: absolute;
  top: 30%;
  left: 15%;
  right: 15%;
  height: 6px;
  background: #dcdde1;
  z-index: 1;
  transform: translateY(-50%);
  border-radius: 10px;
}

/* Green progress line (on top of grey line) */
.progress-line {
  position: absolute;
  top: 30%;
  left: 15%;
  height: 6px;
  background: #27ae60;
  transform: translateY(-50%);
  z-index: 2;
  border-radius: 10px;
  transition: width 0.5s ease-in-out;
}

.checkpoint {
  position: relative;
  text-align: center;
  flex: 1;
  z-index: 3;
}

.circle {
  height: 50px;
  width: 50px;
  background-color: #dcdde1;
  border-radius: 50%;
  margin: 0 auto;
  line-height: 50px;
  color: white;
  font-weight: bold;
  font-size: 18px;
  position: relative;
  z-index: 4;
  box-shadow: 0 0 5px rgba(0,0,0,0.1);
}

/* Ensures line goes perfectly through center of circle */
.circle::after {
  content: "";
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.active .circle {
  background-color: #c3c839;
}

.completed .circle {
  background-color: #27ae60;
}

.checkpoint p {
  margin-top: 10px;
  font-weight: 600;
}
  </style>
</head>
<body>
	<%
	  Object userAttr = session.getAttribute("User");
	  Student st = (userAttr instanceof Student) ? (Student) userAttr : null;
	  String displayName = st != null ? st.getName() : (userAttr != null ? userAttr.toString() : "Student");
	  String currentStatus = st != null && st.getStatus() != null ? st.getStatus() : "Pending";
	%>
  <h2><%= displayName %>, Your Registration Status : </h2>

  <div class="roadmap">
    <div class="progress-line" id="progressLine"></div>

    <div class="checkpoint" id="step1">
      <div class="circle">1</div>
      <p>Registration</p>
    </div>
    <div class="checkpoint" id="step2">
      <div class="circle">2</div>
      <p>Verification Pending</p>
    </div>
    <div class="checkpoint" id="step3">
      <div class="circle">3</div>
      <p>Registered / Approved</p>
    </div>
  </div>
    <p>Wait until Admin Approve your Registration</p>

  <script>
    const userStatus = "<%= currentStatus %>";
    function updateRoadmap(userStatus) {
      const steps = ["Registration", "Pending", "Approved"];
      const currentIndex = steps.indexOf(userStatus);
      const checkpoints = document.querySelectorAll(".checkpoint");
      const progressLine = document.getElementById("progressLine");

      checkpoints.forEach((step, index) => {
        step.classList.remove("active", "completed");
        if (index < currentIndex) step.classList.add("completed");
        else if (index === currentIndex) step.classList.add("active");
      });

      // Update progress line width
      let widthPercent = 0;
      if (currentIndex === 0) widthPercent = 0;
      if (currentIndex === 1) widthPercent = 42;
      if (currentIndex === 2) widthPercent = 70;

      progressLine.style.width = widthPercent + "%";
    }

    updateRoadmap(userStatus);
  </script>
</body>
</html>