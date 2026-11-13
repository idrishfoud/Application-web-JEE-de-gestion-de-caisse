<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Plan des tables"/>
<c:set var="rafraichir" value="30"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Plan des tables</h1>
<p class="aide">Vert : table libre, touchez pour prendre la commande. Orange : commande en cours, touchez pour la modifier.</p>
<div class="plan">
    <c:forEach var="e" items="${plan}">
        <c:choose>
            <c:when test="${e.libre}">
                <a class="table-case" href="${ctx}/serveur/commande?table=${e.table.id}">
                    <div class="num">${e.table.numero}</div>
                    <div class="info">${e.table.capacite} places · libre</div>
                </a>
            </c:when>
            <c:otherwise>
                <a class="table-case occupee" href="${ctx}/serveur/commande?id=${e.commande.id}">
                    <div class="num">${e.table.numero}</div>
                    <div class="info"><span class="badge ${e.commande.statut}">${e.commande.statut.libelle}</span></div>
                    <div class="info"><c:out value="${e.commande.serveur.nom}"/> · ${e.commande.heureTexte}</div>
                </a>
            </c:otherwise>
        </c:choose>
    </c:forEach>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
