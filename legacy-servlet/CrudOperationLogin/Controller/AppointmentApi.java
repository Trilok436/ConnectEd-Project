package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;

import CrudOperationLogin.Model.Appointment.Appointment;
import CrudOperationLogin.Model.Appointment.AppointmentDao;

@WebServlet("/AppointmentApi")
public class AppointmentApi extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 response.setContentType("application/json");
	        response.setCharacterEncoding("UTF-8");
	        HttpSession session = request.getSession(false);
			   if(session == null || session.getAttribute("User") == null) {
				   response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				   response.getWriter().write("{\"error\":\"Unauthorized access\"}");
				   return;
			   }
			   String email = (String) session.getAttribute("User");
	        AppointmentDao apntmtDao = new AppointmentDao();
	        List<Appointment> appointments = apntmtDao.getAllStudentApntmt(email);
	        String json = new Gson().toJson(appointments);
	        response.getWriter().write(json);
	    }

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
