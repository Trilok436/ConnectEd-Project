package CrudOperationLogin.Controller;

import java.io.IOException;

import org.mindrot.jbcrypt.BCrypt;

import CrudOperationLogin.Model.Admin.Admin;
import CrudOperationLogin.Model.Admin.AdminDao;
import CrudOperationLogin.Model.StudentDao.Student;
import CrudOperationLogin.Model.StudentDao.StudentDao;
import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/loggin")
public class Login extends HttpServlet {
	private static final long serialVersionUID = 1L;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if(session == null || session.getAttribute("User") == null) {
			response.sendRedirect(request.getContextPath()+"/UniversalLogin.jsp");
			return;
		}
		
	}
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email=request.getParameter("email");
	  	String password=request.getParameter("password");
	  	String designation=request.getParameter("designation");
		if(designation.equals("student")){
	  		StudentDao dao=new StudentDao();
	  		Student st=dao.detail(email);
	  		if(st!=null){
	  			if(BCrypt.checkpw(password,st.getPassword())){
	  				if(st.getStatus().equals("Approved")){
	  					HttpSession session=request.getSession();
	  					session.setAttribute("User",st.getEmail());
	  					request.setAttribute("hello","Congrats...!! Your password has been changed..");
	  					RequestDispatcher rd=request.getRequestDispatcher("/Students/StudentDashboard.jsp");
	  					rd.forward(request,response);
	  				}else{
	  					HttpSession session=request.getSession();
	  					session.setAttribute("User",st);
	  					RequestDispatcher rd=request.getRequestDispatcher("/Students/Status.jsp");
	  					rd.forward(request,response);
	  				}
	  			}else{
	  				request.setAttribute("msg","Forgotten Password!!");
	  				RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
	  				rd.forward(request,response);
	  			}
	  		}else{
	  			request.setAttribute("notvalid","This account not exists... !!");
	  			RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
	  			rd.forward(request,response);
	  		}
	  	}else if(designation.equals("teacher")){
	  		TeacherDao dao=new TeacherDao();
	  		Teacher tc=dao.detail(email);
	  		if(tc!=null){
	  			if(BCrypt.checkpw(password,tc.getPassword())){
	  				HttpSession session=request.getSession();
	  				session.setAttribute("User", tc);
					RequestDispatcher rd=request.getRequestDispatcher("/Teacher/TeacherDashBoard.jsp");
					rd.forward(request,response);
	  			}else{
					request.setAttribute("msg","Forgotten Password!!");
					RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
					rd.forward(request,response);
				}
			}else{
					request.setAttribute("notvalid","This account not exists... !!");
					RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
					rd.forward(request,response);
				}
		}else if(designation.equals("admin")){
			AdminDao dao=new AdminDao();
			Admin ad=dao.detail(email);
			if(ad!=null){
				if(BCrypt.checkpw(password,ad.getPassword())){
					HttpSession session=request.getSession();
					session.setAttribute("User",ad);
					response.sendRedirect(request.getContextPath()+"/Admin/Dashboard.jsp");
					return;
				}else{
						request.setAttribute("msg","Forgotten Password!!");
						RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");
						rd.forward(request,response);
						}
			}else{
				request.setAttribute("notvalid","This account not exists... !!");
				}
			RequestDispatcher rd=request.getRequestDispatcher("UniversalLogin.jsp");rd.forward(request,response);
			}
	}
}
