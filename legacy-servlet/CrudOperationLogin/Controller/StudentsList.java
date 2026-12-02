package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;

@WebServlet("/Studentslist")
public class StudentsList extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public StudentsList() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 HttpSession session = request.getSession(false);
		   if(session == null || session.getAttribute("User") == null) {
			   response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			   response.getWriter().write("{\"error\":\"Unauthorized access\"}");
			   return;
		   }
		   StudentDao dao = new StudentDao();
		   List<Student> student = dao.Students();
		   request.setAttribute("students", student);
		   RequestDispatcher rd = request.getRequestDispatcher("/Teacher/Students.jsp");
		   rd.forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

}
