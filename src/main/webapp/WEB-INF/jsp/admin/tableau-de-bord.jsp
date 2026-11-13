<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Statistiques"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Statistiques</h1>

<c:if test="${not empty alertes}">
    <p class="flash ko">⚠ Stock bas :
        <c:forEach var="p" items="${alertes}" varStatus="s"><c:out value="${p.nom}"/> (${p.quantiteStock})${s.last ? '' : ', '}</c:forEach>
        · <a href="${ctx}/admin/stock">Gérer le stock</a></p>
</c:if>

<%-- BF-37 : comparaison avec la période précédente --%>
<div class="kpi">
    <c:forEach var="cmp" items="${comparaisons}">
        <div class="carte">
            <div class="aide">${cmp.periode == 'Jour' ? "Aujourd'hui" : (cmp.periode == 'Semaine' ? 'Cette semaine' : 'Ce mois')}</div>
            <div class="valeur"><fmt:formatNumber value="${cmp.actuel}" pattern="#,##0.00"/> DH</div>
            <div>
                <c:choose>
                    <c:when test="${empty cmp.variation}"><span class="aide">pas de référence</span></c:when>
                    <c:when test="${cmp.variation >= 0}"><span class="hausse">▲ +<fmt:formatNumber value="${cmp.variation}" pattern="#,##0.0"/> %</span></c:when>
                    <c:otherwise><span class="baisse">▼ <fmt:formatNumber value="${cmp.variation}" pattern="#,##0.0"/> %</span></c:otherwise>
                </c:choose>
                <span class="aide">vs ${cmp.periode == 'Jour' ? 'hier' : (cmp.periode == 'Semaine' ? 'semaine dernière' : 'mois dernier')}
                    (<fmt:formatNumber value="${cmp.precedent}" pattern="#,##0"/> DH)</span>
            </div>
            <div class="aide">${cmp.commandesActuel} commandes · panier moyen <fmt:formatNumber value="${cmp.panierMoyen}" pattern="#,##0.00"/> DH</div>
        </div>
    </c:forEach>
</div>
<p class="aide">La période en cours est comparée à la période précédente complète (la journée ou le mois en cours ne sont pas terminés).</p>

<h2>Chiffre d'affaires des 30 derniers jours</h2>
<div class="carte">
    <div class="histogramme">
        <c:forEach var="j" items="${evolution}">
            <div class="col" title="${j.libelle} : ${j.montant} DH">
                <div class="barre-v" style="height:${j.pourcentage}%"></div>
                <span class="jour">${j.libelle}</span>
            </div>
        </c:forEach>
    </div>
</div>

<form class="actions" method="get" action="${ctx}/admin" style="margin-top:1.5rem">
    <strong>Analyse sur :</strong>
    <c:forEach var="n" items="7,30,90,365">
        <button class="btn petit ${n == jours ? '' : 'secondaire'}" name="jours" value="${n}">${n} jours</button>
    </c:forEach>
</form>

<div class="grille" style="margin-top:1rem">
    <div class="carte">
        <h2 style="margin-top:0">Produits les plus vendus</h2>
        <ul class="barres">
            <c:forEach var="l" items="${topProduits}">
                <li><div class="etiquette"><span><c:out value="${l.libelle}"/></span><span>${l.quantite} vendus</span></div>
                    <div class="piste"><div class="rempli" style="width:${l.pourcentage}%"></div></div></li>
            </c:forEach>
        </ul>
        <c:if test="${empty topProduits}"><p class="aide">Aucune vente sur la période.</p></c:if>
    </div>
    <div class="carte">
        <h2 style="margin-top:0">Consommation par catégorie</h2>
        <ul class="barres">
            <c:forEach var="l" items="${parCategorie}">
                <li><div class="etiquette"><span><c:out value="${l.libelle}"/></span>
                    <span><fmt:formatNumber value="${l.montant}" pattern="#,##0"/> DH · ${l.quantite} art.</span></div>
                    <div class="piste"><div class="rempli" style="width:${l.pourcentage}%"></div></div></li>
            </c:forEach>
        </ul>
    </div>
    <div class="carte">
        <h2 style="margin-top:0">Pourboires par serveur</h2>
        <ul class="barres">
            <c:forEach var="l" items="${pourboires}">
                <li><div class="etiquette"><span><c:out value="${l.libelle}"/></span>
                    <span><fmt:formatNumber value="${l.montant}" pattern="#,##0.00"/> DH · ${l.quantite} cdes</span></div>
                    <div class="piste"><div class="rempli" style="width:${l.pourcentage}%"></div></div></li>
            </c:forEach>
        </ul>
    </div>
    <div class="carte">
        <h2 style="margin-top:0">Modifications et annulations</h2>
        <table class="liste">
            <tr><th>Auteur</th><th class="nombre">Cdes modifiées</th><th class="nombre">Changements</th></tr>
            <c:forEach var="l" items="${modifications}">
                <tr><td><c:out value="${l.libelle}"/></td><td class="nombre">${l.quantite}</td><td class="nombre">${l.montant}</td></tr>
            </c:forEach>
        </table>
        <table class="liste" style="margin-top:.75rem">
            <tr><th>Serveur</th><th class="nombre">Annulations</th></tr>
            <c:forEach var="l" items="${annulations}">
                <tr><td><c:out value="${l.libelle}"/></td><td class="nombre">${l.quantite}</td></tr>
            </c:forEach>
        </table>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
