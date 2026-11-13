<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Caisse"/>
<c:set var="rafraichir" value="60"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Caisse</h1>
<c:choose>
    <c:when test="${empty caisseJour}">
        <p class="flash ko">La caisse n'est pas ouverte : aucun paiement n'est possible.
            <a class="btn petit" href="${ctx}/caisse/session">Ouvrir la caisse</a></p>
    </c:when>
    <c:when test="${not caisseJour.ouverte}">
        <p class="flash ko">La caisse est fermée : plus aucun paiement n'est accepté aujourd'hui.</p>
    </c:when>
</c:choose>

<div class="deux-colonnes">
    <div>
        <div class="montants carte">
            <div>Ventes du jour<strong><fmt:formatNumber value="${bilan.totalVentes}" pattern="#,##0.00"/> DH</strong></div>
            <div>Espèces<strong><fmt:formatNumber value="${bilan.totalEspeces}" pattern="#,##0.00"/> DH</strong></div>
            <div>Pourboires<strong><fmt:formatNumber value="${bilan.totalPourboires}" pattern="#,##0.00"/> DH</strong></div>
        </div>

        <h2>Commandes à encaisser</h2>
        <c:if test="${empty commandes}"><p class="aide">Aucune commande ouverte.</p></c:if>
        <c:if test="${not empty commandes}">
        <div class="defile">
        <table class="liste">
            <tr><th>Table</th><th>N°</th><th>Serveur</th><th>Heure</th><th>Statut</th>
                <th class="nombre">Total</th><th class="nombre">Reste</th><th></th></tr>
            <c:forEach var="c" items="${commandes}">
                <tr>
                    <td><strong>${c.table.numero}</strong></td>
                    <td>${c.id}</td>
                    <td><c:out value="${c.serveur.nom}"/></td>
                    <td>${c.heureTexte}</td>
                    <td><span class="badge ${c.statut}">${c.statut.libelle}</span></td>
                    <td class="nombre"><fmt:formatNumber value="${c.total}" pattern="#,##0.00"/></td>
                    <td class="nombre"><fmt:formatNumber value="${c.resteAPayer}" pattern="#,##0.00"/></td>
                    <td><a class="btn petit" href="${ctx}/caisse/encaisser?id=${c.id}">Encaisser</a></td>
                </tr>
            </c:forEach>
        </table>
        </div>
        </c:if>
    </div>

    <%@ include file="/WEB-INF/jsp/caisse/calculatrice.jspf" %>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
