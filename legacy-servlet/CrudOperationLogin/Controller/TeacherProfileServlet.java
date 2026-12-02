package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;

/**
 * Servlet implementation class TeacherProfileServlet
 */
@WebServlet("/TeacherProfileServlet")
public class TeacherProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
      
    public TeacherProfileServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.getWriter().append("Served at: ").append(request.getContextPath());
		 int teacherId = Integer.parseInt(request.getParameter("id"));
		 Teacher teacher = null;
		 System.out.println(teacherId);
		 try {
			TeacherDao dao = new TeacherDao();
			 teacher = dao.getById(teacherId);
		} catch (Exception e) {
			e.printStackTrace();
		}
		 if (teacher != null) {
             request.setAttribute("teacherDetails", teacher);
             RequestDispatcher dispatcher = request.getRequestDispatcher("/Students/SearchedTeacher.jsp");
             dispatcher.forward(request, response);
         } else {
             response.sendRedirect("studentDashboard.jsp?error=TeacherNotFound");
         }

	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
