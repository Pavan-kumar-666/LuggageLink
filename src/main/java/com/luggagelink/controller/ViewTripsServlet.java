
package com.luggagelink.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.luggagelink.util.DBConnection;

@WebServlet("/ViewTripsServlet")
public class ViewTripsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter();
             Connection con = DBConnection.getConnection()) {

            String sql = "SELECT * FROM trips ORDER BY trip_id DESC";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                out.println("<html><head><title>View Trips</title></head><body>");

                out.println("<h1>Registered Bus Trips</h1>");

                out.println("<table border='1' cellpadding='10'>");
                out.println("<tr>");
                out.println("<th>Trip ID</th>");
                out.println("<th>Bus Number</th>");
                out.println("<th>Source</th>");
                out.println("<th>Destination</th>");
                out.println("<th>Journey Date</th>");
                out.println("<th>Departure Time</th>");
                out.println("</tr>");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    out.println("<tr>");

                    out.println("<td>" + rs.getInt("trip_id") + "</td>");
                    out.println("<td>" + rs.getString("bus_number") + "</td>");
                    out.println("<td>" + rs.getString("source") + "</td>");
                    out.println("<td>" + rs.getString("destination") + "</td>");
                    out.println("<td>" + rs.getDate("journey_date") + "</td>");
                    out.println("<td>" + rs.getTime("departure_time") + "</td>");

                    out.println("</tr>");
                }

                if (!found) {
                    out.println("<tr><td colspan='6'>No trips found.</td></tr>");
                }

                out.println("</table>");

                out.println("<br><a href='trip.html'>Add New Trip</a>");
                out.println("<br><a href='dashboard.html'>Dashboard</a>");

                out.println("</body></html>");
            }

        } catch (Exception e) {
            throw new ServletException("Unable to fetch trips.", e);
        }
    }
}
