package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.Gson;

import CrudOperationLogin.Model.Admin.AdminDashboardDTO;
import CrudOperationLogin.Model.Appointment.AppointmentDao;
import CrudOperationLogin.Model.StudentDao.StudentDao;
import CrudOperationLogin.Model.Teacher.TeacherDao;

/**
 * Servlet implementation class AdminDashboardApi
 */
@WebServlet("/AdminDashboardApi")
public class AdminDashboardApi extends HttpServlet {
	private static final long serialVersionUID = 1L;
    public AdminDashboardApi() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		  response.setContentType("application/json");
	        response.setCharacterEncoding("UTF-8");

	        try {
	        	 // Initialize DAOs
	            StudentDao studentDao = new StudentDao();
	            TeacherDao teacherDao = new TeacherDao();
	            AppointmentDao apptDao = new AppointmentDao();

	            // Create the DTO to hold all data
	            AdminDashboardDTO dashboardData = new AdminDashboardDTO();

	            // Fetch all data and populate the DTO
	            dashboardData.setTotal_Student(studentDao.totalStudent());
	            dashboardData.setTotal_Teacher(teacherDao.totalTeacher());
	            dashboardData.setTotal_Appointments(apptDao.totalAppointment());
	            dashboardData.setPendingStudents(studentDao.pendingStudents());
	            dashboardData.setTeachers(teacherDao.teachers());
	            dashboardData.setStudents(studentDao.Students());
	            // Convert the DTO to a JSON string and send it
	            String json = new Gson().toJson(dashboardData);
	            response.getWriter().write(json);
			} catch (Exception e) {
				 response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		         response.getWriter().write("{\"error\": \"Database error occurred.\"}");
		         e.printStackTrace();

			}

	}
}
