package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import CrudOperationLogin.Model.StudentDao.StudentDao;

@WebServlet("/ApproveStudent")
public class ApproveStudentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public ApproveStudentServlet() {
        super();
    }


	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("application/json");
		try {
			// 1. Get the student ID from the request
            int studentId = Integer.parseInt(request.getParameter("id"));
            // 2. Call the DAO to update the status
            StudentDao studentDao = new StudentDao();
            boolean success = studentDao.approveStudent(studentId); // You'll need to create this method
         // 3. Send back a JSON response
            if (success) {
                response.getWriter().write("{\"success\": true}");
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"Failed to approve student.\"}");
            }

		} catch (Exception e) {
			 response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
	         response.getWriter().write("{\"success\": false, \"message\": \"" + e.getMessage() + "\"}");
	         e.printStackTrace();

		}
	}

}
