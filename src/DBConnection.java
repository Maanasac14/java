/*
 * MySQL Setup for JavaFixer:
 *   CREATE DATABASE javafixer_db;
 *   USE javafixer_db;
 *   CREATE TABLE error_solutions (
 *       id INT AUTO_INCREMENT PRIMARY KEY,
 *       error_name VARCHAR(255) UNIQUE NOT NULL,
 *       solution_text TEXT NOT NULL
 *   );
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/javafixer_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return con;
    }
}
