
package com.placementprep;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/register")
public class UserServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        response.setContentType("text/plain;charset=UTF-8");

        if (name == null || email == null || password == null
                || name.isBlank() || email.isBlank()
                || password.length() < 8) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(
                    "Please enter valid details. Password must be at least 8 characters.");
            return;
        }

        // Hash the password before saving it
        String hashedPassword = BCrypt.hashpw(
                password, BCrypt.gensalt(12));

        String sql = "INSERT INTO users (name, email, password) VALUES (?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name.trim());
            statement.setString(2, email.trim());
            statement.setString(3, hashedPassword);

            statement.executeUpdate();

            response.getWriter().write("Registration successful!");

        } catch (SQLException e) {
            e.printStackTrace();

            if ("23000".equals(e.getSQLState())) {
                response.setStatus(
                        HttpServletResponse.SC_CONFLICT);
                response.getWriter().write(
                        "This email may already be registered.");
            } else {
                response.setStatus(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write(
                        "Registration failed. Please try again.");
            }
        }
    }
}
