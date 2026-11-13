<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Bon de modification n°${commande.id}"/>
<%@ include file="/WEB-INF/jsp/ticket/debut.jspf" %>
<div class="centre gros">${commande.statut == 'ANNULEE' ? '!!! ANNULATION !!!' : '*** MODIFICATION ***'}</div>
<hr>
<div class="gros">TABLE ${commande.table.numero}</div>
<div>Commande n°${commande.id} · version ${version}</div>
<c:if test="${not empty changements}">
    <div>Par : <c:out value="${changements[0].auteur.nom}"/> · ${changements[0].dateTexte}</div>
</c:if>
<hr>
<c:if test="${empty changements}"><div>Aucun changement pour cette version.</div></c:if>
<c:forEach var="m" items="${changements}">
    <div class="gros"><c:out value="${m.description}"/></div>
</c:forEach>
<c:if test="${commande.statut != 'ANNULEE'}">
    <hr>
    <div>Commande complète après modification :</div>
    <table>
        <c:forEach var="l" items="${commande.lignes}">
            <tr><td style="width:3em">${l.quantite} ×</td><td><c:out value="${l.produit.nom}"/></td></tr>
        </c:forEach>
    </table>
</c:if>
<%@ include file="/WEB-INF/jsp/ticket/fin.jspf" %>
