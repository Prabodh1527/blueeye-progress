import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AttendanceServlet")
public class AttendanceServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String sessionUser = (String) session.getAttribute("userEmail");

        // Get adminEmail if passed from the User Management 'Attendance' button
        String adminEmail = request.getParameter("adminEmail");

        // Use the adminEmail for viewing if provided, otherwise default to current user
        String targetEmail = (adminEmail != null && !adminEmail.isEmpty()) ? adminEmail : sessionUser;

        String action = request.getParameter("action");
        LocalDate today = LocalDate.now();

        if (sessionUser == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {
            if ("status".equals(action)) {
                PreparedStatement ps = con.prepareStatement("SELECT punch_in, punch_out FROM attendance WHERE user_email=? AND work_date=?");
                ps.setString(1, targetEmail);
                ps.setDate(2, Date.valueOf(today));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    boolean isOut = rs.getTimestamp("punch_out") != null;
                    out.print("{\"punchedIn\": true, \"punchedOut\": " + isOut + "}");
                } else {
                    out.print("{\"punchedIn\": false}");
                }
            }
            else if ("in".equals(action)) {
                // Punching in is restricted to the actual logged-in user
                PreparedStatement ps = con.prepareStatement("INSERT INTO attendance (user_email, work_date, punch_in) VALUES (?, ?, CURRENT_TIMESTAMP)");
                ps.setString(1, sessionUser);
                ps.setDate(2, Date.valueOf(today));
                ps.executeUpdate();
                out.print("{\"success\": true}");
            }
            else if ("out".equals(action)) {
                // Punching out is restricted to the actual logged-in user
                PreparedStatement ps = con.prepareStatement("UPDATE attendance SET punch_out=CURRENT_TIMESTAMP WHERE user_email=? AND work_date=? AND punch_out IS NULL");
                ps.setString(1, sessionUser);
                ps.setDate(2, Date.valueOf(today));
                ps.executeUpdate();
                out.print("{\"success\": true}");
            }
            else if ("stats".equals(action)) {
                PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM attendance WHERE user_email=? AND MONTH(work_date)=?");
                ps.setString(1, targetEmail);
                ps.setInt(2, today.getMonthValue());
                ResultSet rs = ps.executeQuery();
                int present = rs.next() ? rs.getInt(1) : 0;
                out.print("{\"workingDays\": 22, \"present\": " + present + ", \"leaves\": 0}");
            }
            else if ("monthly_status".equals(action)) {
                // Building JSON string manually to avoid Gson dependency
                StringBuilder json = new StringBuilder("{");
                PreparedStatement ps = con.prepareStatement("SELECT DAY(work_date) FROM attendance WHERE user_email=? AND MONTH(work_date)=?");
                ps.setString(1, targetEmail);
                ps.setInt(2, today.getMonthValue());
                ResultSet rs = ps.executeQuery();

                boolean first = true;
                while(rs.next()) {
                    if (!first) json.append(",");
                    json.append("\"").append(rs.getInt(1)).append("\": 1");
                    first = false;
                }
                json.append("}");
                out.print(json.toString());
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\": false}");
        }
    }
}