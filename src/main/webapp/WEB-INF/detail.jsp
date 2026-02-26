<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <title>Detaljvy - ${media.title}</title>
</head>
<body>

<%-- Säkerhetscheck --%>
<c:if test="${media == null}">
    <p>Media hittades inte.</p>
</c:if>

<h1>${media.title}</h1>

<c:if test="${media.author != null}">
    <p><strong>Författare:</strong> ${media.author}</p>
</c:if>

<c:if test="${media.isbn != null}">
    <p><strong>ISBN:</strong> ${media.isbn}</p>
</c:if>

<p><strong>Typ:</strong> ${media.mediaType.name}</p>
<p><strong>Tillgänglig:</strong> ${media.available ? "Ja" : "Nej"}</p>

<c:choose>

    <%-- Låna om tillgänglig --%>
    <c:when test="${media.available}">
        <c:choose>
            <c:when test="${sessionScope.user != null}">
                <form action="${pageContext.request.contextPath}/loan" method="post">
                    <input type="hidden" name="mediaId" value="${media.id}">
                    <button type="submit">Låna</button>
                </form>
            </c:when>
            <c:otherwise>
                <form action="${pageContext.request.contextPath}/user" method="get" style="display:inline;">
                    <button type="submit" name="action" value="login">Logga in för att låna</button>
                </form>
            </c:otherwise>
        </c:choose>
    </c:when>

    <%-- Återlämna om utlånad av användaren --%>
    <c:when test="${!media.available && loanedByUser}">
        <form action="${pageContext.request.contextPath}/loan" method="post">
            <input type="hidden" name="mediaId" value="${media.id}">
            <button type="submit" name="action" value="return">Återlämna</button>
        </form>
    </c:when>

    <%-- Reservera om utlånad av någon annan --%>
    <c:otherwise>
        <form action="${pageContext.request.contextPath}/reservation" method="post">
            <input type="hidden" name="mediaId" value="${media.id}">
            <button type="submit">Reservera</button>
        </form>
    </c:otherwise>

</c:choose>

<c:if test="${message != null}">
    <p><strong>${message}</strong></p>
</c:if>

<br>
<br>

<c:if test="${sessionScope.user != null}">
    <form action="user" method="get" style="display:inline;">
        <button type="submit" name="action" value="profile">Min profil</button>
    </form>
</c:if>

</body>
</html>