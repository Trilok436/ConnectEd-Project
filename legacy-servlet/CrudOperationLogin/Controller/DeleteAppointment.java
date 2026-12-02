package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.JsonObject;

import CrudOperationLogin.Model.Appointment.AppointmentDao;

/**
 * Servlet implementation class DeleteAppointment
 */
@WebServlet("/DeleteAppointment")
public class DeleteAppointment extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        int id = Integer.parseInt(request.getParameter("id"));
        JsonObject json = new JsonObject();
        try {
			AppointmentDao dao = new AppointmentDao();
			int i = dao.deleteAppointment(id);
			boolean deleted = false;
			if(i != 0) {
				deleted = true;
			}
			json.addProperty("success", deleted);
		} catch (Exception e) {
			json.addProperty("success", false);
		}
        response.getWriter().write(json.toString());
	}

}
