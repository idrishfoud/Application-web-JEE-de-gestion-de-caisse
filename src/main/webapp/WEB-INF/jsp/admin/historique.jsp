<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Historique"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Historique des commandes</h1>
<form class="carte ligne-form" method="get" action="${ctx}/admin/historique">
    <div><label for="du">Du</label><input type="date" id="du" name="du" value="${du}"></div>
    <div><label for="au">Au</label><input type="date" id="au" name="au" value="${au}"></div>
    <div><label for="st">Statut</label>
        <select id="st" name="statut">
            <option value="">Tous</option>
            <c:forEach var="s" items="${statuts}"><option value="${s}" ${s == statut ? 'selected' : ''}>${s.libelle}</option></c:forEach>
        </select></div>
    <button class="btn" type="submit">Filtrer</button>
</form>

<p class="aide">${commandes.size()} commande(s)</p>
<div class="defile">
<table class="liste">
    <tr><th>N°</th><th>Date</th><th>Table</th><th>Serveur</th><th>Statut</th><th class="nombre">Articles</th>
        <th class="nombre">Total</th><th class="nombre">Version</th><th></th></tr>
    <c:forEach var="c" items="${commandes}">
        <tr>
            <td>${c.id}</td><td>${c.dateCreationTexte}</td><td>${c.table.numero}</td><td><c:out value="${c.serveur.nom}"/></td>
            <td><span class="badge ${c.statut}">${c.statut.libelle}</span></td>
            <td class="nombre">${c.nombreArticles}</td>
            <td class="nombre"><fmt:formatNumber value="${c.total}" pattern="#,##0.00"/></td>
            <td class="nombre">${c.version > 1 ? c.version : ''}</td>
            <td><a class="btn petit secondaire" href="${ctx}/commandes/detail?id=${c.id}">Détail</a></td>
        </tr>
    </c:forEach>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
