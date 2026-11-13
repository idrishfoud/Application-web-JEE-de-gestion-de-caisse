<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Table ${table.numero}"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>

<c:choose>
<c:when test="${not empty commande and not commande.ouverte}">
    <div class="carte">
        <h1>Commande n°${commande.id} · Table ${table.numero}</h1>
        <p>Cette commande est <span class="badge ${commande.statut}">${commande.statut.libelle}</span> : elle ne peut plus être modifiée.</p>
        <a class="btn" href="${ctx}/commandes/detail?id=${commande.id}">Voir le détail</a>
    </div>
</c:when>
<c:otherwise>

<h1>
    Table ${table.numero}
    <c:if test="${not empty commande}">
        · commande n°${commande.id} <span class="badge ${commande.statut}">${commande.statut.libelle}</span>
    </c:if>
</h1>
<c:if test="${not empty commande}">
    <p class="aide">Modifiez les quantités puis validez : seul ce qui change sera imprimé sur le bon de modification pour la cuisine.</p>
</c:if>

<form method="post" action="${ctx}/serveur/commande" id="formCommande">
    <input type="hidden" name="action" value="enregistrer">
    <input type="hidden" name="table" value="${table.id}">
    <c:if test="${not empty commande}"><input type="hidden" name="id" value="${commande.id}"></c:if>

    <c:forEach var="cat" items="${categories}">
        <h2 class="categorie-titre"><c:out value="${cat.nom}"/></h2>
        <c:forEach var="p" items="${cat.produits}">
            <c:set var="q" value="${empty quantites[p.id] ? 0 : quantites[p.id]}"/>
            <%-- Un produit indisponible n'est affiché que s'il est déjà dans la commande (pour pouvoir le retirer) --%>
            <c:if test="${p.disponible or q > 0}">
                <div class="produit ${q > 0 ? 'choisi' : ''} ${p.disponible ? '' : 'indispo'}">
                    <span class="nom">
                        <c:out value="${p.nom}"/>
                        <c:if test="${p.suiviStock}"><span class="aide">(stock ${p.quantiteStock})</span></c:if>
                        <c:if test="${not p.disponible}"><span class="badge alerte">indisponible</span></c:if>
                    </span>
                    <span class="prix"><fmt:formatNumber value="${p.prix}" pattern="#,##0.00"/> DH</span>
                    <span class="compteur">
                        <button type="button" data-delta="-1" aria-label="moins">−</button>
                        <input type="number" name="q_${p.id}" value="${q}" min="0" data-prix="${p.prix}" inputmode="numeric">
                        <button type="button" data-delta="1" aria-label="plus" ${p.disponible ? '' : 'disabled'}>+</button>
                    </span>
                </div>
            </c:if>
        </c:forEach>
    </c:forEach>

    <label for="remarque">Remarque pour la cuisine</label>
    <textarea id="remarque" name="remarque" rows="2" placeholder="ex. café sans sucre, pizza bien cuite"><c:out value="${commande.remarque}"/></textarea>

    <div class="recap-fixe actions">
        <span class="total">Total : <span id="total">0,00</span> DH</span>
        <button class="btn" type="submit">${empty commande ? 'Valider et imprimer le reçu' : 'Enregistrer la modification'}</button>
        <a class="btn secondaire" href="${ctx}/serveur/tables">Retour</a>
    </div>
</form>

<c:if test="${not empty commande}">
    <div class="grille" style="margin-top:1.5rem">
        <div class="carte">
            <h2>Statut</h2>
            <div class="actions">
                <c:if test="${not empty commande.statut.suivant()}">
                    <form method="post" action="${ctx}/serveur/commande">
                        <input type="hidden" name="action" value="statut">
                        <input type="hidden" name="id" value="${commande.id}">
                        <input type="hidden" name="statut" value="${commande.statut.suivant()}">
                        <input type="hidden" name="retour" value="/serveur/commande?id=${commande.id}">
                        <button class="btn or" type="submit">Passer à « ${commande.statut.suivant().libelle} »</button>
                    </form>
                </c:if>
                <a class="btn secondaire" href="${ctx}/ticket/cuisine?id=${commande.id}">Réimprimer le reçu</a>
                <a class="btn secondaire" href="${ctx}/commandes/detail?id=${commande.id}">Historique</a>
            </div>
        </div>
        <div class="carte">
            <h2>Annuler la commande</h2>
            <form method="post" action="${ctx}/serveur/commande" onsubmit="return confirm('Annuler toute la commande ?')">
                <input type="hidden" name="action" value="annuler">
                <input type="hidden" name="id" value="${commande.id}">
                <input type="text" name="motif" placeholder="Motif (obligatoire)" required>
                <p><button class="btn danger" type="submit">Annuler la commande</button></p>
            </form>
        </div>
    </div>
</c:if>

<script>
    // Boutons + / − et total en direct (le vrai calcul est refait côté serveur)
    const form = document.getElementById('formCommande');
    function majTotal() {
        let total = 0;
        form.querySelectorAll('input[data-prix]').forEach(i => {
            const q = Math.max(0, parseInt(i.value || '0', 10) || 0);
            total += q * parseFloat(i.dataset.prix);
            i.closest('.produit').classList.toggle('choisi', q > 0);
        });
        document.getElementById('total').textContent = total.toFixed(2).replace('.', ',');
    }
    form.addEventListener('click', e => {
        const b = e.target.closest('button[data-delta]');
        if (!b) return;
        const input = b.parentElement.querySelector('input');
        input.value = Math.max(0, (parseInt(input.value || '0', 10) || 0) + parseInt(b.dataset.delta, 10));
        majTotal();
    });
    form.addEventListener('input', majTotal);
    majTotal();
</script>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
