const program = document.getElementById("program");
const departmentGroup = document.getElementById("departmentGroup");
const department = document.getElementById("department");
const yearGroup = document.getElementById("yearGroup");
const year = document.getElementById("year");
const errorMessage = document.getElementById("error-message");

program.addEventListener("change", function() {
  department.innerHTML = ""; // reset department
  year.innerHTML = ""; // reset year
  departmentGroup.style.display = "none";
  yearGroup.style.display = "none";

  if (program.value === "B.Sc") {
    departmentGroup.style.display = "block";
    ["Physics","Chemistry","Biology","Mathematics","Computer Science",
     "Biotech","Medical Laboratory Technology"].forEach(dep => {
      let option = new Option(dep, dep.toLowerCase());
      department.add(option);
    });

    yearGroup.style.display = "block";
    for (let i=1; i<=3; i++) {
      year.add(new Option(i + " Year", i));
    }

  } else if (program.value === "M.Sc") {
    departmentGroup.style.display = "block";
    ["Science","Technology and Engineering","Health and Social Science",
     "Research and Practical"].forEach(dep => {
      let option = new Option(dep, dep.toLowerCase());
      department.add(option);
    });

    yearGroup.style.display = "block";
    for (let i=1; i<=2; i++) {
      year.add(new Option(i + " Year", i));
    }

  } else if (program.value === "B.Tech") {
    departmentGroup.style.display = "block";
    ["Computer Science Core","Data Science","Artificial Inteligence & Machine Learning","Mechanical Engineering","Civil Engineering",
     "Electrical Engineering","Electronic and Communication Engineering","Chemical Engineering",
     "Aerospace Engineering","Biotech Engineering"].forEach(dep => {
      let option = new Option(dep, dep.toLowerCase());
      department.add(option);
    });

    yearGroup.style.display = "block";
    for (let i=1; i<=4; i++) {
      year.add(new Option(i + " Year", i));
    }
  }
});

// Form Validation
document.getElementById("registerForm").addEventListener("submit", function(e) {
  e.preventDefault();
  errorMessage.textContent = "";

  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value.trim();
  const confirmPassword = document.getElementById("confirmPassword").value.trim();

  // Email validation
  const emailPattern = /^[^ ]+@[^ ]+\.[a-z]{2,3}$/;
  if (!emailPattern.test(email)) {
    errorMessage.textContent = "❌ Invalid email format.";
    return;
  }
  
	const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
	if(!passwordRegex.test(password)){
		errorMessage.textContent = "Password must include uppercase, lowercase, number, special character, and be at least 8 characters long.";
	}

  if (password !== confirmPassword) {
    errorMessage.textContent = "❌ Passwords do not match.";
    return;
  }

   e.target.submit();
  alert("✅ Pending till Approval " + role.charAt(0).toUpperCase() + role.slice(1));
  // You can redirect to login.html or backend API call
});