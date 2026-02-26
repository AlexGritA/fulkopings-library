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

<%-- Aktiva lån (Status) --%>
<h2>Mina aktiva lån</h2>
<c:choose>
  <c:when test="${empty activeLoans}">
    <p>Du har inga aktiva lån.</p>
  </c:when>
  <c:otherwise>
    <table border="1">
      <tr><th>Titel</th><th>Lånat</th><th>Återlämnas senast</th></tr>
      <c:forEach var="loan" items="${activeLoans}">
        <tr>
          <td>${loan.media.title}</td>
          <td>${loan.loanDate}</td>
          <td>${loan.dueDate}</td>
        </tr>
      </c:forEach>
    </table>
  </c:otherwise>
</c:choose>

<%-- Historik --%>
<h2>Lånehistorik</h2>
<c:choose>
  <c:when test="${empty loanHistory}">
    <p>Ingen historik ännu.</p>
  </c:when>
  <c:otherwise>
    <table border="1">
      <tr><th>Titel</th><th>Lånat</th><th>Återlämnat</th></tr>
      <c:forEach var="loan" items="${loanHistory}">
        <tr>
          <td>${loan.media.title}</td>
          <td>${loan.loanDate}</td>
          <td>${loan.returnDate != null ? loan.returnDate : "Ej återlämnad"}</td>
        </tr>
      </c:forEach>
    </table>
  </c:otherwise>
</c:choose>

<br>
<form action="${pageContext.request.contextPath}/index.jsp" method="get" style="display:inline;">
  <button type="submit">Tillbaka till startsidan</button>
</form>

<form action="user" method="get" style="display:inline;">
  <button type="submit" name="action" value="logout">Logga ut</button>
</form>

</body>
</html>