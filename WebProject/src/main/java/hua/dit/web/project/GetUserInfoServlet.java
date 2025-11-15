// src/main/java/hua/dit/web/project/GetUserInfoServlet.java
package hua.dit.web.project;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/GetUserInfoServlet")
public class GetUserInfoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false); // Do not create a new session if one doesn't exist

        String username = null;
        if (session != null) {
            username = (String) session.getAttribute("username");
        }

        if (username != null) {
            ServletUtil.sendResponseData(new UserInfoResponse(username), response);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401 Unauthorized
            ServletUtil.sendResponseData(new MessageResponse("User not logged in."), response);
        }
    }

    private static class UserInfoResponse {
        private String username;
        public UserInfoResponse(String username) { this.username = username; }
        public String getUsername() { return username; }
    }

    private static class MessageResponse {
        private String message;
        public MessageResponse(String message) { this.message = message; }
        public String getMessage() { return message; }
    }
}