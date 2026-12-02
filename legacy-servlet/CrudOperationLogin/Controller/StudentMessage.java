package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import CrudOperationLogin.Model.Appointment.Appointment;
import CrudOperationLogin.Model.Appointment.AppointmentDao;

@WebServlet("/Students/Message")
public class StudentMessage extends HttpServlet {
	private static final long serialVersionUID = 1L;
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String teacher_Email = request.getParameter("email");
		String student_Email = request.getParameter("student_Email");
		String topic = request.getParameter("topic");
		System.out.println(teacher_Email + "  " + student_Email + " " + topic);
		
		
		
		// --- DEFINE BASE REDIRECT URL CORRECTLY ---
				// request.getContextPath() ensures we start at the application root, 
				// e.g., /ConnectEdProject/
				String contextPath = request.getContextPath();
				String dashboardPath = contextPath + "/Students/StudentDashboard.jsp"; 
				
				System.out.println("Attempting to create appointment:");
				System.out.println("Teacher Email: " + teacher_Email);
				System.out.println("Student Email: " + student_Email);
				System.out.println("Topic/Message: " + topic);
				
				// Ensure topic is not null before proceeding (best practice)
				if (topic == null || topic.trim().isEmpty()) {
				    response.sendRedirect(dashboardPath + "?status=failure&reason=empty");
				    return;
				}
				
				Appointment appointment = new Appointment(topic, student_Email, teacher_Email);
				AppointmentDao appointmentDao = new AppointmentDao();
				int i = appointmentDao.setAppointment(appointment);
				
				if(i != 0) {
					// SUCCESS: Redirect to the dashboard with the success flag
					response.sendRedirect(dashboardPath + "?status=success");
				} else {
					// FAILURE: Redirect with a failure flag
		            // This happens if the DB insert failed (e.g., foreign key constraint)
					response.sendRedirect(dashboardPath + "?status=failure&reason=db_error");
				}
		}

}
