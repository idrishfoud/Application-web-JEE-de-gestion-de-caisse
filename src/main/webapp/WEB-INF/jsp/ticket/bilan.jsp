<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Bilan ${bilan.jourTexte}"/>
<%@ include file="/WEB-INF/jsp/ticket/debut.jspf" %>
<div class="centre">*** BILAN DU JOUR ***</div>
<div class="centre">${bilan.jourTexte} ${cloturee ? '· CAISSE FERMÉE' : '· provisoire'}</div>
<hr>
<table>
    <tr><td>Fond de caisse</td><td class="n"><fmt:formatNumber value="${bilan.fondDeCaisse}" pattern="#,##0.00"/></td></tr>
    <tr><td>Commandes payées</td><td class="n">${bilan.nbCommandes}</td></tr>
    <tr><td>Annulations</td><td class="n">${bilan.nbAnnulations}</td></tr>
    <tr><td>Espèces</td><td class="n"><fmt:formatNumber value="${bilan.totalEspeces}" pattern="#,##0.00"/></td></tr>
    <tr><td>Carte</td><td class="n"><fmt:formatNumber value="${bilan.totalCarte}" pattern="#,##0.00"/></td></tr>
    <tr><td class="gros">TOTAL</td><td class="n gros"><fmt:formatNumber value="${bilan.totalVentes}" pattern="#,##0.00"/></td></tr>
    <tr><td>Espèces attendues</td><td class="n"><fmt:formatNumber value="${bilan.especesAttendues}" pattern="#,##0.00"/></td></tr>
    <tr><td>Pourboires</td><td class="n"><fmt:formatNumber value="${bilan.totalPourboires}" pattern="#,##0.00"/></td></tr>
</table>
<%@ include file="/WEB-INF/jsp/ticket/fin.jspf" %>
