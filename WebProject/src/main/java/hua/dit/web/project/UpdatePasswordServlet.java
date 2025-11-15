// src/main/java/hua/dit/web/project/UpdatePasswordServlet.java
package hua.dit.web.project;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/UpdatePasswordServlet")
public class UpdatePasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Database connection details
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/projectdb";
    private static final String DB_USER = "root"; // Or your database user
    private static final String DB_PASSWORD = "webproject"; // Or your database password

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("JDBC Driver not found", e);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Use ServletUtil to get request data
        PasswordUpdateData data = ServletUtil.getRequestData(PasswordUpdateData.class, request);

        if (data == null || data.getUsername() == null || data.getOldPassword() == null || data.getNewPassword() == null) {
            ServletUtil.sendResponseData(new MessageResponse("Invalid input data."), response);
            return;
        }

        String username = data.getUsername();
        String oldPassword = data.getOldPassword();
        String newPassword = data.getNewPassword();

        // Hash the old and new passwords
        String oldPasswordHash = Util.getHash256(oldPassword);
        String newPasswordHash = Util.getHash256(newPassword);


        
        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)) {
           // SQL: UPDATE users SET upasshash = ? WHERE uname = ? AND upasshash = ?
            String sql = "UPDATE users SET upasshash = ? WHERE uname = ? AND upasshash = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, newPasswordHash); // Ο νέος hashed κωδικός
                stmt.setString(2, username);       // Το username
                stmt.setString(3, oldPasswordHash); // Ο παλιός hashed κωδικός

                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    ServletUtil.sendResponseData(new MessageResponse("Password updated successfully!"), response);
                } else {
                    // This could mean username/old password was incorrect or new password was same as old (though client-side handles this)
                    ServletUtil.sendResponseData(new MessageResponse("Failed to update password. Check your username and existing password."), response);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            ServletUtil.sendResponseData(new MessageResponse("Database error during password update."), response);
        }
    }

    // Helper classes for JSON serialization/deserialization
    private static class PasswordUpdateData {
        private String username;
        private String oldPassword;
        private String newPassword;

        public String getUsername() { return username; }
        public String getOldPassword() { return oldPassword; }
        public String getNewPassword() { return newPassword; }
    }

    private static class MessageResponse {
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}