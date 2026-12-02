package CrudOperationLogin.Controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import CrudOperationLogin.Model.Appointment.AppointmentDao;

@WebServlet("/ScheduleAppointment")
public class ScheduleAppointment extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public ScheduleAppointment() {
        super();
        // TODO Auto-generated constructor stub
    }
    private Gson gson = new Gson();

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		 response.setContentType("application/json");
		 PrintWriter out = response.getWriter();
	        Map<String, Object> jsonResponse = new HashMap<>();

		 try {
			 int aptmnt_Id = Integer.parseInt(request.getParameter("Aptmnt_Id"));
			 StringBuilder sb = new StringBuilder();
	            BufferedReader reader = request.getReader();
	            String line;
	            while ((line = reader.readLine()) != null) {
	                sb.append(line);
	            }
	            JsonObject jsonData = gson.fromJson(sb.toString(), JsonObject.class);
	            String scheduledDateStr = jsonData.get("scheduledDate").getAsString();
	            Instant instant = Instant.parse(scheduledDateStr);
	            Timestamp scheduledDate = Timestamp.from(instant);
	            AppointmentDao dao = new AppointmentDao();
	            int rows = dao.scheduleAppointmentByTeacher(aptmnt_Id, scheduledDate);
	            if (rows > 0) {
	            	 jsonResponse.put("success", true);
	            	 jsonResponse.put("scheduledDate", scheduledDate.toString());
	            	 jsonResponse.put("message", "Appointment scheduled successfully!");
	            } else {
	                jsonResponse.put("success", false);
	                jsonResponse.put("message", "No appointment found with this ID.");

	            }

		} catch (Exception e) {
			 e.printStackTrace();
	         jsonResponse.put("success", false);
	         jsonResponse.put("message", "Error: " + e.getMessage());
        } 
		 out.print(gson.toJson(jsonResponse));
	     out.flush();

	}

}
