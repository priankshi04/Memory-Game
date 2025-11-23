import java.sql.*;
import java.io.*;
import java.nio.file.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "memoryflip";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "IndiGo@6e";
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL + DB_NAME, USERNAME, PASSWORD);
    }
    
    public static void initializeDatabase() {
        try {
            // First create database if not exists
            try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            }
            
            // Then create tables
            try (Connection conn = getConnection()) {
                executeSQLFile(conn, "database_setup.sql");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private static void executeSQLFile(Connection conn, String filename) {
        try {
            String content = Files.readString(Paths.get(filename));
            String[] statements = content.split(";");
            
            Statement stmt = conn.createStatement();
            for (String sql : statements) {
                sql = sql.trim();
                if (!sql.isEmpty() && !sql.startsWith("--") && !sql.startsWith("CREATE DATABASE") && !sql.startsWith("USE")) {
                    stmt.executeUpdate(sql);
                }
            }
        } catch (Exception e) {
            // Fallback to manual table creation
            try {
                Statement stmt = conn.createStatement();
                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(50) UNIQUE NOT NULL,
                        password VARCHAR(100) NOT NULL,
                        highest_score INT DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
                
                stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS game_sessions (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        user_id INT,
                        score INT NOT NULL,
                        time_taken INT NOT NULL,
                        completed BOOLEAN DEFAULT FALSE,
                        played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                    )
                    """);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}