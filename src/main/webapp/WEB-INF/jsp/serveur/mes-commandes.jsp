<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Mes commandes"/>
<c:set var="rafraichir" value="30"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Mes commandes en cours</h1>
<c:if test="${empty commandes}"><p class="aide">Aucune commande en cours.</p></c:if>
<div class="grille">
    <c:forEach var="c" items="${commandes}">
        <div class="ticket-carte carte">
            <div class="entete">
                <span>Table ${c.table.numero}</span>
                <span class="badge ${c.statut}">${c.statut.libelle}</span>
            </div>
            <ul>
                <c:forEach var="l" items="${c.lignes}"><li>${l.quantite} × <c:out value="${l.produit.nom}"/></li></c:forEach>
            </ul>
            <p class="meta">n°${c.id} · ${c.heureTexte} · <fmt:formatNumber value="${c.total}" pattern="#,##0.00"/> DH</p>
            <div class="actions">
                <c:if test="${not empty c.statut.suivant()}">
                    <form method="post" action="${ctx}/serveur/commande">
                        <input type="hidden" name="action" value="statut">
                        <input type="hidden" name="id" value="${c.id}">
                        <input type="hidden" name="statut" value="${c.statut.suivant()}">
                        <input type="hidden" name="retour" value="/serveur/mes-commandes">
                        <button class="btn petit or" type="submit">→ ${c.statut.suivant().libelle}</button>
                    </form>
                </c:if>
                <a class="btn petit secondaire" href="${ctx}/serveur/commande?id=${c.id}">Modifier</a>
            </div>
        </div>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
