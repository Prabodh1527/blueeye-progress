import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateProfileServlet")
public class UpdateProfileServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            response.sendRedirect("index.html");
            return;
        }

        // 1. Capture Personal & Contact Details
        String dob = request.getParameter("dob");
        String aadhar = request.getParameter("aadhar");
        String pan = request.getParameter("pan");
        String phone = request.getParameter("phone");
        String mFather = request.getParameter("mobile_father");
        String mMother = request.getParameter("mobile_mother");
        String mGuardian = request.getParameter("mobile_guardian");
        String pAddr = request.getParameter("perm_address");
        String cAddr = request.getParameter("comm_address");
        String pfNum = request.getParameter("pf_number");

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false); // Start transaction for multi-table update

            // 2. Update Main Users Table
            String sqlUser = "UPDATE users SET date_of_birth=?, aadhar=?, pan=?, phone=?, " +
                    "mobile_father=?, mobile_mother=?, mobile_guardian=?, " +
                    "perm_address=?, comm_address=?, pf_number=? WHERE email=?";
            PreparedStatement psUser = con.prepareStatement(sqlUser);
            psUser.setString(1, dob);
            psUser.setString(2, aadhar);
            psUser.setString(3, pan);
            psUser.setString(4, phone);
            psUser.setString(5, mFather);
            psUser.setString(6, mMother);
            psUser.setString(7, mGuardian);
            psUser.setString(8, pAddr);
            psUser.setString(9, cAddr);
            psUser.setString(10, pfNum);
            psUser.setString(11, email);
            psUser.executeUpdate();

            // 3. Save Dynamic Qualifications
            // First, delete old entries to refresh data
            PreparedStatement delQual = con.prepareStatement("DELETE FROM user_qualifications WHERE user_email=?");
            delQual.setString(1, email);
            delQual.executeUpdate();

            String[] qualNames = request.getParameterValues("qual_name");
            String[] qualYears = request.getParameterValues("qual_year");
            String[] qualGrades = request.getParameterValues("qual_grade");
            String[] qualPercs = request.getParameterValues("qual_perc");

            if (qualNames != null) {
                String insQual = "INSERT INTO user_qualifications (user_email, qualification, passing_year, grade, percentage) VALUES (?,?,?,?,?)";
                PreparedStatement psQual = con.prepareStatement(insQual);
                for (int i = 0; i < qualNames.length; i++) {
                    if (qualNames[i] != null && !qualNames[i].trim().isEmpty()) {
                        psQual.setString(1, email);
                        psQual.setString(2, qualNames[i]);
                        psQual.setString(3, qualYears[i]);
                        psQual.setString(4, qualGrades[i]);
                        psQual.setString(5, qualPercs[i]);
                        psQual.executeUpdate();
                    }
                }
            }

            // 4. Save Dynamic Experience
            PreparedStatement delExp = con.prepareStatement("DELETE FROM user_experience WHERE user_email=?");
            delExp.setString(1, email);
            delExp.executeUpdate();

            String[] expComps = request.getParameterValues("exp_company");
            String[] expDesigs = request.getParameterValues("exp_desig");
            String[] expJoins = request.getParameterValues("exp_joined");
            String[] expLefts = request.getParameterValues("exp_left");

            if (expComps != null) {
                String insExp = "INSERT INTO user_experience (user_email, company_name, designation, joined_date, left_date) VALUES (?,?,?,?,?)";
                PreparedStatement psExp = con.prepareStatement(insExp);
                for (int i = 0; i < expComps.length; i++) {
                    if (expComps[i] != null && !expComps[i].trim().isEmpty()) {
                        psExp.setString(1, email);
                        psExp.setString(2, expComps[i]);
                        psExp.setString(3, expDesigs[i]);
                        psExp.setString(4, expJoins[i]);
                        psExp.setString(5, expLefts[i]);
                        psExp.executeUpdate();
                    }
                }
            }

            con.commit(); // Save all changes
            response.sendRedirect("LoadProfileServlet");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Update Error: " + e.getMessage());
        }
    }
}