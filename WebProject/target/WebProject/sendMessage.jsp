<%-- sendMessage.jsp --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*, java.util.List, java.util.ArrayList" %>
<%
    // Ensure user is logged in
    Integer userId = (Integer) session.getAttribute("userId");
    if (userId == null) {
        response.sendRedirect("login.html");
        return;
    }

    // Database connection details
    String JDBC_URL = "jdbc:mysql://localhost:3306/projectdb";
    String DB_USER = "root"; // Or your database user
    String DB_PASSWORD = "webproject"; // Or your database password

    List<Topic> topics = new ArrayList<>();
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection conn = DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD)) {
            // SQL: SELECT * FROM topics ORDER BY id
            String sql = "SELECT id, name FROM topics ORDER BY id";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        topics.add(new Topic(rs.getInt("id"), rs.getString("name")));
                    }
                }
            }
        }
    } catch (ClassNotFoundException e) {
        throw new ServletException("JDBC Driver not found", e);
    } catch (SQLException e) {
        throw new ServletException("Database error during topic retrieval", e);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Send a Message</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="container">
        <h2>Send a Message</h2>
        <form id="sendMessageForm">
            <div class="form-group">
                <label for="topic">Select Topic:</label>
                <select id="topic" name="topicId" required>
                    <% if (topics.isEmpty()) { %>
                        <option value="">No topics available. Create one first!</option>
                    <% } else { %>
                        <option value="">-- Select a Topic --</option>
                        <% for (Topic topic : topics) { %>
                            <option value="<%= topic.getId() %>"><%= topic.getName() %></option>
                        <% } %>
                    <% } %>
                </select>
            </div>
            <div class="form-group">
                <label for="messageContent">Message:</label>
                <textarea id="messageContent" name="message" rows="5" maxlength="256" required></textarea>
            </div>
            <button type="submit">Send Message</button>
            <p id="message" class="error-message"></p>
        </form>
        <p><a href="mainMenu.html">Back to Main Menu</a></p>
    </div>
    <script>
        document.addEventListener('DOMContentLoaded', () => {
            const form = document.getElementById('sendMessageForm');
            const topicSelect = document.getElementById('topic');
            const messageContentInput = document.getElementById('messageContent');
            const messageDiv = document.getElementById('message');

            form.addEventListener('submit', async (event) => {
                event.preventDefault();

                const topicId = topicSelect.value;
                const messageContent = messageContentInput.value.trim();

                messageDiv.textContent = '';
                messageDiv.classList.remove('success-message', 'error-message');

                if (!topicId) {
                    messageDiv.textContent = 'Please select a topic.';
                    messageDiv.classList.add('error-message');
                    return;
                }
                if (!messageContent) {
                    messageDiv.textContent = 'Message content cannot be empty.';
                    messageDiv.classList.add('error-message');
                    return;
                }

                try {
                    const response = await fetch('/WebProject/SendMessageServlet', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({
                            topicId: parseInt(topicId),
                            message: messageContent
                        })
                    });

                    const result = await response.json();

                    if (response.ok) {
                        messageDiv.textContent = result.message + ' Total messages for this topic: ' + result.totalMessages;
                        messageDiv.classList.add('success-message');
                        form.reset(); // Clear form on success
                    } else {
                        messageDiv.textContent = result.message || 'Failed to send message.';
                        messageDiv.classList.add('error-message');
                    }
                } catch (error) {
                    console.error('Error:', error);
                    messageDiv.textContent = 'An error occurred while sending the message.';
                    messageDiv.classList.add('error-message');
                }
            });
        });
    </script>
</body>
</html>
<%!
    // Helper class for Topic
    private static class Topic {
        private int id;
        private String name;

        public Topic(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public int getId() { return id; }
        public String getName() { return name; }
    }
%>