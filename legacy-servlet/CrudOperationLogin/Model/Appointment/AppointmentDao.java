package CrudOperationLogin.Model.Appointment;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;



public class AppointmentDao {
	private final String DRIVER = "com.mysql.cj.jdbc.Driver";
	private final String URL = "jdbc:mysql://localhost:3306/connected";
	private final String USERNAME = "root";
	private final String PASSWORD = "Root";

	public Connection getConnection() {
		Connection con = null;
		try {
			Class.forName(DRIVER);
			con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
		} catch (ClassNotFoundException | SQLException e) {
			e.printStackTrace();
		}
		return con;
	}

	public List<Appointment> getAllAppointments(String email) {
		List<Appointment> ad = new ArrayList<Appointment>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from appointment where teacher_Email = ?");
			pst.setString(1, email);
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ad.add( new Appointment(
				rs.getInt("Aptmnt_Id"),
				rs.getString("topic"),
				rs.getString("student_Email"),
				rs.getString("teacher_Email"),
				rs.getString("status"),
				rs.getTimestamp("scheduled_date")));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad;
	}
	public boolean scheduleAppointment(int id, Timestamp scheduled_Date) {
		boolean i = false;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update appointment set status = 'scheduled', scheduled_date = ? where Aptmnt_Id = ?");
			pst.setTimestamp(1, scheduled_Date);
			pst.setInt(2, id);
			return pst.executeUpdate() > 0;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}
	public int totalAppointment() {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM appointment");
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				i = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public List<Appointment> Appointments(){
		List<Appointment> ls = new ArrayList<Appointment>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from Appointment");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ls.add( new Appointment (rs.getInt("Aptmnt_Id"), rs.getString("topic"), rs.getString("student_Email"), rs.getString("teacher_Email"), rs.getString("status"),rs.getTimestamp("created_at"),rs.getTimestamp("updated_at"), rs.getTimestamp("scheduled_date")));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ls;
	}
	public List<Appointment> getAllStudentApntmt(String email) {
		List<Appointment> ad = new ArrayList<Appointment>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from appointment where student_Email = ?");
			pst.setString(1, email);
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ad.add(new Appointment(rs.getInt("Aptmnt_Id"),
						rs.getString("topic"),
						rs.getString("student_Email"),
						rs.getString("teacher_Email"),
						rs.getString("status"),
						rs.getTimestamp("scheduled_date")));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad;
	}
	public int setAppointment(Appointment apt) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("insert into appointment(topic,student_Email, teacher_Email ) values(?, ?, ?)");
			pst.setString(1, apt.getTopic());
			pst.setString(2, apt.getSt_Email());
			pst.setString(3, apt.getTeacher_email());
			i = pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public int scheduleAppointmentByTeacher(int id, Timestamp scheduled_Date) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update appointment set status = 'scheduled', scheduled_date = ? where Aptmnt_Id = ?");
			pst.setTimestamp(1, scheduled_Date);
			pst.setInt(2, id);
			i =  pst.executeUpdate() ;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}
	public int deleteAppointment(int id) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("delete from appointment where Aptmnt_Id = ?");
			pst.setInt(1, id);
			i =  pst.executeUpdate() ;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}
}
