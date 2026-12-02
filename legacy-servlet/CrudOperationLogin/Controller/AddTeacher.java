package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.mindrot.jbcrypt.BCrypt;

import CrudOperationLogin.Model.Teacher.Teacher;
import CrudOperationLogin.Model.Teacher.TeacherDao;
@MultipartConfig
@WebServlet("/AddTeacher")
public class AddTeacher extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 	int id = Integer.parseInt(request.getParameter("id"));
		 	String name = request.getParameter("name");
		 	int age = Integer.parseInt(request.getParameter("age"));
	        String experience = request.getParameter("experience");
	        String degree = request.getParameter("degree");
	        String date = request.getParameter("joiningDate");
	        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
	        Date joiningDate = null;
			try {
				joiningDate = sdf.parse(date);
			} catch (ParseException e) {
				e.printStackTrace();
				request.setAttribute("ErrorMessage", "invailid Date Format. please use dd-mm-yyyy");
				request.getRequestDispatcher("/Teacher/AddTeacher").forward(request, response);
			}
	        String password = BCrypt.hashpw(request.getParameter("password"), BCrypt.gensalt());
	        String objective = request.getParameter("objective");
	        String subject = request.getParameter("subject");
	        String email = request.getParameter("email");
	        String contact = request.getParameter("contact");
	        String address = request.getParameter("address");
	        int salary = Integer.parseInt(request.getParameter("salary"));
	        
	        Part photoPart = request.getPart("photo");
	        String imgName = photoPart.getSubmittedFileName();
	        InputStream is = photoPart.getInputStream();
			FileOutputStream fos = new FileOutputStream(
					"C:\\Users\\HP\\eclipse-workspace\\ConnectEdProject\\src\\main\\webapp\\TeacherPhotos\\" + imgName);
			byte[] bt = new byte[is.available()];
			is.read(bt);
			fos.write(bt);
			is.close();
			fos.close();
			Teacher tc = new Teacher(id, name, age, experience, degree, joiningDate, password,  objective,
					 subject,  email,  contact,  imgName,  address,  salary);
			TeacherDao dao = new TeacherDao();
			int i = dao.insert(tc);
			if(i != 0) {
				request.setAttribute("Confirm", tc);
				RequestDispatcher rd = request.getRequestDispatcher("/Admin/Dashboard.jsp");
				rd.forward(request, response);
			}else {
				
			}

	}

}
