<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <title>Böcker</title>
</head>
<body>
<h1>Sökresultat / Alla böcker</h1>

<form action="books" method="get">
  <input type="text" name="q" placeholder="Sök efter titel eller författare">
  <button type="submit">Sök</button>
</form>

<c:if test="${not empty books}">
  <ul>
    <c:forEach var="book" items="${books}">
      <li>
        <a href="book?id=${book.id}">
            ${book.title} – ${book.author}
        </a>
      </li>
    </c:forEach>
  </ul>
</c:if>

<c:if test="${empty books}">
  <p>Inga böcker hittades.</p>
</c:if>
<br>
<br>
<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>
</body>
</html>