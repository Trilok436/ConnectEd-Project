// This function runs when the page is fully loaded
let allteachers =[];
document.addEventListener('DOMContentLoaded',() => {
    TeachersData();
});

// Fetches data from our API servlet and calls render functions
async function TeachersData(){
  try {
      const response = await fetch(`${baseURL}/StudentDashboardApi`);
      if(!response.ok){
      throw new Error(`HTTP error! Status: ${response.status}`);
      }
      const data = await response.json();
      // Update the UI with the fetched data
	 allteachers = data.teacher;
      renderTeachers(allteachers);
    
  } catch (error) {
     console.error('Failed to load dashboard data:', error);
  }
}
// Renders the teacher Cards
function renderTeachers(teachers){
  const cardBody = document.getElementById('teacher-container');
  console.log(teachers);
  cardBody.innerHTML='';
  if(!teachers || teachers.length===0){
    cardBody.innerHTML='<h1>Not a single Teacher found.</h1>';
    return;
  }
  console.log(student_Email);
  teachers.forEach(teacher => {
    
    const teacherCard =` <div class="teacher-card" onclick="openTeacherPopup(${teacher.id})">
         <img src="${baseURL}/TeacherPhotos/${teacher.photoUrl}" alt="Teacher Photo">
         <h3>${teacher.name}</h3>
         <p class="qualification">${teacher.degree}</p>
         <p class="joining">${teacher.joining}</p>
         <p class="message">${teacher.objective}</p>
       </div>`
	   cardBody.innerHTML += teacherCard;
  });
}

// Open Popup with Data
function openTeacherPopup(teacherid) {
  const t = allteachers.find(t => t.id === teacherid);
  document.getElementById("popup-name").textContent = t.name;
  document.getElementById("popup-degree").textContent = t.degree;
  document.getElementById("popup-exp").textContent = t.exp;
  document.getElementById("popup-joining").textContent = t.joining;
  document.getElementById("popup-subject").textContent = t.subject;
  document.getElementById("popup-contact").textContent = t.contact;
  document.getElementById("popup-message").textContent = t.message || t.objective || '';
  document.getElementById("popup-photo").src = t.photoUrl ? `${baseURL}/TeacherPhotos/${t.photoUrl}` : `${baseURL}/assets/StudentProfile.jpg`;
  document.getElementById("appointmentmsg").onclick=function(){
	bookAppointment(t.id);
  };
  document.getElementById("teacherPopup").style.display = "flex";
}

// Close Popup
function closePopup(e) {
  if (e.target.id === "teacherPopup") {
    document.getElementById("teacherPopup").style.display = "none";
  }
}

// Book Appointment (Alert)
function bookAppointment(teacherId) {
	const teacher = allteachers.find(teacher => teacher.id === teacherId);
  const box = document.createElement("div");
  box.classList.add("alert-box");

  box.innerHTML = `<div class"div"><h3>Send Message to Teacher</h3>
  
    <form id="loginFormm" action='Message' method="post">
    <input type="hidden" name='email' value='${teacher.email}'>
	<input type="hidden" name="student_Email" value='${student_Email}'>
    <p>To: ${teacher.name}</p>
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

// Handle Message Submit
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