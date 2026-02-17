<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Användare</title>
</head>
<body>
<c:choose>
    <c:when test="${param.action == 'profile'}">
        <h2>Min profil</h2>
        <c:if test="${not empty message}">
            <p style="color:green">${message}</p>
        </c:if>
        <c:if test="${not empty error}">
            <p style="color:red">${error}</p>
        </c:if>
        <form action="user" method="post">
            <input type="hidden" name="action" value="updateProfile">
            <label>Fullständigt namn: <input type="text" name="fullName" valuneje="${user.fullName}"></label><br>
            <label>E-post: <input type="email" name="email" value="${user.email}"></label><br>
            <button type="submit">Uppdatera profil</button>
        </form>
        <a href="user?action=logout">Logga ut</a>
    </c:when>

    <c:otherwise>
        <p>Okänt action, <a href="user?action=login">Logga in</a></p>
    </c:otherwise>
</c:choose>
</body>
</html>