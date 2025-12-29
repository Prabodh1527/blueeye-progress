import java.io.IOException;
import java.sql.*;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoadProfileServlet")
public class LoadProfileServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            response.sendRedirect("index.html");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            // 1. Fetch Master User Data (Department logic removed)
            PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Map<String, String> user = new HashMap<>();
                // Identity & Personal
                user.put("employee_id", rs.getString("employee_id"));
                user.put("fullname", rs.getString("fullname"));
                user.put("email", rs.getString("email"));
                user.put("gender", rs.getString("gender") != null ? rs.getString("gender") : "");
                user.put("dob", rs.getString("date_of_birth") != null ? rs.getString("date_of_birth") : "");

                // IDs & Documents
                user.put("aadhar", rs.getString("aadhar") != null ? rs.getString("aadhar") : "");
                user.put("pan", rs.getString("pan") != null ? rs.getString("pan") : "");
                user.put("pf_num", rs.getString("pf_number") != null ? rs.getString("pf_number") : "");

                // Contact Details
                user.put("phone", rs.getString("phone") != null ? rs.getString("phone") : "");
                user.put("m_father", rs.getString("mobile_father") != null ? rs.getString("mobile_father") : "");
                user.put("m_mother", rs.getString("mobile_mother") != null ? rs.getString("mobile_mother") : "");
                user.put("m_guardian", rs.getString("mobile_guardian") != null ? rs.getString("mobile_guardian") : "");

                // Address
                user.put("p_addr", rs.getString("perm_address") != null ? rs.getString("perm_address") : "");
                user.put("c_addr", rs.getString("comm_address") != null ? rs.getString("comm_address") : "");

                // Employment Details (Designation prioritized over Department)
                user.put("designation", rs.getString("designation") != null ? rs.getString("designation") : "Not Assigned");
                user.put("doj", rs.getString("date_of_joining") != null ? rs.getString("date_of_joining") : "");

                // Department line removed as per your request

                request.setAttribute("user", user);

                // 2. Fetch Qualifications
                List<Map<String, String>> quals = new ArrayList<>();
                PreparedStatement psQual = con.prepareStatement("SELECT * FROM user_qualifications WHERE user_email = ?");
                psQual.setString(1, email);
                ResultSet rsQual = psQual.executeQuery();
                while (rsQual.next()) {
                    Map<String, String> q = new HashMap<>();
                    q.put("name", rsQual.getString("qualification"));
                    q.put("year", rsQual.getString("passing_year"));
                    q.put("grade", rsQual.getString("grade"));
                    q.put("perc", rsQual.getString("percentage"));
                    quals.add(q);
                }
                request.setAttribute("quals", quals);

                // 3. Fetch Experience
                List<Map<String, String>> exps = new ArrayList<>();
                PreparedStatement psExp = con.prepareStatement("SELECT * FROM user_experience WHERE user_email = ?");
                psExp.setString(1, email);
                ResultSet rsExp = psExp.executeQuery();
                while (rsExp.next()) {
                    Map<String, String> e = new HashMap<>();
                    e.put("company", rsExp.getString("company_name"));
                    e.put("desig", rsExp.getString("designation"));
                    e.put("joined", rsExp.getString("joined_date"));
                    e.put("left", rsExp.getString("left_date"));
                    exps.add(e);
                }
                request.setAttribute("exps", exps);

                request.getRequestDispatcher("profile.jsp").forward(request, response);
            } else {
                response.sendRedirect("index.html");
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                response.getWriter().println("Servlet Error: " + e.getMessage());
            } catch (IOException io) { io.printStackTrace(); }
        }
    }
}