<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <title>Alla media</title>
</head>
<body>

<h1>Alla media</h1>

<form action="${pageContext.request.contextPath}/media" method="get">
  <input type="text" name="q" placeholder="Sök efter titel">
  <button type="submit">Sök</button>
</form>

<c:if test="${not empty mediaList}">
  <table border="1" cellpadding="5">
    <tr>
      <th>Titel</th>
      <th>Utlåningstid (dagar)</th>
      <th>Författare</th>
      <th>ISBN</th>
    </tr>
    <c:forEach var="m" items="${mediaList}">
      <tr>
        <td>
          <a href="${pageContext.request.contextPath}/media?id=${m.id}">
              ${m.title}
          </a>
        </td>
        <td>${m.mediaType != null ? m.mediaType.loanDays : 0}</td>
        <td>${m.author != null ? m.author : 'N/A'}</td>
        <td>${m.isbn != null ? m.isbn : 'N/A'}</td>
      </tr>
    </c:forEach>
  </table>
</c:if>

<br>

<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>

</body>
</html>