function validatePassword() {
  const password = document.getElementById("newPassword").value;
  const confirmPassword = document.getElementById("confirmPassword").value;
  const strengthMessage = document.getElementById("strengthMessage");

  // Password strength rules
const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;

  // Display strength message
  if (!passwordRegex.test(password)) {
    strengthMessage.style.color = "red";
    strengthMessage.textContent = "Password must include uppercase, lowercase, number, special character, and be at least 8 characters long.";
    return false;
  } else {
    strengthMessage.style.color = "green";
    strengthMessage.textContent = "Strong password ✔";
  }

  // Match check
  if (password !== confirmPassword) {
    alert("Passwords do not match!");
    return false;
  }

  return true;
}