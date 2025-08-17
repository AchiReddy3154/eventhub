<%@ page contentType="text/html;charset=UTF-8" %>
<html><head><title>Admin Dashboard</title></head><body>
<h2>Admin Dashboard</h2>
<% Object u = session.getAttribute("user"); %>
<p>Admin: <% if(u!=null){ out.print(((com.example.model.User)u).getName()); } %></p>
<p><a href="../logout">Logout</a></p>

<h3>Create Event</h3>
<form action="../events" method="post">
	Title: <input type="text" name="title"><br>
	Description: <input type="text" name="description"><br>
	Date: <input type="date" name="date"><br>
	Location: <input type="text" name="location"><br>
	<input type="submit" value="Add Event">
</form>

<h3>All Events</h3>
<%
 java.util.List<com.example.model.Event> events = (java.util.List<com.example.model.Event>) request.getAttribute("events");
 if(events != null && !events.isEmpty()) { %>
 <table border="1" cellpadding="4" cellspacing="0">
	<tr><th>ID</th><th>Title</th><th>Date</th><th>Location</th><th>Actions</th></tr>
	<% for(com.example.model.Event ev : events) { %>
		<tr>
			<td><%= ev.getEventId() %></td>
			<td><%= ev.getTitle() %></td>
			<td><%= ev.getDate() %></td>
			<td><%= ev.getLocation() %></td>
			<td><button onclick="deleteEvent(<%= ev.getEventId() %>)">Delete</button></td>
		</tr>
	<% } %>
 </table>
 <% } else { %>
	 <p>No events yet.</p>
 <% } %>
<script>
function deleteEvent(id){
	fetch('events?id='+id,{method:'DELETE'})
		.then(r=>r.json())
		.then(_=>location.reload())
		.catch(e=>alert('Delete failed:'+e));
}
</script>
</body></html>
