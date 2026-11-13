<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Menu"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Menu</h1>
<p class="aide">Prix et disponibilité des produits. Le menu est modifié par l'administrateur.</p>
<div class="grille">
    <c:forEach var="cat" items="${categories}">
        <div class="carte">
            <h2 style="margin-top:0"><c:out value="${cat.nom}"/></h2>
            <table class="liste">
                <c:forEach var="p" items="${cat.produits}">
                    <tr class="${p.disponible ? '' : 'inactif'}">
                        <td><c:out value="${p.nom}"/>
                            <c:if test="${not p.disponible}"><span class="badge">indisponible</span></c:if>
                            <c:if test="${p.disponible and p.suiviStock and p.quantiteStock == 0}"><span class="badge ANNULEE">rupture</span></c:if>
                            <c:if test="${p.disponible and p.alerte and p.quantiteStock > 0}"><span class="badge alerte">plus que ${p.quantiteStock}</span></c:if>
                        </td>
                        <td class="nombre"><fmt:formatNumber value="${p.prix}" pattern="#,##0.00"/> DH</td>
                    </tr>
                </c:forEach>
            </table>
        </div>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
