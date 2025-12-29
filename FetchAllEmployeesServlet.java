import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/FetchAllEmployeesServlet")
public class FetchAllEmployeesServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        StringBuilder json = new StringBuilder();
        json.append("[");

        try (Connection con = DBConnection.getConnection()) {
            // SQL now strictly selects designation and ignores department
            String sql = "SELECT employee_id, fullname, email, designation FROM users WHERE role='User'";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");

                json.append("{");
                json.append("\"empId\":\"").append(rs.getString("employee_id")).append("\",");
                json.append("\"fullname\":\"").append(rs.getString("fullname")).append("\",");
                json.append("\"email\":\"").append(rs.getString("email")).append("\",");
                // Correctly mapping the designation from the database
                json.append("\"designation\":\"").append(rs.getString("designation")).append("\"");
                json.append("}");

                first = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(json.toString());
        out.flush();
    }
}