<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Produits"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Produits</h1>
<div class="deux-colonnes">
    <div class="defile">
    <table class="liste">
        <tr><th>Produit</th><th>Catégorie</th><th class="nombre">Prix</th><th>Stock</th><th></th></tr>
        <c:forEach var="p" items="${produits}">
            <tr class="${p.disponible ? '' : 'inactif'}">
                <td><c:out value="${p.nom}"/> <c:if test="${not p.disponible}"><span class="badge">indisponible</span></c:if></td>
                <td><c:out value="${p.categorie.nom}"/></td>
                <td class="nombre"><fmt:formatNumber value="${p.prix}" pattern="#,##0.00"/></td>
                <td><c:choose>
                    <c:when test="${p.suiviStock}">${p.quantiteStock}<c:if test="${p.alerte}"> <span class="badge alerte">bas</span></c:if></c:when>
                    <c:otherwise><span class="aide">non suivi</span></c:otherwise>
                </c:choose></td>
                <td class="actions">
                    <a class="btn petit secondaire" href="${ctx}/admin/produits?edit=${p.id}">Modifier</a>
                    <form method="post" action="${ctx}/admin/produits" onsubmit="return confirm('Supprimer ce produit ?')">
                        <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="${p.id}">
                        <button class="btn petit danger" type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
    </div>

    <form class="carte" method="post" action="${ctx}/admin/produits">
        <h2 style="margin-top:0">${empty edition ? 'Nouveau produit' : 'Modifier le produit'}</h2>
        <c:if test="${not empty edition}"><input type="hidden" name="id" value="${edition.id}"></c:if>
        <label for="nom">Nom</label>
        <input type="text" id="nom" name="nom" value="<c:out value='${edition.nom}'/>" required maxlength="100">
        <label for="prix">Prix (DH)</label>
        <input type="text" id="prix" name="prix" value="${edition.prix}" inputmode="decimal" required>
        <label for="cat">Catégorie</label>
        <select id="cat" name="categorieId" required>
            <c:forEach var="cat" items="${categories}">
                <option value="${cat.id}" ${edition.categorie.id == cat.id ? 'selected' : ''}><c:out value="${cat.nom}"/></option>
            </c:forEach>
        </select>
        <label class="case"><input type="checkbox" name="disponible" ${empty edition or edition.disponible ? 'checked' : ''}> Disponible à la vente</label>
        <label class="case"><input type="checkbox" name="suiviStock" ${edition.suiviStock ? 'checked' : ''}> Suivre le stock</label>
        <c:if test="${empty edition}">
            <label for="stock">Stock initial</label>
            <input type="number" id="stock" name="stockInitial" value="0" min="0">
        </c:if>
        <label for="seuil">Seuil d'alerte</label>
        <input type="number" id="seuil" name="seuilAlerte" value="${empty edition ? 5 : edition.seuilAlerte}" min="0">
        <c:if test="${not empty edition}"><p class="aide">Le stock se modifie depuis la page Stock (réapprovisionnement / inventaire).
            Changer le prix ne modifie pas les commandes passées.</p></c:if>
        <p class="actions"><button class="btn" type="submit">Enregistrer</button>
            <c:if test="${not empty edition}"><a class="btn secondaire" href="${ctx}/admin/produits">Annuler</a></c:if></p>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
