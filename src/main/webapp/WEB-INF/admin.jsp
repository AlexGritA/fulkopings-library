<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
  <title>Admin</title>
</head>
<body>
<h1>Admin-panel</h1>

<c:if test="${not empty message}">
  <p style="color:green">${message}</p>
</c:if>
<c:if test="${not empty error}">
  <p style="color:red">${error}</p>
</c:if>

<h2>Lägg till ny bok</h2>
<form action="admin" method="post">
  <input type="hidden" name="action" value="addBook">
  <label>Titel: <input type="text" name="title"></label><br>
  <label>Författare: <input type="text" name="author"></label><br>
  <label>ISBN: <input type="text" name="isbn"></label><br>
  <button type="submit">Lägg till bok</button>
</form>

<h2>Lista alla böcker</h2>
<table border="1">
  <tr>
    <th>ID</th><th>Titel</th><th>Författare</th><th>ISBN</th>
  </tr>
  <c:forEach var="book" items="${books}">
    <tr>
      <td>${book.id}</td>
      <td>${book.title}</td>
      <td>${book.author}</td>
      <td>${book.isbn}</td>
    </tr>
  </c:forEach>
</table>

<h2>Alla användare</h2>
<table border="1">
  <tr>
    <th>ID</th><th>Användarnamn</th><th>Email</th><th>Roll</th>
  </tr>
  <c:forEach var="user" items="${users}">
    <tr>
      <td>${user.id}</td>
      <td>${user.username}</td>
      <td>${user.email}</td>
      <td>${user.role}</td>
    </tr>
  </c:forEach>
</table>

<br>
<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>
</body>
</html>