// Book Appointment (Alert)
function bookAppointment(name, email) {
  const box = document.createElement("div");
  box.classList.add("alert-box");

  box.innerHTML = `<div class"div"><h3>Send Message to Teacher</h3>
  
    <form id="loginFormm" action='${typeof APP_CONTEXT !== "undefined" ? APP_CONTEXT : ""}/Students/Message' method="post">
    <input type="hidden" name='email' value='${email}'>
	<input type="hidden" name="student_Email" value='${student_Email}'>
    <p>To: ${name}</p>
    <textarea name='topic' placeholder="Write your message here..."></textarea>
    <br>
    <button onclick="submitMessage(this)">Submit</button> </div>
    </form>`;
  
  Swal.fire({
    title: "Book Appointment",
    html: box,
    showConfirmButton: false
  });
}

function submitMessage(btn) {
	const form = btn.closest('form');
  const msg = btn.parentElement.querySelector("textarea").value.trim();
  if (msg === "") {
    swal.fire('Empty Message', 'Please write a message before submitting', 'warning');
    return;
  }
  Swal.close();
  form.submit();
}