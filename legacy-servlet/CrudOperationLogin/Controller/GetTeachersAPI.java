package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;

import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;

/**
 * Servlet implementation class ManageTeachers
 */
@WebServlet("/ManageTeachers")
public class GetTeachersAPI extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json");
	    response.setCharacterEncoding("UTF-8");
		try {
			TeacherDao dao = new TeacherDao();
			List<Teacher> list = dao.teachers();
			String json = new Gson().toJson(list);
			response.getWriter().write(json);
			
		} catch (Exception e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	        response.getWriter().write("{\"error\": \"Database error occurred.\"}");
	        e.printStackTrace();
		}
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}
}
