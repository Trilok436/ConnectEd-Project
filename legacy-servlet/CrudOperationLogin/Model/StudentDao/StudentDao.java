package CrudOperationLogin.Model.StudentDao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class StudentDao {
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

	public Student detail(String email) {
		Student st = null;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from student where email = ?");
			pst.setString(1, email);
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				st = new Student(rs.getString("name"), rs.getString("email"), rs.getString("contact"), rs.getString("password"), rs.getString("department"), rs.getString("course"),rs.getInt("year"),rs.getInt("age"),rs.getString("address"),rs.getString("status"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return st;
	}
	public int register(Student st) {
			int i = 0;
			try {
				Connection con = getConnection();
				PreparedStatement pst = con.prepareStatement("insert into student(Id, name, email, contact, password, department, course, year, age, address) values(?, ?, ?, ?, ?, ?, ? ,?, ?, ?)");
				pst.setInt(1, st.getId());
				pst.setString(2, st.getName());
				pst.setString(3, st.getEmail());
				pst.setString(4, st.getContact());
				pst.setString(5, st.getPassword());
				pst.setString(6, st.getDepartment());
				pst.setString(7, st.getCourse());
				pst.setInt(8, st.getYear());
				pst.setInt(9, st.getAge());
				pst.setString(10, st.getAddress());
				i = pst.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			}
			return i;
	}
	public int passwordUpdate(String email, String hashpass) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update student set password = ? where email = ?");
			pst.setString(1,hashpass );
			pst.setString(2, email);
			i = pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public int totalStudent() {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("SELECT COUNT(*) FROM Student");
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				i = rs.getInt("COUNT(*)");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	public List<Student> pendingStudents(){
		List<Student> ls = new ArrayList<Student>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from student where status = 'Pending'");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ls.add(new Student(rs.getInt("Id"), rs.getString("name"), rs.getString("email"), rs.getString("contact"), rs.getString("department"), rs.getString("course"), rs.getInt("year"), rs.getInt("age"),rs.getString("address"), rs.getString("status")));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ls;
	}
	public List<Student> Students(){
		List<Student> ls = new ArrayList<Student>();
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from student");
			ResultSet rs = pst.executeQuery();
			while(rs.next()) {
				ls.add(new Student(rs.getInt("Id"), rs.getString("name"), rs.getString("email"), rs.getString("contact"), rs.getString("department"), rs.getString("course"), rs.getInt("year"), rs.getInt("age"),rs.getString("address"), rs.getString("status")));
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ls;
	}
	public boolean approveStudent(int studentId){
		boolean flag = false;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update student set status = 'approved' where id = ?");
			pst.setInt(1,studentId );
			int i = pst.executeUpdate();
			if(i!=0) {
				flag = true;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			 return  false;
		}
		return flag;
	}

public int deleteStudent(int id) {
	int i = 0;
	try {
		Connection con = getConnection();
		PreparedStatement pst = con.prepareStatement("delete from student where id = ?");
		pst.setInt(1,id);
		System.out.println(id);
		i = pst.executeUpdate();
	} catch (SQLException e) {
		e.printStackTrace();
	}
	return i;
}

}