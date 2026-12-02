package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;

/**
 * Servlet implementation class StudentProfile
 */
@WebServlet("/Profile")
public class StudentProfile extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.getWriter().append("Served at: ").append(request.getContextPath());
		 HttpSession session = request.getSession(false);
	        if (session == null || session.getAttribute("User") == null) {
	            response.sendRedirect("UniversalLogin.jsp");
	            return;
	        }

	        String email = (String) session.getAttribute("User");
	        System.out.println(email);

	        	StudentDao studentDao = new StudentDao();
	        	Student student = studentDao.detail(email);
	        	request.setAttribute("detail", student);
	        // forward to JSP
	        RequestDispatcher rd = request.getRequestDispatcher("/Students/Profile.jsp");
	        rd.forward(request, response);

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

}
