import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/NotificationServlet")
public class NotificationServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String message = request.getParameter("message");
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO announcements (target_type, message) VALUES ('ALL', ?)");
            ps.setString(1, message);
            ps.executeUpdate();
            response.sendRedirect("adminhome.html?status=published");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("adminhome.html?status=error");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT message, created_at FROM announcements ORDER BY created_at DESC LIMIT 5");
            ResultSet rs = ps.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");

                // Aggressive cleaning of \r and \n seen in your response
                String rawMsg = rs.getString("message");
                if (rawMsg == null) rawMsg = "";

                String cleanMsg = rawMsg.replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\r", " ")
                        .replace("\n", " ")
                        .trim();

                String time = rs.getTimestamp("created_at").toString().split("\\.")[0];

                json.append("{")
                        .append("\"notice\":\"").append(cleanMsg).append("\",")
                        .append("\"date\":\"").append(time).append("\"")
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