<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Clôture"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Bilan du jour · ${bilan.jourTexte}</h1>

<div class="kpi">
    <div class="carte">Total des ventes<div class="valeur"><fmt:formatNumber value="${bilan.totalVentes}" pattern="#,##0.00"/> DH</div></div>
    <div class="carte">Espèces<div class="valeur"><fmt:formatNumber value="${bilan.totalEspeces}" pattern="#,##0.00"/> DH</div></div>
    <div class="carte">Carte<div class="valeur"><fmt:formatNumber value="${bilan.totalCarte}" pattern="#,##0.00"/> DH</div></div>
    <div class="carte">Pourboires<div class="valeur"><fmt:formatNumber value="${bilan.totalPourboires}" pattern="#,##0.00"/> DH</div></div>
    <div class="carte">Commandes payées<div class="valeur">${bilan.nbCommandes}</div></div>
    <div class="carte">Annulations<div class="valeur">${bilan.nbAnnulations}</div></div>
</div>

<div class="actions" style="margin:1rem 0">
    <c:choose>
        <c:when test="${not empty cloture}">
            <span class="flash ok" style="margin:0">Journée clôturée le ${cloture.dateClotureTexte} par <c:out value="${cloture.caissier.nom}"/>.</span>
        </c:when>
        <c:otherwise>
            <form method="post" action="${ctx}/caisse/cloture"
                  onsubmit="return confirm('Clôturer la journée ? Plus aucun paiement ne sera accepté aujourd\'hui.')">
                <button class="btn danger" type="submit">Clôturer la journée</button>
            </form>
        </c:otherwise>
    </c:choose>
    <a class="btn secondaire" href="${ctx}/ticket/bilan">Imprimer le bilan</a>
</div>

<div class="deux-colonnes">
    <div>
        <h2>Paiements du jour</h2>
        <c:if test="${empty paiements}"><p class="aide">Aucun paiement aujourd'hui.</p></c:if>
        <c:if test="${not empty paiements}">
        <div class="defile">
        <table class="liste">
            <tr><th>Heure</th><th>Table</th><th>Mode</th><th class="nombre">Montant</th><th class="nombre">Pourboire</th><th>Caissier</th></tr>
            <c:forEach var="p" items="${paiements}">
                <tr><td>${p.dateTexte}</td><td>${p.commande.table.numero}</td><td>${p.mode.libelle}</td>
                    <td class="nombre"><fmt:formatNumber value="${p.montant}" pattern="#,##0.00"/></td>
                    <td class="nombre"><fmt:formatNumber value="${p.pourboire}" pattern="#,##0.00"/></td>
                    <td><c:out value="${p.caissier.nom}"/></td></tr>
            </c:forEach>
        </table>
        </div>
        </c:if>
    </div>
    <div>
        <h2>Clôtures précédentes</h2>
        <table class="liste">
            <tr><th>Jour</th><th class="nombre">Ventes</th><th class="nombre">Cdes</th></tr>
            <c:forEach var="h" items="${historique}" end="13">
                <tr><td>${h.jourTexte}</td>
                    <td class="nombre"><fmt:formatNumber value="${h.totalVentes}" pattern="#,##0.00"/></td>
                    <td class="nombre">${h.nbCommandes}</td></tr>
            </c:forEach>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
