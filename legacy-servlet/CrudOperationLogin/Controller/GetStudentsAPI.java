package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

import com.google.gson.Gson;

import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;

@WebServlet("/GetStudentsAPI")
public class GetStudentsAPI extends HttpServlet {
	private static final long serialVersionUID = 1L;
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 response.setContentType("application/json");
	     response.setCharacterEncoding("UTF-8");
	     try {
	    	 StudentDao dao = new StudentDao();
	    	 List<Student> students = dao.Students();
	    	 String json = new Gson().toJson(students);
	    	 response.getWriter().write(json);
			
		} catch (Exception e) {
			 response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	         response.getWriter().write("{\"error\": \"Database error occurred.\"}");
	         e.printStackTrace();
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

}
