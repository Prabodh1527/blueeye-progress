import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // Get the action type from the request (add, update_basic, or delete)
        String action = request.getParameter("action");
        if (action == null) action = "add"; // Default to registration if no action specified

        try (Connection con = DBConnection.getConnection()) {

            if ("add".equals(action)) {
                // 1. STANDARD REGISTRATION
                String empid = request.getParameter("empid");
                String fullname = request.getParameter("fullname");
                String email = request.getParameter("email");
                String designation = request.getParameter("designation");
                String doj = request.getParameter("doj");
                String gender = request.getParameter("sex");

                String sql = "INSERT INTO users (employee_id, fullname, email, password, role, gender, designation, date_of_joining) VALUES (?, ?, ?, ?, 'User', ?, ?, ?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, empid);
                ps.setString(2, fullname);
                ps.setString(3, email);
                ps.setString(4, "dummypassword");
                ps.setString(5, gender);
                ps.setString(6, designation);
                ps.setString(7, doj);
                ps.executeUpdate();
                response.sendRedirect("usermanagement.html?status=registered");

            } else if ("update_basic".equals(action)) {
                // 2. IN-PLACE ROW EDIT (From User Management Table)
                String email = request.getParameter("email");
                String empid = request.getParameter("empid");
                String fullname = request.getParameter("fullname");
                String designation = request.getParameter("designation");

                String sql = "UPDATE users SET employee_id = ?, fullname = ?, designation = ? WHERE email = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, empid);
                ps.setString(2, fullname);
                ps.setString(3, designation);
                ps.setString(4, email);
                ps.executeUpdate();
                // No redirect needed for AJAX fetch, but good for safety
                response.getWriter().write("success");

            } else if ("delete".equals(action)) {
                // 3. DELETE USER
                String email = request.getParameter("email");
                String sql = "DELETE FROM users WHERE email = ? AND role != 'Admin'";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, email);
                ps.executeUpdate();
                response.getWriter().write("deleted");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(500);
            response.getWriter().println("Error: " + e.getMessage());
        }
    }
}