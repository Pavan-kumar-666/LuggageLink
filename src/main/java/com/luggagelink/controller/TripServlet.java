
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

@WebServlet("/TripServlet")
public class TripServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        String busNumber = request.getParameter("busNumber");
        String source = request.getParameter("source");
        String destination = request.getParameter("destination");
        String journeyDate = request.getParameter("journeyDate");
        String departureTime = request.getParameter("departureTime");

        int userId = (Integer) session.getAttribute("userId");

        String sql = "INSERT INTO trips "
                + "(bus_number, source, destination, journey_date, departure_time, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, busNumber);
            ps.setString(2, source);
            ps.setString(3, destination);
            ps.setString(4, journeyDate);
            ps.setString(5, departureTime);
            ps.setInt(6, userId);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.sendRedirect("trip.html?success=1");
            } else {
                response.sendRedirect("trip.html?error=1");
            }

        } catch (Exception e) {
            throw new ServletException("Unable to create trip.", e);
        }
    }
}
