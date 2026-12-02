package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import CrudOperationLogin.Model.Appointment.AppointmentDao;

/**
 * Servlet implementation class SchdeuledAppointment
 */
@WebServlet("/SchdeuledAppointment")
public class SchdeuledAppointment extends HttpServlet {
	private static final long serialVersionUID = 1L;
	 
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int id = Integer.parseInt(request.getParameter("id"));

		// Calculate "now + 2 hours"
		LocalDateTime now = LocalDateTime.now().plusHours(2);
		Timestamp scheduledDate = Timestamp.valueOf(now);

		AppointmentDao dao = new AppointmentDao();
		boolean updated = dao.scheduleAppointment(id, scheduledDate);

		response.setContentType("application/json");
		PrintWriter out = response.getWriter();
		out.print("{\"success\": " + updated + ", \"scheduledDate\": \"" + scheduledDate + "\"}");
		out.close();
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

}
