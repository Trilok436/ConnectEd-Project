document.getElementById("loginForm").addEventListener("submit", function(event) {
  event.preventDefault(); // prevent form submission for validation

  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value.trim();
  const role = document.getElementById("role").value;
  const errorMessage = document.getElementById("error-message");

  // Clear previous error message
  errorMessage.textContent = "";

  // Email Validation (basic pattern)
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailPattern.test(email)) {
    errorMessage.textContent = "Please enter a valid email address.";
    return;
  }
  
  if(password === ""){
	errorMessage.textContent = "password can not be empty."
	return;
  }

  // Role validation
  if (role === "") {
    errorMessage.textContent = "Please select a role.";
    return;
  }

 this.submit();
});