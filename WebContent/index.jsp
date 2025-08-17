<%@ page contentType="text/html;charset=UTF-8" %>
<html>
<head><title>EventHub - Login</title></head>
<body>
<h2>Login</h2>
<form method="post" action="login">
	<label>Email: <input type="email" name="email" required></label><br>
	<label>Password: <input type="password" name="password" required></label><br>
	<button type="submit">Login</button>
</form>
<p>No account? <a href="register.jsp">Register here</a></p>
</body>
</html>
