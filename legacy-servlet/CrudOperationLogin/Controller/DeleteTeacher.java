package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.google.gson.JsonObject;

import CrudOperationLogin.Model.Teacher.TeacherDao;

/**
 * Servlet implementation class DeleteTeacher
 */
@WebServlet("/DeleteTeacher")
public class DeleteTeacher extends HttpServlet {
	private static final long serialVersionUID = 1L;
     
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		String idParam = request.getParameter("id");
		JsonObject json = new JsonObject();
		try {
			int id = Integer.parseInt(idParam);
			TeacherDao dao = new TeacherDao();
			int i = dao.deleteTeacher(id);
			boolean deleted = false;
			if(i != 0) {
				 deleted = true;
			}
			
			json.addProperty("success", deleted);
		} catch (Exception e) {
			json.addProperty("success", false);
		}
		response.getWriter().write(json.toString());
	}

}
