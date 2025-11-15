// src/main/java/hua/dit/web/project/NewTopicService.java
package hua.dit.web.project;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession; // Add this import statement

@WebServlet("/NewTopicService")
public class NewTopicService extends HttpServlet {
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

        HttpSession session = request.getSession(false); // Check if user is logged in
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            ServletUtil.sendResponseData(new MessageResponse("User not logged in. Please login to create topics."), response);
            return;
        }

        TopicData data = ServletUtil.getRequestData(TopicData.class, request);

        if (data == null || data.getName() == null || data.getName().trim().isEmpty()) {
            ServletUtil.sendResponseData(new MessageResponse("Topic name cannot be empty."), response);
            return;
        }

        String topicName = data.getName().trim();
        String topicDescription = (data.getDescription() != null) ? data.getDescription().trim() : "";

        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)) {
            // SQL: INSERT INTO topics VALUES (null, ?, ?);
            String sql = "INSERT INTO topics (name, description) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, topicName);
                stmt.setString(2, topicDescription);
                stmt.executeUpdate();
            }
            ServletUtil.sendResponseData(new MessageResponse("Topic '" + topicName + "' created successfully!"), response);

        } catch (SQLIntegrityConstraintViolationException e) { // Handle duplicate topic name
            response.setStatus(HttpServletResponse.SC_CONFLICT); // 409 Conflict
            ServletUtil.sendResponseData(new MessageResponse("Topic with this name already exists. Please choose a different name."), response);
        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            ServletUtil.sendResponseData(new MessageResponse("Database error during topic creation."), response);
        }
    }

    private static class TopicData {
        private String name;
        private String description;

        public String getName() { return name; }
        public String getDescription() { return description; }
    }

    private static class MessageResponse { // Reused from other servlets for consistent error messages
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}