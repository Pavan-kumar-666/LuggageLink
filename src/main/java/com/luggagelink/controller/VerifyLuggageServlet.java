
package com.luggagelink.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.luggagelink.util.DBConnection;

@WebServlet("/VerifyLuggageServlet")
public class VerifyLuggageServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<h1>Luggage Verification</h1>");

        out.println("<form method='post' action='VerifyLuggageServlet'>");
        out.println("Enter Luggage Tag ID: ");
        out.println("<input type='text' name='tagId' required>");
        out.println("<button type='submit'>Search</button>");
        out.println("</form>");
        
        out.println("<br><a href='dashboard.html'>Dashboard</a>");
    }

    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.html");
            return;
        }

        String tagId = request.getParameter("tagId");

        String sql = "SELECT l.luggage_id, l.tag_id, l.description, "
                   + "l.status, p.passenger_name, p.seat_number, "
                   + "t.bus_number, t.source, t.destination "
                   + "FROM luggage l "
                   + "JOIN passengers p ON l.passenger_id = p.passenger_id "
                   + "JOIN trips t ON p.trip_id = t.trip_id "
                   + "WHERE l.tag_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tagId);

            try (ResultSet rs = ps.executeQuery()) {

                response.setContentType("text/html;charset=UTF-8");
                PrintWriter out = response.getWriter();

                out.println("<h1>Luggage Verification Result</h1>");

                if (rs.next()) {

                    out.println("<h3>Passenger: "
                            + rs.getString("passenger_name") + "</h3>");

                    out.println("<p>Seat: "
                            + rs.getString("seat_number") + "</p>");

                    out.println("<p>Bus: "
                            + rs.getString("bus_number") + "</p>");

                    out.println("<p>Route: "
                            + rs.getString("source") + " to "
                            + rs.getString("destination") + "</p>");

                    out.println("<p>Tag ID: "
                            + rs.getString("tag_id") + "</p>");

                    out.println("<p>Current Status: <b>"
                            + rs.getString("status") + "</b></p>");

                    out.println("<form method='post' action='UpdateLuggageServlet'>");

                    out.println("<input type='hidden' name='luggageId' value='"
                            + rs.getInt("luggage_id") + "'>");

                    out.println("<select name='status'>");
                    out.println("<option value='LOADED'>Loaded</option>");
                    out.println("<option value='HANDED_OVER'>Handed Over</option>");
                    out.println("<option value='UNCLAIMED'>Unclaimed</option>");
                    out.println("<option value='DISCREPANCY'>Discrepancy</option>");
                    out.println("</select>");

                    out.println("<button type='submit'>Update Status</button>");
                    out.println("</form>");

                } else {
                    out.println("<h3>No luggage found with this Tag ID.</h3>");
                }

                out.println("<br><a href='VerifyLuggageServlet'>Search Again</a>");
            }

        } catch (Exception e) {
            throw new ServletException("Verification failed.", e);
        }
    }
}
