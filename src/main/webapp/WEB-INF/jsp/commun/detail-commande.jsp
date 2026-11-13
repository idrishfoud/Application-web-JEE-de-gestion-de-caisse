<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Commande ${commande.id}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Commande n°${commande.id} · Table ${commande.table.numero}
    <span class="badge ${commande.statut}">${commande.statut.libelle}</span></h1>
<p class="aide">Serveur : <c:out value="${commande.serveur.nom}"/> · créée le ${commande.dateCreationTexte}
    <c:if test="${not empty commande.remarque}"> · Remarque : <c:out value="${commande.remarque}"/></c:if>
    <c:if test="${not empty commande.motifAnnulation}"> · Motif d'annulation : <c:out value="${commande.motifAnnulation}"/></c:if>
</p>

<div class="deux-colonnes">
    <div>
        <h2>Articles</h2>
        <table class="liste">
            <tr><th>Produit</th><th class="nombre">Qté</th><th class="nombre">Prix unitaire</th><th class="nombre">Sous-total</th></tr>
            <c:forEach var="l" items="${commande.lignes}">
                <tr><td><c:out value="${l.produit.nom}"/></td><td class="nombre">${l.quantite}</td>
                    <td class="nombre"><fmt:formatNumber value="${l.prixUnitaire}" pattern="#,##0.00"/></td>
                    <td class="nombre"><fmt:formatNumber value="${l.sousTotal}" pattern="#,##0.00"/></td></tr>
            </c:forEach>
            <tr><th colspan="3">Total</th><th class="nombre"><fmt:formatNumber value="${commande.total}" pattern="#,##0.00"/> DH</th></tr>
        </table>

        <h2>Paiements</h2>
        <c:if test="${empty commande.paiements}"><p class="aide">Aucun paiement.</p></c:if>
        <c:if test="${not empty commande.paiements}">
            <table class="liste">
                <tr><th>Date</th><th>Mode</th><th class="nombre">Montant</th><th class="nombre">Pourboire</th><th class="nombre">Reçu</th><th class="nombre">Rendu</th><th>Caissier</th></tr>
                <c:forEach var="p" items="${commande.paiements}">
                    <tr><td>${p.dateTexte}</td><td>${p.mode.libelle}</td>
                        <td class="nombre"><fmt:formatNumber value="${p.montant}" pattern="#,##0.00"/></td>
                        <td class="nombre"><fmt:formatNumber value="${p.pourboire}" pattern="#,##0.00"/></td>
                        <td class="nombre"><fmt:formatNumber value="${p.montantRecu}" pattern="#,##0.00"/></td>
                        <td class="nombre"><fmt:formatNumber value="${p.renduMonnaie}" pattern="#,##0.00"/></td>
                        <td><c:out value="${p.caissier.nom}"/></td></tr>
                </c:forEach>
            </table>
        </c:if>
    </div>

    <div class="carte">
        <h2 style="margin-top:0">Historique des modifications</h2>
        <c:if test="${empty versions}"><p class="aide">Aucune modification.</p></c:if>
        <c:forEach var="v" items="${versions}">
            <p><strong>Version ${v.key}</strong> · ${v.value[0].dateTexte} · <c:out value="${v.value[0].auteur.nom}"/>
               <a class="btn petit secondaire" href="${ctx}/ticket/modification?id=${commande.id}&version=${v.key}">Bon</a></p>
            <ul>
                <c:forEach var="m" items="${v.value}"><li><c:out value="${m.description}"/></li></c:forEach>
            </ul>
        </c:forEach>
        <div class="actions">
            <a class="btn petit secondaire" href="${ctx}/ticket/cuisine?id=${commande.id}">Reçu cuisine</a>
            <a class="btn petit secondaire" href="${ctx}/ticket/client?id=${commande.id}">Ticket client</a>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
