<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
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
<form action="books" method="get">
    <label for="q">Sök efter böcker, författare eller ISBN:</label><br>
    <input type="text" id="q" name="q" placeholder="Sök...">
    <button type="submit">Sök</button>
</form>

<!-- Lista alla böcker -->
<form action="books" method="get">
    <input type="hidden" name="action" value="list">
    <button type="submit">Visa alla böcker</button>
</form>

<!-- Navigering för login/registrera -->
<div class="nav-buttons">
    <form action="user" method="get" style="display:inline;">
        <button type="submit" name="action" value="login">Logga in</button>
    </form>

    <form action="user" method="get" style="display:inline;">
        <button type="submit" name="action" value="register">Registrera</button>
    </form>
</div>

</body>
</html>