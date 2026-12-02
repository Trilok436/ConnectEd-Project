package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;

/**
 * Servlet implementation class TeacherSeggestServlet
 */
@WebServlet("/TeacherSuggestServlet")
public class TeacherSuggestServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	class TeacherSuggestion {
        int id;
        String name;
        
        TeacherSuggestion(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public TeacherSuggestServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String query = request.getParameter("query");
		response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

		 if (query == null || query.trim().isEmpty()) {
			 response.getWriter().write("[]");
	            return;
	        }
		 ArrayList<TeacherSuggestion> suggestions = new ArrayList<>();
		 try {
			TeacherDao dao = new TeacherDao();
			ArrayList<Teacher> teachers = dao.suggestedTeacher(query);
			for(Teacher teacher : teachers) {
				suggestions.add(new TeacherSuggestion(teacher.getId(), teacher.getName()));	
			}
		} catch (Exception e) {
			 e.printStackTrace();
			 // Catch other potential errors, like NullPointerException if conn is null
	         response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
	         response.getWriter().write("{\"error\":\"An unexpected error occurred\"}");
	         return;
		}
		 StringBuilder json = new StringBuilder();
		 json.append("[");
		 for (int i = 0; i < suggestions.size(); i++) {
	            TeacherSuggestion ts = suggestions.get(i);
	            json.append("{");
	            json.append("\"id\":").append(ts.id).append(",");
	            String safeName = ts.name.replace("\\", "\\\\").replace("\"", "\\\"");
	            json.append("\"name\":\"").append(safeName).append("\"");
	            json.append("}");
	            if (i < suggestions.size() - 1) {
	                json.append(",");
	            }
	        }
		 json.append("]");
		 response.getWriter().write(json.toString());

    }
	
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		doGet(request, response);
	}

}
