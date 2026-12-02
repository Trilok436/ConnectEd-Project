package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

import org.mindrot.jbcrypt.BCrypt;

import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;

@WebServlet("/registerr")
public class RegisterationPage extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public RegisterationPage() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String name = request.getParameter("name");
		String contact = request.getParameter("contact");
		int studentId =Integer.parseInt(request.getParameter("studentId"));
		int age = Integer.parseInt(request.getParameter("age"));
		String address = request.getParameter("address");
		String course = request.getParameter("program");
		String department = request.getParameter("department");
		int year = Integer.parseInt(request.getParameter("year"));
		String hashPassword = BCrypt.hashpw(password,BCrypt.gensalt());
		String status = "pending";
		Student st = new Student(studentId, name, email, contact, hashPassword, department, course, year, age, address, status);
		StudentDao dao = new StudentDao();
		int i = dao.register(st);
		if(i != 0) {
			HttpSession session = request.getSession();
			session.setAttribute("user", st);
			response.sendRedirect(request.getContextPath()+"/Students/Status.jsp");
		}else {
			request.setAttribute("error","Technical Issue");
			RequestDispatcher rd=request.getRequestDispatcher(request.getContextPath() + "/Students/RegisterationPage.jsp");
			rd.forward(request,response);
		}

	}

}
