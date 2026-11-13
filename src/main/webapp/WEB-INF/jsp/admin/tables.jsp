<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<c:set var="titre" value="Tables"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<h1>Tables du restaurant</h1>
<div class="deux-colonnes">
    <div class="defile">
    <table class="liste">
        <tr><th>N°</th><th class="nombre">Places</th><th>État</th><th></th></tr>
        <c:forEach var="t" items="${tables}">
            <tr class="${t.active ? '' : 'inactif'}">
                <td><strong>${t.numero}</strong></td>
                <td class="nombre">${t.capacite}</td>
                <td>${t.active ? 'active' : 'désactivée'}</td>
                <td class="actions">
                    <a class="btn petit secondaire" href="${ctx}/admin/tables?edit=${t.id}">Modifier</a>
                    <form method="post" action="${ctx}/admin/tables" onsubmit="return confirm('Supprimer cette table ?')">
                        <input type="hidden" name="action" value="supprimer"><input type="hidden" name="id" value="${t.id}">
                        <button class="btn petit danger" type="submit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
    </div>
    <form class="carte" method="post" action="${ctx}/admin/tables">
        <h2 style="margin-top:0">${empty edition ? 'Nouvelle table' : 'Modifier la table'}</h2>
        <c:if test="${not empty edition}"><input type="hidden" name="id" value="${edition.id}"></c:if>
        <label for="numero">Numéro</label>
        <input type="number" id="numero" name="numero" value="${edition.numero}" min="1" required>
        <label for="capacite">Nombre de places</label>
        <input type="number" id="capacite" name="capacite" value="${empty edition ? 4 : edition.capacite}" min="1" required>
        <label class="case"><input type="checkbox" name="active" ${empty edition or edition.active ? 'checked' : ''}> Active</label>
        <p class="actions"><button class="btn" type="submit">Enregistrer</button>
            <c:if test="${not empty edition}"><a class="btn secondaire" href="${ctx}/admin/tables">Annuler</a></c:if></p>
    </form>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
