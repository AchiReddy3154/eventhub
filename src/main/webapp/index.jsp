<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head><title>EventHub - Login</title></head>
<body>
<% String ctx = request.getContextPath(); %>
<h2>Login</h2>
<% if(request.getParameter("loginRequired")!=null){ %><p style="color:red;">Please login first.</p><% } %>
<% if(request.getParameter("error")!=null){ %><p style="color:red;">Invalid credentials.</p><% } %>
<% if(request.getParameter("registered")!=null){ %><p style="color:green;">Registration successful. Please login.</p><% } %>
<form method="post" action="<%=ctx%>/login">
    <label>Email: <input type="email" name="email" required></label><br>
    <label>Password: <input type="password" name="password" required></label><br>
    <button type="submit">Login</button>
</form>
<p>No account? <a href="<%=ctx%>/register.jsp">Register here</a></p>
</body>
</html>
