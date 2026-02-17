<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Logga in</title>
</head>
<body>
<h1>Logga in</h1>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>

<form action="${pageContext.request.contextPath}/user" method="post">
    <input type="hidden" name="action" value="login">
    <label>Användarnamn:</label><br>
    <input type="text" name="username"><br><br>
    <label>Lösenord:</label><br>
    <input type="password" name="password"><br><br>
    <button type="submit">Logga in</button>
</form>
<br>
<form action="${pageContext.request.contextPath}/user" method="get">
    <button type="submit" name="action" value="register">Inget konto? Registrera här</button>
</form>
<br>
<br>
<form action="${pageContext.request.contextPath}/index.jsp" method="get">
    <button type="submit">Tillbaka till startsidan</button>
</form>
</body>
</html>