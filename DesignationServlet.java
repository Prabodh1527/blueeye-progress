import java.io.*;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DesignationServlet")
public class DesignationServlet extends HttpServlet {

    // Handles ADD, DELETE, and UPDATE
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        try (Connection con = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                // Logic to add a new role
                String name = request.getParameter("designationName");
                PreparedStatement ps = con.prepareStatement("INSERT INTO designation_master (designation_name) VALUES (?)");
                ps.setString(1, name);
                ps.executeUpdate();

            } else if ("delete".equals(action)) {
                // Logic to remove a role
                int id = Integer.parseInt(request.getParameter("id"));
                PreparedStatement ps = con.prepareStatement("DELETE FROM designation_master WHERE designation_id = ?");
                ps.setInt(1, id);
                ps.executeUpdate();

            } else if ("update".equals(action)) {
                // NEW: Logic to edit an existing role
                int id = Integer.parseInt(request.getParameter("id"));
                String newName = request.getParameter("newName");
                PreparedStatement ps = con.prepareStatement("UPDATE designation_master SET designation_name = ? WHERE designation_id = ?");
                ps.setString(1, newName);
                ps.setInt(2, id);
                ps.executeUpdate();
            }

            response.sendRedirect("designationmaster.html");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("designationmaster.html?error=true");
        }
    }

    // Fetches the list for the table in JSON format
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {
            // Using the table structure defined in your Masters sheet
            PreparedStatement ps = con.prepareStatement("SELECT designation_id, designation_name FROM designation_master ORDER BY designation_id ASC");
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                json.append("{")
                        .append("\"id\":").append(rs.getInt("designation_id")).append(",")
                        .append("\"name\":\"").append(rs.getString("designation_name")).append("\"")
                        .append("}");
                first = false;
            }
            json.append("]");
            out.print(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
            out.print("[]");
        }
    }
}