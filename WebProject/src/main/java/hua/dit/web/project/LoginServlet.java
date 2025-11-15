// src/main/java/hua/dit/web/project/LoginServlet.java
package hua.dit.web.project;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/projectdb";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "webproject";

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

        LoginData data = ServletUtil.getRequestData(LoginData.class, request);

        if (data == null || data.getUsername() == null || data.getPassword() == null) {
            ServletUtil.sendResponseData(new MessageResponse("Invalid input data."), response);
            return;
        }

        String username = data.getUsername();
        String password = data.getPassword();
        String passwordHash = Util.getHash256(password);

        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)) {
            // SQL: SELECT id FROM users WHERE uname = ? AND upasshash = ?
            String sql = "SELECT id FROM users WHERE uname = ? AND upasshash = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, passwordHash);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int userId = rs.getInt("id");
                        HttpSession session = request.getSession();
                        session.setAttribute("userId", userId);
                        session.setAttribute("username", username);
                        ServletUtil.sendResponseData(new MessageResponse("Login successful!"), response);
                    } else {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
                        ServletUtil.sendResponseData(new MessageResponse("Invalid username or password."), response);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR); // 500 Internal Server Error
            ServletUtil.sendResponseData(new MessageResponse("Database error during login."), response);
        }
    }

    // Helper classes for JSON serialization/deserialization
    private static class LoginData {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public String getPassword() { return password; }
    }

    private static class MessageResponse {
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}