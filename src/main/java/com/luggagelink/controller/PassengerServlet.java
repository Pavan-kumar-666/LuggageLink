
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

@WebServlet("/PassengerServlet")
public class PassengerServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        int tripId = Integer.parseInt(request.getParameter("tripId"));
        String name = request.getParameter("passengerName");
        String phone = request.getParameter("phone");
        String seat = request.getParameter("seatNumber");

        String sql = "INSERT INTO passengers "
                   + "(trip_id, passenger_name, phone, seat_number) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tripId);
            ps.setString(2, name);
            ps.setString(3, phone);
            ps.setString(4, seat);

            int result = ps.executeUpdate();

            if (result > 0) {
                response.sendRedirect("passenger.html?success=1");
            } else {
                response.sendRedirect("passenger.html?error=1");
            }

        } catch (Exception e) {
            throw new ServletException("Passenger registration failed.", e);
        }
    }
}
