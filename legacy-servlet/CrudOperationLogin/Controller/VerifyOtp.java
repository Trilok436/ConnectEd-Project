package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet implementation class VerifyOtp
 */
@WebServlet("/VerifyOtp")
public class VerifyOtp extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String userOtp = request.getParameter("otp");
		
		HttpSession session = request.getSession();
		int otpGenerated = (int) session.getAttribute("otp");
		String email = (String) session.getAttribute("email");
		String designation = (String) session.getAttribute("designation");
		
		if(String.valueOf(otpGenerated).equals(userOtp)) {
			request.setAttribute("email", email);
			request.setAttribute("designation", designation);
			request.getRequestDispatcher("Update.jsp").forward(request, response);
		}else {
			 request.setAttribute("error", "Invalid OTP! Please try again.");
	         request.setAttribute("showOtp", "true");
	         request.setAttribute("email", email);
	         request.getRequestDispatcher("Reset.jsp").forward(request, response);

		}
	}

}
