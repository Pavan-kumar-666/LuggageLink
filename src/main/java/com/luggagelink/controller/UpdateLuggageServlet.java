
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

@WebServlet("/UpdateLuggageServlet")
public class UpdateLuggageServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int luggageId = Integer.parseInt(
                request.getParameter("luggageId"));

        String status = request.getParameter("status");

        String sql = "UPDATE luggage SET status = ? WHERE luggage_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, luggageId);

            ps.executeUpdate();

            response.sendRedirect("VerifyLuggageServlet");

        } catch (Exception e) {
            throw new ServletException("Status update failed.", e);
        }
    }
}
