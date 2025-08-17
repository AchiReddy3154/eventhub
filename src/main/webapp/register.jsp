<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head><title>EventHub - Register</title></head>
<body>
<% String ctx = request.getContextPath(); %>
<h2>Register</h2>
<form method="post" action="<%=ctx%>/register">
	<label>Name: <input type="text" name="name" required></label><br>
	<label>Email: <input type="email" name="email" required></label><br>
	<label>Password: <input type="password" name="password" required></label><br>
	<button type="submit">Create Account</button>
</form>
<p><a href="<%=ctx%>/index.jsp">Back to Login</a></p>
</body>
</html>
