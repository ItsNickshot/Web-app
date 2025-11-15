// src/main/java/hua/dit/web/project/SendMessageServlet.java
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

@WebServlet("/SendMessageServlet")
public class SendMessageServlet extends HttpServlet {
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

        HttpSession session = request.getSession(false); // Get existing session, don't create new
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
            ServletUtil.sendResponseData(new MessageResponse("User not logged in."), response);
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");

        MessageData data = ServletUtil.getRequestData(MessageData.class, request);

        if (data == null || data.getTopicId() == null || data.getMessage() == null || data.getMessage().trim().isEmpty()) {
            ServletUtil.sendResponseData(new MessageResponse("Invalid input data."), response);
            return;
        }

        Integer topicId = data.getTopicId();
        String messageContent = data.getMessage().trim();

        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)) {
            // SQL-1: INSERT INTO messages VALUES (null, ?, ?, ?, null);
            String insertSql = "INSERT INTO messages (topic_id, user_id, msg, date_sent) VALUES (?, ?, ?, NOW())";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, topicId);
                insertStmt.setInt(2, userId);
                insertStmt.setString(3, messageContent);
                insertStmt.executeUpdate();
            }

            // SQL-2: SELECT count(*) FROM messages WHERE topic_id = ?
            String countSql = "SELECT count(*) FROM messages WHERE topic_id = ?";
            int totalMessages = 0;
            try (PreparedStatement countStmt = conn.prepareStatement(countSql)) {
                countStmt.setInt(1, topicId);
                try (ResultSet rs = countStmt.executeQuery()) {
                    if (rs.next()) {
                        totalMessages = rs.getInt(1);
                    }
                }
            }
            ServletUtil.sendResponseData(new SendMessageResponse("Message sent successfully!", totalMessages), response);

        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            ServletUtil.sendResponseData(new MessageResponse("Database error during message submission."), response);
        }
    }

    private static class MessageData {
        private Integer topicId;
        private String message;

        public Integer getTopicId() { return topicId; }
        public String getMessage() { return message; }
    }

    private static class SendMessageResponse {
        private String message;
        private int totalMessages;
        public SendMessageResponse(String message, int totalMessages) {
            this.message = message;
            this.totalMessages = totalMessages;
        }
        public String getMessage() { return message; }
        public int getTotalMessages() { return totalMessages; }
    }

    private static class MessageResponse { // Reused from other servlets for consistent error messages
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}