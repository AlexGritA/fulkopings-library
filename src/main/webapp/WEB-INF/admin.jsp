<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
  <title>Admin</title>
</head>
<body>

<h1>Admin</h1>

<!-- ========================= -->
<!-- FEL / MEDDELANDEN -->
<!-- ========================= -->
<c:if test="${not empty sessionScope.error}">
  <p style="color:red">${sessionScope.error}</p>
  <c:remove var="error" scope="session"/>
</c:if>

<c:if test="${not empty sessionScope.message}">
  <p style="color:green">${sessionScope.message}</p>
  <c:remove var="message" scope="session"/>
</c:if>

<hr>

<!-- ========================= -->
<!-- FORM: Skapa / Uppdatera bok -->
<!-- ========================= -->
<h2>${book != null ? "Redigera bok" : "Lägg till ny bok"}</h2>
<form action="${pageContext.request.contextPath}/admin" method="post">
  <input type="hidden" name="action" value="saveBook">
  <input type="hidden" name="mediaTypeId" value="1">

  <c:if test="${book != null}">
    <input type="hidden" name="id" value="${book.id}">
  </c:if>

  <label>
    Titel:
    <input type="text" name="title" value="${book != null ? book.title : ''}" required>
  </label>
  <br><br>

  <label>
    Författare:
    <input type="text" name="author" value="${book != null ? book.author : ''}">
  </label>
  <br><br>

  <label>
    ISBN:
    <input type="text" name="isbn" value="${book != null ? book.isbn : ''}">
  </label>
  <br><br>

  <button type="submit">${book != null ? "Spara ändringar" : "Lägg till bok"}</button>
</form>

<hr>

<!-- ========================= -->
<!-- LISTA MEDIA -->
<!-- ========================= -->
<h2>All media</h2>

<c:if test="${empty mediaList}">
  <p>Inga media hittades.</p>
</c:if>

<c:if test="${not empty mediaList}">
  <table border="1" cellpadding="6">
    <tr>
      <th>ID</th>
      <th>Titel</th>
      <th>Typ</th>
      <th>Tillgänglig</th>
      <th>Åtgärder</th>
    </tr>

    <c:forEach var="m" items="${mediaList}">
      <tr>
        <td>${m.id}</td>
        <td>${m.title}</td>
        <td>${m.mediaType.name}</td>
        <td>${m.available ? "Ja" : "Nej"}</td>
        <td>
            <a href="${pageContext.request.contextPath}/admin?action=editBook&id=${m.id}">Redigera</a>
            &nbsp;|&nbsp;
            <form action="${pageContext.request.contextPath}/admin" method="post" style="display:inline;">
              <input type="hidden" name="action" value="deleteBook">
              <input type="hidden" name="id" value="${m.id}">
              <button type="submit">Ta bort</button>
            </form>
        </td>
      </tr>
    </c:forEach>
  </table>
</c:if>

<hr>

<!-- ========================= -->
<!-- LISTA USERS -->
<!-- ========================= -->
<h2>Alla användare</h2>

<!-- Sök användare -->
<form action="${pageContext.request.contextPath}/admin" method="get" style="margin-bottom:10px;">
  <input type="hidden" name="action" value="searchUsers">
  <input type="text" name="q" value="${searchQuery}" placeholder="Sök användare...">
  <button type="submit">Sök</button>
</form>

<!-- Skapa / Redigera användare -->
<h3>${editUser != null ? 'Redigera användare' : 'Skapa ny användare'}</h3>
<form action="${pageContext.request.contextPath}/admin" method="post">
  <input type="hidden" name="action" value="saveUser">
  <c:if test="${editUser != null}">
    <input type="hidden" name="id" value="${editUser.id}">
  </c:if>
  <label>Namn: <input type="text" name="fullName" value="${editUser.fullName}" required></label><br><br>
  <label>Användarnamn: <input type="text" name="username" value="${editUser.username}" required></label><br><br>
  <label>Email: <input type="text" name="email" value="${editUser.email}" required></label><br><br>
  <label>Lösenord: <input type="password" name="password" placeholder="${editUser != null ? 'Lämna tomt för att behålla' : ''}"></label><br><br>
  <label>Roll:
    <select name="role">
      <option value="USER" ${editUser.role == 'USER' ? 'selected' : ''}>USER</option>
      <option value="ADMIN" ${editUser.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
    </select>
  </label><br><br>
  <button type="submit">${editUser != null ? 'Spara ändringar' : 'Skapa användare'}</button>
</form>
<br>
<c:if test="${editUser != null}">
  <form action="${pageContext.request.contextPath}/admin" method="post" style="display:inline;">
    <input type="hidden" name="action" value="deleteUser">
    <input type="hidden" name="id" value="${editUser.id}">
    <button type="submit" onclick="return confirm('Är du säker?')">Ta bort användare</button>
  </form>
</c:if>
<br>
<!-- Användartabell -->
<c:if test="${empty users}">
  <p>Inga användare hittades.</p>
</c:if>
<c:if test="${not empty users}">
  <table border="1" cellpadding="6">
    <tr>
      <th>ID</th><th>Användarnamn</th><th>Email</th><th>Roll</th><th>Åtgärder</th>
    </tr>
    <c:forEach var="user" items="${users}">
      <tr>
        <td>${user.id}</td>
        <td>${user.username}</td>
        <td>${user.email}</td>
        <td>${user.role}</td>
        <td>
          <a href="${pageContext.request.contextPath}/admin?action=editUser&id=${user.id}">Redigera</a>
          &nbsp;|&nbsp;
          <a href="${pageContext.request.contextPath}/admin?action=userLoans&userId=${user.id}">Visa lån</a>
        </td>
      </tr>
    </c:forEach>
  </table>
</c:if>

<!-- ========================= -->
<!-- VISA LÅN FÖR VALD USER -->
<!-- ========================= -->
<c:if test="${not empty selectedUser}">
  <h3>Lån för ${selectedUser.username}</h3>

  <h4>Aktiva lån</h4>
  <c:if test="${empty activeLoans}">
    <p>Inga aktiva lån.</p>
  </c:if>
  <c:if test="${not empty activeLoans}">
    <table border="1">
      <tr>
        <th>Media</th>
        <th>Lånedatum</th>
        <th>Återlämningsdatum</th>
      </tr>
      <c:forEach var="loan" items="${activeLoans}">
        <tr>
          <td>${loan.media.title}</td>
          <td>${loan.loanDate}</td>
          <td>${loan.dueDate}</td>
        </tr>
      </c:forEach>
    </table>
  </c:if>

  <h4>Historik</h4>
  <c:if test="${empty loanHistory}">
    <p>Ingen historik.</p>
  </c:if>
  <c:if test="${not empty loanHistory}">
    <table border="1">
      <tr>
        <th>Media</th>
        <th>Lånedatum</th>
        <th>Återlämnad</th>
      </tr>
      <c:forEach var="loan" items="${loanHistory}">
        <tr>
          <td>${loan.media.title}</td>
          <td>${loan.loanDate}</td>
          <td>${loan.returnDate}</td>
        </tr>
      </c:forEach>
    </table>
  </c:if>
</c:if>

<hr>

<form action="${pageContext.request.contextPath}/index.jsp" method="get">
  <button type="submit">Tillbaka till startsidan</button>
</form>

</body>
</html>