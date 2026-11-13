<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Écran des commandes"/>
<c:set var="rafraichir" value="20"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Écran des commandes <span class="aide">(actualisé toutes les 20 s)</span></h1>
<div class="kanban">
    <c:forEach var="col" items="${colonnes}">
        <section class="colonne">
            <h2><span>${col.key.libelle}</span><span class="badge ${col.key}">${col.value.size()}</span></h2>
            <c:forEach var="c" items="${col.value}">
                <div class="ticket-carte">
                    <div class="entete"><span>Table ${c.table.numero}</span><span>${c.heureTexte}</span></div>
                    <ul>
                        <c:forEach var="l" items="${c.lignes}"><li>${l.quantite} × <c:out value="${l.produit.nom}"/></li></c:forEach>
                    </ul>
                    <c:if test="${not empty c.remarque}"><p class="meta">📝 <c:out value="${c.remarque}"/></p></c:if>
                    <p class="meta"><c:out value="${c.serveur.nom}"/> · n°${c.id} · <fmt:formatNumber value="${c.total}" pattern="#,##0.00"/> DH</p>
                    <div class="actions">
                        <c:if test="${(moi.role == 'SERVEUR' or moi.role == 'ADMIN') and not empty c.statut.suivant()}">
                            <form method="post" action="${ctx}/serveur/commande">
                                <input type="hidden" name="action" value="statut">
                                <input type="hidden" name="id" value="${c.id}">
                                <input type="hidden" name="statut" value="${c.statut.suivant()}">
                                <input type="hidden" name="retour" value="/commandes">
                                <button class="btn petit or" type="submit">→ ${c.statut.suivant().libelle}</button>
                            </form>
                        </c:if>
                        <c:if test="${moi.role == 'CAISSIER' or moi.role == 'ADMIN'}">
                            <a class="btn petit" href="${ctx}/caisse/encaisser?id=${c.id}">Encaisser</a>
                        </c:if>
                        <a class="btn petit secondaire" href="${ctx}/commandes/detail?id=${c.id}">Détail</a>
                    </div>
                </div>
            </c:forEach>
        </section>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
