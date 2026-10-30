
package com.luggagelink.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.luggagelink.util.DBConnection;

@WebServlet("/LuggageServlet")
public class LuggageServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int passengerId = Integer.parseInt(
                request.getParameter("passengerId"));

        String tagId = request.getParameter("tagId");
        String description = request.getParameter("description");

        String sql = "INSERT INTO luggage "
                   + "(passenger_id, tag_id, description) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, passengerId);
            ps.setString(2, tagId);
            ps.setString(3, description);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.sendRedirect("luggage.html?success=1");
            } else {
                response.sendRedirect("luggage.html?error=1");
            }

        } catch (Exception e) {
            throw new ServletException("Luggage registration failed.", e);
        }
    }
}