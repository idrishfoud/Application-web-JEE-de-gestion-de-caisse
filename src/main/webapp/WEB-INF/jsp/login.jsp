<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Connexion · Caisse</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<main>
    <div class="carte connexion">
        <h1>☕ Gestion de caisse</h1>
        <c:if test="${not empty erreur}"><p class="flash ko">${erreur}</p></c:if>
        <form method="post" action="${pageContext.request.contextPath}/login">
            <label for="login">Identifiant</label>
            <input type="text" id="login" name="login" value="<c:out value='${login}'/>" autocomplete="username" required autofocus>
            <label for="mdp">Mot de passe</label>
            <input type="password" id="mdp" name="motDePasse" autocomplete="current-password" required>
            <p><button class="btn large" type="submit">Se connecter</button></p>
        </form>
    </div>
</main>
</body>
</html>
