<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Catégories"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Catégories</h1>
<div class="deux-colonnes">
    <table class="liste">
        <tr><th>Nom</th><th class="nombre">Produits</th><th></th></tr>
        <c:forEach var="cat" items="${categories}">
            <tr>
                <td><c:out value="${cat.nom}"/></td>
                <td class="nombre">${cat.produits.size()}</td>
                <td class="actions">
                    <a class="btn petit secondaire" href="${ctx}/admin/categories?edit=${cat.id}">Modifier</a>
                    <form method="post" action="${ctx}/admin/categories" onsubmit="return confirm('Supprimer cette catégorie ?')">
                        <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="${cat.id}">
                        <button class="btn petit danger" type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
    <form class="carte" method="post" action="${ctx}/admin/categories">
        <h2 style="margin-top:0">${empty edition ? 'Nouvelle catégorie' : 'Modifier la catégorie'}</h2>
        <c:if test="${not empty edition}"><input type="hidden" name="id" value="${edition.id}"></c:if>
        <label for="nom">Nom</label>
        <input type="text" id="nom" name="nom" value="<c:out value='${edition.nom}'/>" required maxlength="60">
        <p class="actions"><button class="btn" type="submit">Enregistrer</button>
            <c:if test="${not empty edition}"><a class="btn secondaire" href="${ctx}/admin/categories">Annuler</a></c:if></p>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
