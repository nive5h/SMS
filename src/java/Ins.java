import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/Ins")
public class Ins extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Session guard
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("index.html");
            return;
        }

        String dbAction = request.getParameter("dbAction");

        if ("insert".equals(dbAction)) {
            String uname = request.getParameter("uname");
            String rno   = request.getParameter("rno");
            String dept  = request.getParameter("dept");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");

            // Basic validation
            if (uname == null || uname.trim().isEmpty() ||
                rno   == null || rno.trim().isEmpty()   ||
                dept  == null || dept.trim().isEmpty()) {
                response.sendRedirect("Info?action=Add+Student&err=1");
                return;
            }

            try {
                Class.forName("oracle.jdbc.driver.OracleDriver");
                Connection con = DriverManager.getConnection(
                        "jdbc:oracle:thin:@localhost:1521:xe", "system", "system");

                // Check duplicate roll number
                PreparedStatement checkPs = con.prepareStatement(
                        "SELECT COUNT(*) FROM students WHERE rno = ?");
                checkPs.setString(1, rno.trim());
                ResultSet checkRs = checkPs.executeQuery();
                checkRs.next();
                if (checkRs.getInt(1) > 0) {
                    con.close();
                    response.sendRedirect("Info?action=Add+Student&dup=1");
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO students (uname, rno, dept, email, phone) VALUES (?, ?, ?, ?, ?)");
                ps.setString(1, uname.trim());
                ps.setString(2, rno.trim());
                ps.setString(3, dept.trim());
                ps.setString(4, email  != null ? email.trim()  : "");
                ps.setString(5, phone  != null ? phone.trim()  : "");
                ps.executeUpdate();
                con.close();

                response.sendRedirect("Info?action=Add+Student&success=1");

            } catch (Exception e) {
                response.sendRedirect("Info?action=Add+Student&err=1");
            }
        } else {
            response.sendRedirect("Dashboard");
        }
    }
}