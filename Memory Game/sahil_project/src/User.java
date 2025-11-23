import java.sql.*;

public class User {
    private String username;
    private int highestScore;
    
    public User(String username, int highestScore) {
        this.username = username;
        this.highestScore = highestScore;
    }
    
    public static User authenticate(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT username, highest_score FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getString("username"), rs.getInt("highest_score"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public static boolean register(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public void updateHighestScore(int newScore) {
        if (newScore > this.highestScore) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String query = "UPDATE users SET highest_score = ? WHERE username = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, newScore);
                stmt.setString(2, this.username);
                
                stmt.executeUpdate();
                this.highestScore = newScore;
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    public String getUsername() { return username; }
    public int getHighestScore() { return highestScore; }
}