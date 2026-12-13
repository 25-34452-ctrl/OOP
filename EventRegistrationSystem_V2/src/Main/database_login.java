package Main;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;

import java.sql.SQLException;

public class database_login {
	static final private String url = "jdbc:mysql://localhost:3306/event_registration_system";
	static final private String username = "root";
	static final private String password = "gerard123";
	
	
	public static void CreateTable() {
		String sqlTable = """
				CREATE TABLE IF NOT EXISTS event_registration(
				full_name VARCHAR(50) NOT NULL,
				attendee_pass VARCHAR(50) NOT NULL
				)
				""";
		try(
				Connection conn = DriverManager.getConnection(url, username, password);
				Statement stmt = conn.createStatement();
			)
		{
			stmt.execute(sqlTable);
			System.out.println("Create table successfully!");
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
	
	public static void LoginBase(String name, String pass) {
		String sqlInsert = "INSERT INTO event_registration (full_name, attendee_pass, date) VALUES(?,?, ?)";
		
		try(
				Connection conn = DriverManager.getConnection(url, username, password);
				PreparedStatement pstmt = conn.prepareStatement(sqlInsert);
			)
		{
			pstmt.setString(1, name);
			pstmt.setString(2, pass);
			pstmt.executeUpdate();
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
	
	
	

}
