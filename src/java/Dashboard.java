import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/Dashboard")
public class Dashboard extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // ── Session guard ──────────────────────────────────────────────────
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("index.html");
            return;
        }

        String loggedUser = (String) session.getAttribute("loggedUser");

        // ── Count students and departments from DB ─────────────────────────
        int totalStudents = 0;
        int totalDepts    = 0;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            Connection con = DriverManager.getConnection(
                    "jdbc:oracle:thin:@localhost:1521:xe", "system", "system");

            Statement st1 = con.createStatement();
            ResultSet rs1 = st1.executeQuery("SELECT COUNT(*) FROM students");
            if (rs1.next()) totalStudents = rs1.getInt(1);

            Statement st2 = con.createStatement();
            ResultSet rs2 = st2.executeQuery("SELECT COUNT(DISTINCT dept) FROM students");
            if (rs2.next()) totalDepts = rs2.getInt(1);

            con.close();
        } catch (Exception e) {
            // counts stay 0 if DB unreachable
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Dashboard - SMS</title>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");

        out.println("<div class='card'>");
        out.println("<h1>Student Management System</h1>");
        out.println("<p class='welcome-text'>Welcome, <strong>" + loggedUser + "</strong>!</p>");

        // Stats
        out.println("<div class='stats-grid'>");
        out.println("<div class='stat-card'>");
        out.println("<div class='stat-number'>" + totalStudents + "</div>");
        out.println("<div class='stat-label'>Total Students</div>");
        out.println("</div>");
        out.println("<div class='stat-card'>");
        out.println("<div class='stat-number purple'>" + totalDepts + "</div>");
        out.println("<div class='stat-label'>Departments</div>");
        out.println("</div>");
        out.println("</div>");

        // Navigation buttons
        out.println("<form action='Info' method='post'>");
        out.println("<button type='submit' name='action' value='Add Student' class='btn btn-block'>Add Student</button>");
        out.println("<button type='submit' name='action' value='View Student' class='btn btn-outline btn-block' style='margin-top:10px;'>View Student Records</button>");
        out.println("</form>");

        out.println("<a href='Logout' class='link'>Logout</a>");
        out.println("</div>");
        out.println("</body></html>");
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException { processRequest(req, resp); }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException { processRequest(req, resp); }
}