<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Stock"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Stock</h1>
<p class="aide">Seuls les produits marqués « Suivre le stock » apparaissent ici. Les ventes et annulations mettent le stock à jour automatiquement.</p>
<div class="defile">
<table class="liste">
    <tr><th>Produit</th><th class="nombre">En stock</th><th class="nombre">Seuil</th><th>Réapprovisionner</th><th>Inventaire (quantité réelle / seuil)</th></tr>
    <c:forEach var="p" items="${produits}">
        <tr class="${p.alerte ? 'alerte' : ''}">
            <td><c:out value="${p.nom}"/> <c:if test="${p.alerte}"><span class="badge alerte">stock bas</span></c:if></td>
            <td class="nombre"><strong>${p.quantiteStock}</strong></td>
            <td class="nombre">${p.seuilAlerte}</td>
            <td>
                <form class="ligne-form" method="post" action="${ctx}/admin/stock">
                    <input type="hidden" name="produitId" value="${p.id}">
                    <input type="number" name="quantite" min="1" placeholder="+ quantité" required aria-label="Quantité reçue">
                    <button class="btn petit" type="submit">Ajouter</button>
                </form>
            </td>
            <td>
                <form class="ligne-form" method="post" action="${ctx}/admin/stock">
                    <input type="hidden" name="action" value="ajuster">
                    <input type="hidden" name="produitId" value="${p.id}">
                    <input type="number" name="quantite" min="0" value="${p.quantiteStock}" required aria-label="Quantité réelle">
                    <input type="number" name="seuil" min="0" value="${p.seuilAlerte}" aria-label="Seuil d'alerte">
                    <button class="btn petit secondaire" type="submit">Corriger</button>
                </form>
            </td>
        </tr>
    </c:forEach>
</table>
</div>

<h2>Derniers mouvements</h2>
<div class="defile">
<table class="liste">
    <tr><th>Date</th><th>Produit</th><th>Type</th><th class="nombre">Quantité</th><th>Par</th></tr>
    <c:forEach var="m" items="${mouvements}">
        <tr><td>${m.dateTexte}</td><td><c:out value="${m.produit.nom}"/></td><td>${m.type}</td>
            <td class="nombre">${m.quantite > 0 ? '+' : ''}${m.quantite}</td><td><c:out value="${m.utilisateur.nom}"/></td></tr>
    </c:forEach>
</table>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
