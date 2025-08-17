<%@ page contentType="text/html;charset=UTF-8" %>
<html><head><title>Student Dashboard</title>
<style>
 body { font-family: Arial, sans-serif; }
 table { border-collapse: collapse; }
 th, td { padding:6px 10px; }
 .msg { padding:8px; margin:10px 0; border:1px solid #ccc; background:#f7f7f7; }
 .ok { border-color:#4caf50; color:#2e7d32; }
 .warn { border-color:#ff9800; color:#e65100; }
 .err { border-color:#f44336; color:#b71c1c; }
 button[disabled] { opacity:0.6; cursor:not-allowed; }
</style>
</head><body>
<h2>Student Dashboard</h2>
<% Object u = session.getAttribute("user"); %>
<p>Welcome <% if(u!=null){ out.print(((com.example.model.User)u).getName()); } %></p>
<p><a href="../logout">Logout</a></p>

<% String registered = request.getParameter("registered");
	 String already = request.getParameter("already");
	 String error = request.getParameter("error");
	 if(registered!=null){ %><div class="msg ok">Successfully registered for event.</div><% }
	 if(already!=null){ %><div class="msg warn">You have already registered for that event.</div><% }
	 if(error!=null){ %><div class="msg err">Registration failed. Try again later.</div><% }
%>

<h3>Available Events</h3>
<%
 com.example.dao.EventDAO evDao = new com.example.dao.EventDAO();
 com.example.dao.RegistrationDAO regDao = new com.example.dao.RegistrationDAO();
 java.util.List<com.example.model.Event> events = null;
 java.util.Set<Integer> registeredIds = new java.util.HashSet<>();
 com.example.model.User su = (com.example.model.User) u;
 try {
	 events = evDao.listAll();
	 if(su != null) { registeredIds = regDao.listRegisteredEventIds(su.getUserId()); }
 } catch(Exception ignore) {}
 if(events != null && !events.isEmpty()) {
 %>
 <table border="1" cellpadding="4" cellspacing="0">
	 <tr><th>Title</th><th>Date</th><th>Location</th><th>Status</th></tr>
	 <% for(com.example.model.Event ev : events) { boolean isReg = registeredIds.contains(ev.getEventId()); %>
		 <tr>
			 <td><%= ev.getTitle() %></td>
			 <td><%= ev.getDate() %></td>
			 <td><%= ev.getLocation() %></td>
			 <td>
				 <% if(isReg) { %>
						<button disabled>Registered</button>
				 <% } else { %>
						<form method="post" action="register" style="display:inline; margin:0;">
							<input type="hidden" name="eventId" value="<%= ev.getEventId() %>" />
							<button type="submit">Register</button>
						</form>
				 <% } %>
			 </td>
		 </tr>
	 <% } %>
 </table>
 <% } else { %>
	 <p>No events available.</p>
 <% } %>
</body></html>
