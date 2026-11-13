<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Ticket n°${commande.id}"/>
<%@ include file="/WEB-INF/jsp/ticket/debut.jspf" %>
<div class="centre">Merci de votre visite !</div>
<hr>
<div>Table ${commande.table.numero} · Commande n°${commande.id}</div>
<div>${commande.dateCreationTexte} · Serveur : <c:out value="${commande.serveur.nom}"/></div>
<hr>
<table>
    <c:forEach var="l" items="${commande.lignes}">
        <tr><td>${l.quantite} × <c:out value="${l.produit.nom}"/></td>
            <td class="n"><fmt:formatNumber value="${l.sousTotal}" pattern="#,##0.00"/></td></tr>
    </c:forEach>
</table>
<hr>
<table>
    <tr><td class="gros">TOTAL</td><td class="n gros"><fmt:formatNumber value="${commande.total}" pattern="#,##0.00"/> DH</td></tr>
    <c:forEach var="p" items="${commande.paiements}">
        <tr><td>${p.mode.libelle}</td><td class="n"><fmt:formatNumber value="${p.montant}" pattern="#,##0.00"/></td></tr>
        <c:if test="${p.pourboire > 0}"><tr><td>&nbsp; Pourboire</td><td class="n"><fmt:formatNumber value="${p.pourboire}" pattern="#,##0.00"/></td></tr></c:if>
        <c:if test="${p.mode == 'ESPECES'}">
            <tr><td>&nbsp; Reçu</td><td class="n"><fmt:formatNumber value="${p.montantRecu}" pattern="#,##0.00"/></td></tr>
            <tr><td>&nbsp; Rendu</td><td class="n"><fmt:formatNumber value="${p.renduMonnaie}" pattern="#,##0.00"/></td></tr>
        </c:if>
    </c:forEach>
    <c:if test="${commande.resteAPayer > 0}">
        <tr><td class="gros">RESTE À PAYER</td><td class="n gros"><fmt:formatNumber value="${commande.resteAPayer}" pattern="#,##0.00"/></td></tr>
    </c:if>
</table>
<%@ include file="/WEB-INF/jsp/ticket/fin.jspf" %>
