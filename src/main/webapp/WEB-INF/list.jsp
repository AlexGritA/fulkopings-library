<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <title>Media</title>
</head>
<body>

<h1>Alla media</h1>

<form action="${pageContext.request.contextPath}/mediaList" method="get">
  <input type="text" name="q" placeholder="Sök efter titel">
  <button type="submit">Sök</button>
</form>

<c:if test="${not empty mediaList}">
  <ul>
    <c:forEach var="m" items="${mediaList}">
      <li>
        <a href="${pageContext.request.contextPath}/media?id=${m.id}">
            ${m.title}
        </a>
      </li>
    </c:forEach>
  </ul>
</c:if>

<c:if test="${empty media}">
  <p>Inga media hittades.</p>
</c:if>

<br>

<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>

</body>
</html>