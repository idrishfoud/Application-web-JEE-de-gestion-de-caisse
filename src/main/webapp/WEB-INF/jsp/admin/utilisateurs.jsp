<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Utilisateurs"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Utilisateurs</h1>
<div class="deux-colonnes">
    <div class="defile">
    <table class="liste">
        <tr><th>Nom</th><th>Identifiant</th><th>Rôle</th><th>État</th><th></th></tr>
        <c:forEach var="u" items="${utilisateurs}">
            <tr class="${u.actif ? '' : 'inactif'}">
                <td><c:out value="${u.nom}"/></td>
                <td><c:out value="${u.login}"/></td>
                <td>${u.role.libelle}</td>
                <td>${u.actif ? 'actif' : 'désactivé'}</td>
                <td><a class="btn petit secondaire" href="${ctx}/admin/utilisateurs?edit=${u.id}">Modifier</a></td>
            </tr>
        </c:forEach>
    </table>
    <p class="aide">Un compte n'est jamais supprimé (il est lié aux commandes passées) : on le désactive.</p>
    </div>
    <form class="carte" method="post" action="${ctx}/admin/utilisateurs" autocomplete="off">
        <h2 style="margin-top:0">${empty edition ? 'Nouvel utilisateur' : 'Modifier le compte'}</h2>
        <c:if test="${not empty edition}"><input type="hidden" name="id" value="${edition.id}"></c:if>
        <label for="nom">Nom</label>
        <input type="text" id="nom" name="nom" value="<c:out value='${edition.nom}'/>" required maxlength="100">
        <label for="login">Identifiant</label>
        <input type="text" id="login" name="login" value="<c:out value='${edition.login}'/>" required maxlength="50">
        <label for="mdp">Mot de passe ${empty edition ? '' : '(laisser vide pour ne pas changer)'}</label>
        <input type="password" id="mdp" name="motDePasse" autocomplete="new-password" ${empty edition ? 'required' : ''} minlength="4">
        <label for="role">Rôle</label>
        <select id="role" name="role" required>
            <c:forEach var="r" items="${roles}">
                <option value="${r}" ${edition.role == r ? 'selected' : ''}>${r.libelle}</option>
            </c:forEach>
        </select>
        <label class="case"><input type="checkbox" name="actif" ${empty edition or edition.actif ? 'checked' : ''}> Compte actif</label>
        <p class="actions"><button class="btn" type="submit">Enregistrer</button>
            <c:if test="${not empty edition}"><a class="btn secondaire" href="${ctx}/admin/utilisateurs">Annuler</a></c:if></p>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
