<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Detaljvy - ${book.title}</title>
</head>
<body>
<h1>${book.title}</h1>
<p><strong>Författare:</strong> ${book.author}</p>
<p><strong>ISBN:</strong> ${book.isbn}</p>
<p><strong>Typ:</strong> ${book.mediaType.name}</p>
<p><strong>Tillgänglig:</strong> ${book.available ? "Ja" : "Nej"}</p>

<c:choose>
    <!-- Låna bok om tillgänglig -->
    <c:when test="${book.available}">
        <form action="loan" method="post">
            <input type="hidden" name="bookId" value="${book.id}">
            <button type="submit">Låna bok</button>
        </form>
    </c:when>

    <!-- Återlämna bok om lånad av användaren -->
    <c:when test="${!book.available && loanedByUser}">
        <form action="loan" method="post">
            <input type="hidden" name="bookId" value="${book.id}">
            <button type="submit" name="action" value="return">Återlämna bok</button>
        </form>
    </c:when>

    <!-- Reservera bok om utlånad av någon annan -->
    <c:otherwise>
        <form action="reservation" method="post">
            <input type="hidden" name="bookId" value="${book.id}">
            <button type="submit">Reservera bok</button>
        </form>
    </c:otherwise>
</c:choose>

<form action="${pageContext.request.contextPath}/index.jsp" method="get">
    <button type="submit">Tillbaka till startsidan</button>
</form>
</body>
</html>