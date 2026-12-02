package CrudOperationLogin.Model.Teacher;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;



public class TeacherDao {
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

	public Teacher detail(String email) {
		Teacher st = null;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from teacher where email = ?");
			pst.setString(1, email);
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				st = new Teacher(rs.getInt("Id"),rs.getString("name"),rs.getInt("age") ,rs.getString("experience"),rs.getString("degree"),rs.getDate("joining"), rs.getString("password"), rs.getString("objective"), rs.getString("subject"), rs.getString("email") , rs.getString("contact"), rs.getString("photoUrl"), rs.getString("address"), rs.getInt("salary"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return st;
	}
	public Teacher getById(int Id) {
		Teacher st = null;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from teacher where Id = ?");
			pst.setInt(1, Id);
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				st = new Teacher(rs.getInt("Id"),rs.getString("name") ,rs.getString("experience"),rs.getString("degree"),rs.getDate("joining"), rs.getString("objective"), rs.getString("subject"), rs.getString("email") , rs.getString("contact"), rs.getString("photoUrl"), rs.getString("address"), rs.getInt("salary"),rs.getInt("age"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return st;
	}
	public int passwordUpdate(String email, String hashpass) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update teacher set password = ? where email = ?");
			pst.setString(1,hashpass );
			pst.setString(2, email);
			i = pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public int totalTeacher() {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM Teacher");
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				i = rs.getInt(1);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public List<Teacher> teachers(){
		List<Teacher> ls = new ArrayList<Teacher>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from teacher");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ls.add(new Teacher(rs.getInt("Id"), rs.getString("name"), rs.getInt("age"), rs.getString("experience"), rs.getString("degree"), rs.getDate("joining"), rs.getString("objective"), rs.getString("subject"),rs.getString("email"), rs.getString("contact"), rs.getString("photoUrl"),rs.getString("address"), rs.getInt("salary")));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ls;
	}
	public int insert(Teacher tc) {
		int i = 0;
		java.util.Date oldDate = tc.getJoining();
		LocalDate localdate = oldDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
		
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("insert into teacher (Id, name, age, experience, degree, joining, password, objective, subject, email, contact, photoUrl, address, salary) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
			pst.setInt(1, tc.getId());
			pst.setString(2, tc.getName());
			pst.setInt(3, tc.getAge());
			pst.setString(4, tc.getExperience());
			pst.setString(5, tc.getDegree());
			pst.setDate(6, Date.valueOf(localdate));
			pst.setString(7, tc.getPassword());
			pst.setString(8, tc.getObjective());
			pst.setString(9, tc.getSubject());
			pst.setString(10, tc.getEmail());
			pst.setString(11, tc.getContact());
			pst.setString(12, tc.getPhotoUrl());
			pst.setString(13, tc.getAddress());
			pst.setInt(14, tc.getSalary());
			i =	pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public List<Teacher> stTeacher(){
		List<Teacher> ls = new ArrayList<Teacher>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from teacher");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ls.add(new Teacher(rs.getInt("Id"), rs.getString("name"), rs.getString("experience"), rs.getString("degree"),rs.getDate("joining"), rs.getString("objective"), rs.getString("subject"),rs.getString("email"), rs.getString("contact"), rs.getString("photoUrl")));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ls;
	}
	public ArrayList<Teacher> suggestedTeacher(String query){
		ArrayList<Teacher> ar = new ArrayList<Teacher>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("SELECT Id, name FROM teacher WHERE name LIKE ? LIMIT 10");
			pst.setString(1, query + "%");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ar.add( new Teacher(rs.getInt("Id"), rs.getString("name")));
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		return ar;
	}
	public int deleteTeacher(int id) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("delete from teacher where Id = ?");
			pst.setInt(1,id );
			i = pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
}
