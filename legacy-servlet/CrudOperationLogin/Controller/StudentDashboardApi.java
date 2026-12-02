package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.Gson;

import CrudOperationLogin.Model.Appointment.AppointmentDao;
import CrudOperationLogin.Model.StudentDao.StudentDashboardDTO;
import CrudOperationLogin.Model.Teacher.TeacherDao;

@WebServlet("/StudentDashboardApi")
public class StudentDashboardApi extends HttpServlet {
	private static final long serialVersionUID = 1L;
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        try {
        	TeacherDao teacherDao = new TeacherDao();
            AppointmentDao apntmtDao = new AppointmentDao();
            StudentDashboardDTO sda = new StudentDashboardDTO();
            sda.setTeacher(teacherDao.stTeacher());
            sda.setAppointment(apntmtDao.getAllStudentApntmt(email));
            String json = new Gson().toJson(sda);
            response.getWriter().write(json);
		} catch (Exception e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	        response.getWriter().write("{\"error\": \"Database error occurred.\"}");
	        e.printStackTrace();
		}
        
	}

}
