<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    String userName = (String) session.getAttribute("userName");
    if (userName == null) { response.sendRedirect("index.html"); return; }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>User Home | BlueGital Portal</title>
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
        .main-wrapper { flex-grow: 1; display: flex; flex-direction: column; overflow: hidden; }
        .top-header { height: 70px; background: var(--primary); color: white; display: flex; align-items: center; justify-content: space-between; padding: 0 2.5rem; }
        .content-area { padding: 2.5rem; overflow-y: auto; flex-grow: 1; }
        .welcome-box { padding: 2.5rem; border-radius: 15px; color: white; margin-bottom: 2rem; background: linear-gradient(135deg, #0284c7 0%, #0369a1 100%); }
        .notice-card { background: white; border-radius: 12px; border: 1px solid var(--border); padding: 2rem; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }
        .notice-item { padding: 1.2rem; background: #f8fafc; border-left: 4px solid var(--accent); border-radius: 8px; color: #1e293b; margin-top: 1rem; }
        .notice-date { font-size: 0.75rem; color: #64748b; font-weight: 600; display: block; margin-bottom: 5px; }
    </style>
</head>
<body>
<aside class="sidebar">
    <div class="sidebar-header"><img src="logo.jpeg" class="sidebar-logo"></div>
    <nav class="nav-links">
        <a href="homepage.jsp" class="nav-item active"><i class="ph ph-house"></i> Dashboard</a>
        <a href="LoadProfileServlet" class="nav-item"><i class="ph ph-user"></i> My Profile</a>
        <a href="attendance.html" class="nav-item"><i class="ph ph-calendar-check"></i> Attendance</a>
        <a href="payslips.html" class="nav-item"><i class="ph ph-receipt"></i> Payslips</a>
        <a href="appraisals.html" class="nav-item"><i class="ph ph-chart-line-up"></i> KRA Appraisals</a>
        <a href="leavereq.html" class="nav-item"><i class="ph ph-calendar-x"></i> Request Leave</a>
    </nav>
</aside>

<main class="main-wrapper">
    <header class="top-header">
        <h2>Employee Dashboard</h2>
        <span id="currentDateDisplay" style="font-size: 0.9rem; opacity: 0.9;"></span>
    </header>
    <div class="content-area">
        <div class="welcome-box">
            <h1>Welcome Back, <%= userName %>!</h1>
            <p>Stay updated with the latest company news.</p>
        </div>
        <div class="notice-card">
            <h3 style="display: flex; align-items: center; gap: 10px;">
                <i class="ph ph-megaphone" style="color: #f59e0b; font-size: 1.5rem;"></i> Official Notice Board
            </h3>
            <div id="noticeContainer">
                <p style="margin-top:1rem; color:#94a3b8;">Loading notices...</p>
            </div>
        </div>
    </div>
</main>
<script>
    window.onload = function() {
        const options = { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' };
        document.getElementById('currentDateDisplay').innerText = new Date().toLocaleDateString(undefined, options);

        fetch('NotificationServlet')
            .then(res => res.json())
            .then(data => {
                console.log("Data received from server:", data); // Helpful for debugging
                const container = document.getElementById('noticeContainer');
                if (!data || data.length === 0) {
                    container.innerHTML = '<div class="notice-item">No active notifications at this time.</div>';
                    return;
                }
                // Mapping exactly to the unified 'notice' key
                container.innerHTML = data.map(n => `
                        <div class="notice-item">
                            <span class="notice-date"><i class="ph ph-clock"></i> Published on: ${n.date}</span>
                            <p style="font-weight: 600; color: #1e293b; margin-top: 5px;">${n.notice}</p>
                        </div>
                    `).join('');
            })
            .catch(err => {
                console.error("Fetch error:", err);
                document.getElementById('noticeContainer').innerHTML = '<div class="notice-item" style="color:red;">Error loading notices.</div>';
            });
    };
</script>
</body>
</html>