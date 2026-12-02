package CrudOperationLogin.Controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/SendOtp")
public class SendOtp extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		String designation = request.getParameter("designation");
		int otp = (int) (Math.random() * 900000) + 100000;
		
		HttpSession session = request.getSession();
		session.setAttribute("otp", otp);
		session.setAttribute("email", email);
		session.setAttribute("designation", designation);
		
		try {
			SendEmail.Send(email, "Your OTP Code", "Your Password reset Otp is: "+otp);
	        request.setAttribute("msg", "OTP sent successfully to your email.");
	        request.setAttribute("email", email);
	        request.setAttribute("designation", designation);
	        request.setAttribute("showOtp", "true");
	        } catch (Exception e) {
	            request.setAttribute("error", "Failed to send OTP. Try again.");
	        }
		
		RequestDispatcher rd = request.getRequestDispatcher("Reset.jsp");
		rd.forward(request, response);
	}

}
