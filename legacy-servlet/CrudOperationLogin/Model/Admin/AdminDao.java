package CrudOperationLogin.Model.Admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;



public class AdminDao {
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

	public Admin detail(String email) {
		Admin ad = null;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("select * from Admin where email = ?");
			pst.setString(1, email);
			ResultSet rs = pst.executeQuery();
			if(rs.next()) {
				ad = new Admin(rs.getInt("Id"),rs.getString("name"), rs.getString("password"), rs.getString("email") , rs.getString("contact"), rs.getString("photoUrl"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad;
	}
	
	public int passwordUpdate(String email, String hashpass) {
		int i = 0;
		try {
			Connection con = getConnection();
			PreparedStatement pst = con.prepareStatement("update Admin set password = ? where email = ?");
			pst.setString(1,hashpass );
			pst.setString(2, email);
			i = pst.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return i;
	}
	

}
