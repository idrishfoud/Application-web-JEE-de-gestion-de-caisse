<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Encaisser"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Encaisser · Table ${commande.table.numero} <span class="aide">commande n°${commande.id}</span>
    <span class="badge ${commande.statut}">${commande.statut.libelle}</span></h1>

<div class="deux-colonnes">
    <div>
        <table class="liste">
            <tr><th>Produit</th><th class="nombre">Qté</th><th class="nombre">P.U.</th><th class="nombre">Sous-total</th></tr>
            <c:forEach var="l" items="${commande.lignes}">
                <tr><td><c:out value="${l.produit.nom}"/></td><td class="nombre">${l.quantite}</td>
                    <td class="nombre"><fmt:formatNumber value="${l.prixUnitaire}" pattern="#,##0.00"/></td>
                    <td class="nombre"><fmt:formatNumber value="${l.sousTotal}" pattern="#,##0.00"/></td></tr>
            </c:forEach>
        </table>

        <div class="montants carte" style="margin-top:1rem">
            <div>Total<strong><fmt:formatNumber value="${commande.total}" pattern="#,##0.00"/></strong></div>
            <div>Déjà payé<strong><fmt:formatNumber value="${commande.totalPaye}" pattern="#,##0.00"/></strong></div>
            <div>Reste à payer<strong><fmt:formatNumber value="${commande.resteAPayer}" pattern="#,##0.00"/></strong></div>
        </div>

        <c:if test="${not empty commande.paiements}">
            <h2>Paiements enregistrés</h2>
            <table class="liste">
                <tr><th>Heure</th><th>Mode</th><th class="nombre">Montant</th><th class="nombre">Pourboire</th><th class="nombre">Rendu</th></tr>
                <c:forEach var="p" items="${commande.paiements}">
                    <tr><td>${p.dateTexte}</td><td>${p.mode.libelle}</td>
                        <td class="nombre"><fmt:formatNumber value="${p.montant}" pattern="#,##0.00"/></td>
                        <td class="nombre"><fmt:formatNumber value="${p.pourboire}" pattern="#,##0.00"/></td>
                        <td class="nombre"><fmt:formatNumber value="${p.renduMonnaie}" pattern="#,##0.00"/></td></tr>
                </c:forEach>
            </table>
        </c:if>
    </div>

    <div class="carte">
        <c:choose>
            <c:when test="${commande.ouverte}">
                <h2 style="margin-top:0">Nouveau paiement</h2>
                <form method="post" action="${ctx}/caisse/encaisser" id="formPaiement">
                    <input type="hidden" name="id" value="${commande.id}">
                    <label>Mode</label>
                    <div class="actions">
                        <c:forEach var="m" items="${modes}" varStatus="s">
                            <label class="case"><input type="radio" name="mode" value="${m}" ${s.first ? 'checked' : ''}> ${m.libelle}</label>
                        </c:forEach>
                    </div>

                    <label for="parts">Partager l'addition</label>
                    <div class="ligne-form">
                        <input type="number" id="parts" min="1" value="1" aria-label="Nombre de personnes">
                        <button class="btn petit secondaire" type="button" id="partager">÷ personnes</button>
                    </div>

                    <label for="montant">Montant payé (DH)</label>
                    <input type="text" id="montant" name="montant" value="${commande.resteAPayer}" inputmode="decimal" required>

                    <label for="pourboire">Pourboire (DH)</label>
                    <input type="text" id="pourboire" name="pourboire" value="0" inputmode="decimal">

                    <div id="blocRecu">
                        <label for="recu">Montant reçu en espèces (DH)</label>
                        <input type="text" id="recu" name="montantRecu" inputmode="decimal" placeholder="ex. 200">
                        <p>Rendu : <span class="rendu" id="rendu">0,00</span> DH</p>
                    </div>
                    <button class="btn large" type="submit">Enregistrer le paiement</button>
                </form>
            </c:when>
            <c:otherwise>
                <h2 style="margin-top:0">Commande ${commande.statut.libelle.toLowerCase()}</h2>
            </c:otherwise>
        </c:choose>
        <p class="actions" style="margin-top:1rem">
            <a class="btn secondaire" href="${ctx}/ticket/client?id=${commande.id}">Ticket client</a>
            <a class="btn secondaire" href="${ctx}/caisse">Retour à la caisse</a>
        </p>
    </div>
</div>

<script>
(function () {
    const f = document.getElementById('formPaiement');
    if (!f) return;
    const reste = ${commande.resteAPayer};
    const nombre = id => parseFloat((document.getElementById(id).value || '0').replace(',', '.')) || 0;
    function maj() {
        const especes = f.querySelector('input[name=mode]:checked').value === 'ESPECES';
        document.getElementById('blocRecu').style.display = especes ? '' : 'none';
        const rendu = nombre('recu') - nombre('montant') - nombre('pourboire');
        document.getElementById('rendu').textContent = (rendu > 0 ? rendu : 0).toFixed(2).replace('.', ',');
    }
    document.getElementById('partager').addEventListener('click', () => {
        const n = Math.max(1, parseInt(document.getElementById('parts').value, 10) || 1);
        // arrondi au centime supérieur : la dernière personne paie le reste exact
        document.getElementById('montant').value = Math.min(reste, Math.ceil(reste * 100 / n) / 100).toFixed(2);
        maj();
    });
    f.addEventListener('input', maj);
    f.addEventListener('change', maj);
    maj();
})();
</script>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
