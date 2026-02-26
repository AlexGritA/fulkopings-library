<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Fulköping Bibliotek</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 40px; }
        h1 { color: #2c3e50; }
        form { margin-bottom: 20px; }
        input[type=text] { padding: 5px; width: 250px; }
        button { padding: 5px 10px; margin-left: 5px; }
        .nav-buttons { margin-top: 30px; }
    </style>
</head>
<body>
<h1>Välkommen till Fulköping Bibliotek!</h1>

<!-- Sökformulär -->
<form action="media" method="get">
    <label for="q">Sök efter böcker, författare eller ISBN:</label><br>
    <input type="text" id="q" name="q" placeholder="Sök...">
    <button type="submit">Sök</button>
</form>

<!-- Lista alla böcker – bara synligt om användaren är inloggad -->
<c:if test="${not empty sessionScope.user}">
    <form action="media" method="get">
        <button type="submit">Visa all media</button>
    </form>
</c:if>

<!-- Navigering för login/registrera eller logout -->
<!-- Navigering för login/registrera eller logout -->
<div class="nav-buttons">
    <c:choose>
        <c:when test="${not empty sessionScope.user}">
            <form action="user" method="get" style="display:inline;">
                <button type="submit" name="action" value="profile">Min profil</button>
            </form>

            <c:if test="${sessionScope.user.role == 'ADMIN'}">
                <form action="admin" method="get" style="display:inline;">
                    <button type="submit">Admin</button>
                </form>
            </c:if>
            <br>
            <br>
            <form action="user" method="post" style="display:inline;">
                <input type="hidden" name="action" value="logout">
                <button type="submit">Logga ut</button>
            </form>
        </c:when>
        <c:otherwise>
            <form action="user" method="get" style="display:inline;">
                <button type="submit" name="action" value="login">Logga in</button>
            </form>

            <form action="user" method="get" style="display:inline;">
                <button type="submit" name="action" value="register">Registrera</button>
            </form>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>