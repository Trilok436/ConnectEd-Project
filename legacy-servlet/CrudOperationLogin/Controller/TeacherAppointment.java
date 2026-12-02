package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import com.google.gson.Gson;

import CrudOperationLogin.Model.Appointment.Appointment;
import CrudOperationLogin.Model.Appointment.AppointmentDao;
import CrudOperationLogin.Model.Teacher.Teacher;

@WebServlet("/TeacherAppointment")
public class TeacherAppointment extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public TeacherAppointment() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		   response.setContentType("application/json");
		   response.setCharacterEncoding("UTF-8");
		   
		   HttpSession session = request.getSession(false);
		   if(session == null || session.getAttribute("User") == null) {
			   response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			   response.getWriter().write("{\"error\":\"Unauthorized access\"}");
			   return;
		   }
		   Teacher teacher = (Teacher) session.getAttribute("User");
	        // Example: Fetch from DAO
	        AppointmentDao dao = new AppointmentDao();
	        List<Appointment> appointments = dao.getAllAppointments(teacher.getEmail());
	        System.out.println(teacher);
	        System.out.println(teacher.getEmail());
	        for(Appointment s : appointments) {
	        	System.out.println(s.getSt_Email());
	        }

	        // Convert list to JSON
	        Gson gson = new Gson();
	        String json = gson.toJson(appointments);
	        PrintWriter out = response.getWriter();
	        out.print(json);
	        out.flush();

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

}
