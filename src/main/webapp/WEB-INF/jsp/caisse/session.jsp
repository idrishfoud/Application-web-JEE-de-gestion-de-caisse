<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Ouvrir / Fermer la caisse"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Caisse du ${bilan.jourTexte}
    <c:choose>
        <c:when test="${empty caisseJour}"><span class="badge ANNULEE">fermée (pas encore ouverte)</span></c:when>
        <c:when test="${caisseJour.ouverte}"><span class="badge PRETE">ouverte</span></c:when>
        <c:otherwise><span class="badge PAYEE">fermée</span></c:otherwise>
    </c:choose>
</h1>

<%-- 1) Pas encore ouverte : formulaire d'ouverture --%>
<c:if test="${empty caisseJour}">
    <form class="carte" method="post" action="${ctx}/caisse/session" style="max-width:420px">
        <h2 style="margin-top:0">Ouvrir la caisse</h2>
        <p class="aide">Comptez la monnaie mise dans le tiroir en début de journée. Aucun paiement n'est accepté tant que la caisse n'est pas ouverte.</p>
        <input type="hidden" name="action" value="ouvrir">
        <label for="fond">Fond de caisse (DH)</label>
        <input type="text" id="fond" name="fondDeCaisse" value="500" inputmode="decimal" required>
        <p><button class="btn large" type="submit">Ouvrir la caisse</button></p>
    </form>
</c:if>

<%-- 2) Ouverte ou fermée : bilan --%>
<c:if test="${not empty caisseJour}">
    <p class="aide">Ouverte le ${caisseJour.dateOuvertureTexte} par <c:out value="${caisseJour.ouvertePar.nom}"/>
        avec un fond de caisse de <fmt:formatNumber value="${caisseJour.fondDeCaisse}" pattern="#,##0.00"/> DH
        <c:if test="${not caisseJour.ouverte}"> · fermée le ${caisseJour.dateFermetureTexte} par <c:out value="${caisseJour.fermeePar.nom}"/></c:if>
    </p>
    <div class="kpi">
        <div class="carte">Total des ventes<div class="valeur"><fmt:formatNumber value="${bilan.totalVentes}" pattern="#,##0.00"/> DH</div></div>
        <div class="carte">Espèces<div class="valeur"><fmt:formatNumber value="${bilan.totalEspeces}" pattern="#,##0.00"/> DH</div></div>
        <div class="carte">Carte<div class="valeur"><fmt:formatNumber value="${bilan.totalCarte}" pattern="#,##0.00"/> DH</div></div>
        <div class="carte">Espèces attendues dans le tiroir<div class="valeur"><fmt:formatNumber value="${bilan.especesAttendues}" pattern="#,##0.00"/> DH</div>
            <div class="aide">fond de caisse + ventes en espèces</div></div>
        <div class="carte">Pourboires<div class="valeur"><fmt:formatNumber value="${bilan.totalPourboires}" pattern="#,##0.00"/> DH</div></div>
        <div class="carte">Commandes payées / annulées<div class="valeur">${bilan.nbCommandes} / ${bilan.nbAnnulations}</div></div>
    </div>

    <div class="actions" style="margin:1rem 0">
        <c:if test="${caisseJour.ouverte}">
            <form method="post" action="${ctx}/caisse/session"
                  onsubmit="return confirm('Fermer la caisse ? Plus aucun paiement ne sera accepté aujourd\'hui.')">
                <input type="hidden" name="action" value="fermer">
                <button class="btn danger" type="submit">Fermer la caisse</button>
            </form>
        </c:if>
        <a class="btn secondaire" href="${ctx}/ticket/bilan">Imprimer le bilan</a>
    </div>
</c:if>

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
        <h2>Journées précédentes</h2>
        <table class="liste">
            <tr><th>Jour</th><th class="nombre">Ventes</th><th class="nombre">Cdes</th></tr>
            <c:forEach var="h" items="${historique}">
                <tr><td>${h.jourTexte}</td>
                    <td class="nombre"><fmt:formatNumber value="${h.totalVentes}" pattern="#,##0.00"/></td>
                    <td class="nombre">${h.nbCommandes}</td></tr>
            </c:forEach>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
