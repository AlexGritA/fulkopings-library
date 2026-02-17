<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
  <title>Registrera</title>
</head>
<body>
<h1>Registrera nytt konto</h1>

<c:if test="${not empty error}">
  <p style="color:red">${error}</p>
</c:if>

<form action="user" method="post">
  <input type="hidden" name="action" value="register">
  <label>Fullständigt namn:</label><br>
  <input type="text" name="fullName"><br><br>

  <label>Användarnamn:</label><br>
  <input type="text" name="username"><br><br>

  <label>Lösenord:</label><br>
  <input type="password" name="password"><br><br>

  <label>Email:</label><br>
  <input type="email" name="email"><br><br>

  <button type="submit">Registrera</button>
</form>
<br>
<form action="${pageContext.request.contextPath}/user" method="get">
  <button type="submit" name="action" value="login">Har redan konto? Logga in här!</button>
</form>
<br>
<br>
<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>
</body>
</html>