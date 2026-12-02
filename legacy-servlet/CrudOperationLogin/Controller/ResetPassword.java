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

import CrudOperationLogin.Model.Admin.Admin;
import CrudOperationLogin.Model.Admin.AdminDao;
import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;
import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;

@WebServlet("/ResetPassword")
public class ResetPassword extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		String designation = request.getParameter("designation");
		String password = request.getParameter("confirmPassword");
		String hashPassword = BCrypt.hashpw(password, BCrypt.gensalt());
		if(designation.equals("student")){
	  		StudentDao dao=new StudentDao();
	  		int i = dao.passwordUpdate(email, hashPassword);
	  		if(i!=0){
	  			request.setAttribute("email", email);
				RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
	  		}else{
	  			request.setAttribute("notvalid","Technical Issue!! please try again later..");
	  			RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
	  			rd.forward(request,response);
	  		}
	  	}else if(designation.equals("teacher")){
	  		TeacherDao dao=new TeacherDao();
	  		int i =dao.passwordUpdate(email, hashPassword);
			if(i!=0){
				request.setAttribute("email", email);
				RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
				rd.forward(request,response);
				}else{
				request.setAttribute("notvalid","Technical Issue!! please try again later..");
				RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
				rd.forward(request,response);
				}
		}else if(designation.equals("admin")){
			AdminDao dao=new AdminDao();
			int i = dao.passwordUpdate(email, hashPassword);
			if(i!=0){
				request.setAttribute("email", email);
				RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
				rd.forward(request,response);
				}else{
				request.setAttribute("notvalid","Technical Issue!! please try again later..");
				}
			RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");rd.forward(request,response);
			}
	}

}
