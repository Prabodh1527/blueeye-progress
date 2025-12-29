<%@ page import="java.util.*" %>
<%
    // Check session to get the user's name
    String userName = (String) session.getAttribute("userName");
    Map<String, String> user = (Map<String, String>) request.getAttribute("user");
    List<Map<String, String>> quals = (List<Map<String, String>>) request.getAttribute("quals");
    List<Map<String, String>> exps = (List<Map<String, String>>) request.getAttribute("exps");

    // Safety check: if session is expired or user data is missing
    if (userName == null || user == null) {
        response.sendRedirect("index.html");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile | BlueGital Portal</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <script src="https://unpkg.com/@phosphor-icons/web"></script>
    <style>
        :root { --sidebar-width: 260px; --primary: #0f172a; --accent: #0284c7; --bg: #f1f5f9; --border: #e2e8f0; --text: #1e293b; }
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Inter', sans-serif; background: var(--bg); color: var(--text); display: flex; height: 100vh; overflow: hidden; }

        .sidebar { width: var(--sidebar-width); background: var(--primary); display: flex; flex-direction: column; flex-shrink: 0; border-right: 1px solid rgba(255,255,255,0.1); }
        .sidebar-header { padding: 2rem; text-align: center; border-bottom: 1px solid rgba(255,255,255,0.1); }
        .sidebar-logo { width: 80px; height: 80px; background: white; padding: 5px; border-radius: 10px; object-fit: contain; }

        .nav-links { list-style: none; padding: 1.5rem 1rem; flex-grow: 1; }
        .nav-item { display: flex; align-items: center; gap: 12px; padding: 0.8rem 1rem; border-radius: 8px; color: #94a3b8; text-decoration: none; margin-bottom: 0.5rem; transition: 0.3s; font-size: 0.9rem; }
        .nav-item:hover, .nav-item.active { background: var(--accent); color: white; }

        .logout-sect { padding: 1.5rem; border-top: 1px solid rgba(255,255,255,0.1); }
        .logout-btn { color: #f87171; text-decoration: none; display: flex; align-items: center; gap: 10px; font-weight: 600; font-size: 0.9rem; }

        .main-wrapper { flex-grow: 1; display: flex; flex-direction: column; overflow: hidden; }
        .top-header { height: 70px; background: var(--primary); color: white; display: flex; align-items: center; justify-content: space-between; padding: 0 2.5rem; flex-shrink: 0; }
        .content-area { padding: 2.5rem; overflow-y: auto; flex-grow: 1; }

        .card { background: white; border-radius: 12px; border: 1px solid var(--border); padding: 1.5rem; margin-bottom: 2rem; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
        .card h3 { font-size: 1.1rem; color: var(--primary); border-bottom: 2px solid var(--bg); padding-bottom: 10px; margin-bottom: 1.5rem; display: flex; align-items: center; gap: 10px; }

        .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 1.5rem; }
        .form-group { display: flex; flex-direction: column; gap: 5px; }
        label { font-size: 0.85rem; font-weight: 600; color: #64748b; }
        .form-input { padding: 10px; border: 1.5px solid var(--border); border-radius: 8px; font-size: 0.9rem; background: #fff; width: 100%; }
        .form-input[readonly] { background: #f8fafc; color: #94a3b8; cursor: not-allowed; }

        .data-table { width: 100%; border-collapse: collapse; margin-top: 1rem; }
        .data-table th { background: #f8fafc; text-align: left; padding: 12px; font-size: 0.8rem; text-transform: uppercase; color: #64748b; border-bottom: 2px solid var(--border); }
        .data-table td { padding: 10px; border-bottom: 1px solid var(--border); }

        .btn-add { background: var(--accent); color: white; border: none; padding: 6px 12px; border-radius: 6px; cursor: pointer; font-weight: 600; font-size: 0.8rem; display: flex; align-items: center; gap: 5px; }
        .btn-save { background: var(--primary); color: white; border: none; padding: 1rem 2.5rem; border-radius: 10px; font-weight: 700; cursor: pointer; width: 100%; margin-top: 1rem; transition: 0.2s; }
    </style>
</head>
<body>

<aside class="sidebar">
    <div class="sidebar-header">
        <img src="logo.jpeg" class="sidebar-logo">
    </div>
    <nav class="nav-links">
        <a href="homepage.jsp" class="nav-item"><i class="ph ph-house"></i> Dashboard</a>
        <a href="LoadProfileServlet" class="nav-item active"><i class="ph ph-user"></i> My Profile</a>
        <a href="attendance.html" class="nav-item"><i class="ph ph-calendar-check"></i> Attendance</a>
        <a href="payslips.html" class="nav-item"><i class="ph ph-receipt"></i> Payslips</a>
        <a href="appraisals.html" class="nav-item"><i class="ph ph-chart-line-up"></i> KRA Appraisals</a>
        <a href="leavereq.html" class="nav-item"><i class="ph ph-calendar-x"></i> Request Leave</a>
    </nav>
    <div class="logout-sect">
        <a href="index.html" class="logout-btn"><i class="ph ph-power"></i> Logout</a>
    </div>
</aside>

<main class="main-wrapper">
    <header class="top-header">
        <h2>Complete Employee Profile</h2>
        <div style="font-size: 0.9rem; color: white;">Emp ID: <span style="font-weight: 700;"><%= user.getOrDefault("employee_id", "N/A") %></span></div>
    </header>

    <div class="content-area">
        <div class="card">
            <h3><i class="ph ph-lock-key"></i> Security & Password</h3>
            <form action="UpdatePasswordServlet" method="POST">
                <div class="form-grid">
                    <div class="form-group"><label>New Password</label><input type="password" name="newPassword" class="form-input" required></div>
                    <div class="form-group"><label>Confirm Password</label><input type="password" name="confirmPassword" class="form-input" required></div>
                </div>
                <button type="submit" style="background:var(--accent); color:white; border:none; padding:8px 15px; border-radius:6px; margin-top:10px; cursor:pointer;">Update Password</button>
            </form>
        </div>

        <form action="UpdateProfileServlet" method="POST">
            <div class="card">
                <h3><i class="ph ph-user-circle"></i> 1. Personal Identity</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Full Name</label><input type="text" class="form-input" readonly value="<%= user.getOrDefault("fullname", "") %>"></div>
                    <div class="form-group"><label>Date of Birth</label><input type="date" name="dob" class="form-input" value="<%= user.getOrDefault("dob", "") %>"></div>
                    <div class="form-group"><label>Gender</label><input type="text" class="form-input" readonly value="<%= user.getOrDefault("gender", "") %>"></div>
                    <div class="form-group"><label>Aadhar Number</label><input type="text" name="aadhar" class="form-input" value="<%= user.getOrDefault("aadhar", "") %>"></div>
                    <div class="form-group"><label>PAN Number</label><input type="text" name="pan" class="form-input" value="<%= user.getOrDefault("pan", "") %>"></div>
                </div>
            </div>

            <div class="card">
                <h3><i class="ph ph-phone"></i> 2. Family & Contact Details</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Personal Mobile</label><input type="text" name="phone" class="form-input" value="<%= user.getOrDefault("phone", "") %>"></div>
                    <div class="form-group"><label>Father's Mobile</label><input type="text" name="mobile_father" class="form-input" value="<%= user.getOrDefault("m_father", "") %>"></div>
                    <div class="form-group"><label>Mother's Mobile</label><input type="text" name="mobile_mother" class="form-input" value="<%= user.getOrDefault("m_mother", "") %>"></div>
                    <div class="form-group"><label>Guardian's Mobile</label><input type="text" name="mobile_guardian" class="form-input" value="<%= user.getOrDefault("m_guardian", "") %>"></div>
                </div>
            </div>

            <div class="card">
                <h3><i class="ph ph-map-pin"></i> 3. Address History</h3>
                <div class="form-grid">
                    <div class="form-group" style="grid-column: span 2;"><label>Permanent Address</label><input type="text" name="perm_address" class="form-input" value="<%= user.getOrDefault("p_addr", "") %>"></div>
                    <div class="form-group" style="grid-column: span 2;"><label>Communication Address</label><input type="text" name="comm_address" class="form-input" value="<%= user.getOrDefault("c_addr", "") %>"></div>
                </div>
            </div>

            <div class="card">
                <h3><i class="ph ph-briefcase"></i> 4. Professional Details</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Designation</label><input type="text" class="form-input" readonly value="<%= user.getOrDefault("designation", "") %>"></div>
                    <div class="form-group"><label>Joining Date</label><input type="text" class="form-input" readonly value="<%= user.getOrDefault("doj", "") %>"></div>
                    <div class="form-group"><label>PF Number</label><input type="text" name="pf_number" class="form-input" value="<%= user.getOrDefault("pf_num", "") %>"></div>
                </div>
            </div>

            <div class="card">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <h3><i class="ph ph-graduation-cap"></i> 5. Qualifications</h3>
                    <button type="button" class="btn-add" onclick="addRow('qual-body')"><i class="ph ph-plus"></i> Add row</button>
                </div>
                <table class="data-table">
                    <thead><tr><th>Qualification</th><th>Year</th><th>Grade</th><th>%</th></tr></thead>
                    <tbody id="qual-body">
                    <% if (quals != null && !quals.isEmpty()) {
                        for (Map<String, String> q : quals) { %>
                    <tr>
                        <td><input type="text" name="qual_name" class="form-input" value="<%= q.getOrDefault("name", "") %>"></td>
                        <td><input type="text" name="qual_year" class="form-input" value="<%= q.getOrDefault("year", "") %>"></td>
                        <td><input type="text" name="qual_grade" class="form-input" value="<%= q.getOrDefault("grade", "") %>"></td>
                        <td><input type="text" name="qual_perc" class="form-input" value="<%= q.getOrDefault("perc", "") %>"></td>
                    </tr>
                    <% } } else { %>
                    <tr><td><input type="text" name="qual_name" class="form-input"></td><td><input type="text" name="qual_year" class="form-input"></td><td><input type="text" name="qual_grade" class="form-input"></td><td><input type="text" name="qual_perc" class="form-input"></td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>

            <div class="card">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <h3><i class="ph ph-buildings"></i> 6. Experience History</h3>
                    <button type="button" class="btn-add" onclick="addRow('exp-body')"><i class="ph ph-plus"></i> Add row</button>
                </div>
                <table class="data-table">
                    <thead><tr><th>Company</th><th>Designation</th><th>Joined</th><th>Left</th></tr></thead>
                    <tbody id="exp-body">
                    <% if (exps != null && !exps.isEmpty()) {
                        for (Map<String, String> e : exps) { %>
                    <tr>
                        <td><input type="text" name="exp_company" class="form-input" value="<%= e.getOrDefault("company", "") %>"></td>
                        <td><input type="text" name="exp_desig" class="form-input" value="<%= e.getOrDefault("desig", "") %>"></td>
                        <td><input type="date" name="exp_joined" class="form-input" value="<%= e.getOrDefault("joined", "") %>"></td>
                        <td><input type="date" name="exp_left" class="form-input" value="<%= e.getOrDefault("left", "") %>"></td>
                    </tr>
                    <% } } else { %>
                    <tr><td><input type="text" name="exp_company" class="form-input"></td><td><input type="text" name="exp_desig" class="form-input"></td><td><input type="date" name="exp_joined" class="form-input"></td><td><input type="date" name="exp_left" class="form-input"></td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>

            <button type="submit" class="btn-save">Update Full Profile</button>
        </form>
    </div>
</main>

<script>
    function addRow(tbodyId) {
        const tbody = document.getElementById(tbodyId);
        const firstRow = tbody.rows[0];
        const newRow = firstRow.cloneNode(true);
        const inputs = newRow.getElementsByTagName('input');
        for (let i = 0; i < inputs.length; i++) {
            inputs[i].value = "";
        }
        tbody.appendChild(newRow);
    }
</script>
</body>
</html>
