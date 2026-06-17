import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/Info")
public class Info extends HttpServlet {

    // ── DB connection helper ───────────────────────────────────────────────
    private Connection getConnection() throws Exception {
        Class.forName("oracle.jdbc.driver.OracleDriver");
        return DriverManager.getConnection(
                "jdbc:oracle:thin:@localhost:1521:xe", "system", "system");
    }

    // ── Escape HTML to prevent XSS ─────────────────────────────────────────
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Session guard
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            response.sendRedirect("index.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        String rno    = request.getParameter("rno");

        // ── HTML head ─────────────────────────────────────────────────────
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>SMS</title>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");

        // ══════════════════════════════════════════════════════════════════
        //  ADD STUDENT FORM
        // ══════════════════════════════════════════════════════════════════
        if ("Add Student".equals(action)) {
            out.println("<div class='card'>");
            out.println("<h1>Add Student</h1>");

            if ("1".equals(request.getParameter("success"))) {
                out.println("<div class='alert alert-success'>Student added successfully!</div>");
            }
            if ("1".equals(request.getParameter("dup"))) {
                out.println("<div class='alert alert-danger'>Roll number already exists.</div>");
            }
            if ("1".equals(request.getParameter("err"))) {
                out.println("<div class='alert alert-danger'>Database error. Please try again.</div>");
            }

            out.println("<form action='Ins' method='post' autocomplete='off'>");
            out.println("<input type='hidden' name='dbAction' value='insert'>");
            out.println("<div class='field'><label>Full Name</label>");
            out.println("<input type='text' name='uname' placeholder='e.g. Arjun Sharma' required></div>");
            out.println("<div class='field'><label>Roll Number</label>");
            out.println("<input type='text' name='rno' placeholder='e.g. CS2024001' required></div>");
            out.println("<div class='field'><label>Department</label>");
            out.println("<input type='text' name='dept' placeholder='e.g. Computer Science' required></div>");
            out.println("<div class='field'><label>Email</label>");
            out.println("<input type='email' name='email' placeholder='e.g. arjun@college.edu'></div>");
            out.println("<div class='field'><label>Phone</label>");
            out.println("<input type='text' name='phone' placeholder='e.g. 9876543210'></div>");
            out.println("<div class='btn-row'>");
            out.println("<a href='Dashboard' class='btn btn-outline'>Back</a>");
            out.println("<button type='submit' class='btn'>Submit Registration</button>");
            out.println("</div>");
            out.println("</form>");
            out.println("</div>");
        }

        // ══════════════════════════════════════════════════════════════════
        //  VIEW STUDENTS TABLE
        // ══════════════════════════════════════════════════════════════════
        else if ("View Student".equals(action)) {
            out.println("<div class='card card-wide'>");
            out.println("<div class='table-header-row'>");
            out.println("<h2>Student Records</h2>");
            out.println("<a href=\"Info?action=Add+Student\" class='btn'>+ Add New</a>");
            out.println("</div>");

            // Client-side search
            out.println("<div class='search-bar'>");
            out.println("<input type='text' id='searchInput' placeholder='Search by name, roll no, or department...' onkeyup='filterTable()'>");
            out.println("</div>");

            out.println("<div class='table-wrapper'>");
            out.println("<table id='studentTable'>");
            out.println("<thead><tr>");
            out.println("<th>Name</th><th>Roll No</th><th>Department</th><th>Email</th><th>Phone</th><th style='text-align:center;'>Actions</th>");
            out.println("</tr></thead><tbody>");

            try {
                Connection con = getConnection();
                Statement st   = con.createStatement();
                ResultSet rs   = st.executeQuery("SELECT uname, rno, dept, email, phone FROM students ORDER BY uname");
                boolean hasRows = false;
                while (rs.next()) {
                    hasRows = true;
                    String roll = esc(rs.getString("rno"));
                    out.println("<tr>");
                    out.println("<td><strong>" + esc(rs.getString("uname")) + "</strong></td>");
                    out.println("<td><span class='badge'>" + roll + "</span></td>");
                    out.println("<td>" + esc(rs.getString("dept")) + "</td>");
                    out.println("<td>" + esc(rs.getString("email")) + "</td>");
                    out.println("<td>" + esc(rs.getString("phone")) + "</td>");
                    out.println("<td style='text-align:center;white-space:nowrap;'>");
                    out.println("<a href='Info?rno=" + roll + "' class='icon-btn icon-edit' title='Edit'>&#9999;</a>&nbsp;");
                    out.println("<a href='Info?action=Delete&rno=" + roll + "' class='icon-btn icon-del' title='Delete' "
                            + "onclick=\"return confirm('Delete this student record?')\">&#128465;</a>");
                    out.println("</td></tr>");
                }
                if (!hasRows) {
                    out.println("<tr><td colspan='6' style='text-align:center;padding:30px;color:#b2bec3;'>No students found. <a href=\"Info?action=Add+Student\">Add one now.</a></td></tr>");
                }
                con.close();
            } catch (Exception e) {
                out.println("<tr><td colspan='6' style='text-align:center;color:#e74c3c;padding:20px;'>Database error: " + esc(e.getMessage()) + "</td></tr>");
            }

            out.println("</tbody></table>");
            out.println("</div>"); // table-wrapper

            // Client-side filter script
            out.println("<script>");
            out.println("function filterTable() {");
            out.println("  var q = document.getElementById('searchInput').value.toLowerCase();");
            out.println("  var rows = document.getElementById('studentTable').getElementsByTagName('tr');");
            out.println("  for (var i = 1; i < rows.length; i++) {");
            out.println("    var txt = rows[i].innerText.toLowerCase();");
            out.println("    rows[i].style.display = txt.indexOf(q) !== -1 ? '' : 'none';");
            out.println("  }");
            out.println("}");
            out.println("</script>");

            out.println("<a href='Dashboard' class='link'>&larr; Back to Dashboard</a>");
            out.println("</div>");
        }

        // ══════════════════════════════════════════════════════════════════
        //  DELETE STUDENT
        // ══════════════════════════════════════════════════════════════════
        else if ("Delete".equals(action) && rno != null) {
            try {
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE rno = ?");
                ps.setString(1, rno);
                ps.executeUpdate();
                con.close();
            } catch (Exception e) {
                // silently redirect even on error
            }
            response.sendRedirect("Info?action=View+Student");
            return;
        }

        // ══════════════════════════════════════════════════════════════════
        //  EDIT STUDENT FORM  (rno param present, no action)
        // ══════════════════════════════════════════════════════════════════
        else if (rno != null && action == null) {
            out.println("<div class='card'>");
            out.println("<h1>Edit Student</h1>");

            if ("1".equals(request.getParameter("updated"))) {
                out.println("<div class='alert alert-success'>Record updated successfully!</div>");
            }

            try {
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT uname, rno, dept, email, phone FROM students WHERE rno = ?");
                ps.setString(1, rno);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    out.println("<form action='Info' method='post' autocomplete='off'>");
                    out.println("<input type='hidden' name='action' value='UpdateRecord'>");
                    out.println("<div class='field'><label>Roll Number (Read-only)</label>");
                    out.println("<input type='text' name='rno' value='" + esc(rs.getString("rno")) + "' readonly></div>");
                    out.println("<div class='field'><label>Full Name</label>");
                    out.println("<input type='text' name='uname' value='" + esc(rs.getString("uname")) + "' required></div>");
                    out.println("<div class='field'><label>Department</label>");
                    out.println("<input type='text' name='dept' value='" + esc(rs.getString("dept")) + "' required></div>");
                    out.println("<div class='field'><label>Email</label>");
                    out.println("<input type='email' name='email' value='" + esc(rs.getString("email")) + "'></div>");
                    out.println("<div class='field'><label>Phone</label>");
                    out.println("<input type='text' name='phone' value='" + esc(rs.getString("phone")) + "'></div>");
                    out.println("<div class='btn-row'>");
                    out.println("<a href='Info?action=View+Student' class='btn btn-outline'>Cancel</a>");
                    out.println("<button type='submit' class='btn'>Update Record</button>");
                    out.println("</div></form>");
                } else {
                    out.println("<div class='alert alert-danger'>Student not found.</div>");
                }
                con.close();
            } catch (Exception e) {
                out.println("<div class='alert alert-danger'>Database error: " + esc(e.getMessage()) + "</div>");
            }
            out.println("</div>");
        }

        // ══════════════════════════════════════════════════════════════════
        //  UPDATE STUDENT RECORD
        // ══════════════════════════════════════════════════════════════════
        else if ("UpdateRecord".equals(action)) {
            String updRno   = request.getParameter("rno");
            String updName  = request.getParameter("uname");
            String updDept  = request.getParameter("dept");
            String updEmail = request.getParameter("email");
            String updPhone = request.getParameter("phone");
            try {
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE students SET uname=?, dept=?, email=?, phone=? WHERE rno=?");
                ps.setString(1, updName);
                ps.setString(2, updDept);
                ps.setString(3, updEmail);
                ps.setString(4, updPhone);
                ps.setString(5, updRno);
                ps.executeUpdate();
                con.close();
                response.sendRedirect("Info?rno=" + updRno + "&updated=1");
            } catch (Exception e) {
                response.sendRedirect("Info?rno=" + updRno + "&err=1");
            }
            return;
        }

        // ══════════════════════════════════════════════════════════════════
        //  FALLBACK — redirect to dashboard
        // ══════════════════════════════════════════════════════════════════
        else {
            response.sendRedirect("Dashboard");
            return;
        }

        out.println("</body></html>");
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException { processRequest(req, resp); }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException { processRequest(req, resp); }
}