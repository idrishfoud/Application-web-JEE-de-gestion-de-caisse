<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Reçu cuisine n°${commande.id}"/>
<%@ include file="/WEB-INF/jsp/ticket/debut.jspf" %>
<div class="centre">*** CUISINE ***</div>
<hr>
<div class="gros">TABLE ${commande.table.numero}</div>
<div>Commande n°${commande.id} · ${commande.heureTexte}</div>
<div>Serveur : <c:out value="${commande.serveur.nom}"/></div>
<hr>
<table>
    <c:forEach var="l" items="${commande.lignes}">
        <tr><td class="gros" style="width:3em">${l.quantite} ×</td><td class="gros"><c:out value="${l.produit.nom}"/></td></tr>
    </c:forEach>
</table>
<c:if test="${not empty commande.remarque}"><hr><div>REMARQUE : <strong><c:out value="${commande.remarque}"/></strong></div></c:if>
<c:if test="${commande.statut == 'SAISIE' and sessionScope.utilisateur.role != 'CAISSIER'}">
    <div class="boutons">
        <form method="post" action="${ctx}/serveur/commande">
            <input type="hidden" name="action" value="statut">
            <input type="hidden" name="id" value="${commande.id}">
            <input type="hidden" name="statut" value="EN_PREPARATION">
            <input type="hidden" name="retour" value="/serveur/tables">
            <button type="submit">✔ Remis au chef → En préparation</button>
        </form>
    </div>
</c:if>
<%@ include file="/WEB-INF/jsp/ticket/fin.jspf" %>
