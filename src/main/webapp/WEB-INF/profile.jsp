<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
  <title>Profil - ${user.username}</title>
</head>
<body>
<h1>Min profil</h1>

<c:if test="${not empty message}">
  <p style="color: green;">${message}</p>
</c:if>

<c:if test="${not empty error}">
  <p style="color: red;">${error}</p>
</c:if>

<form action="user" method="post">
  <input type="hidden" name="action" value="updateProfile">

  <label>Fullständigt namn:</label>
  <input type="text" name="fullName" value="${user.fullName}" required>
  <br><br>

  <label>E-post:</label>
  <input type="email" name="email" value="${user.email}" required>
  <br><br>

  <button type="submit">Uppdatera profil</button>
</form>

<br>
<a href="books">Tillbaka till boklistan</a>
<br>
<a href="user?action=logout">Logga ut</a>
</body>
</html>