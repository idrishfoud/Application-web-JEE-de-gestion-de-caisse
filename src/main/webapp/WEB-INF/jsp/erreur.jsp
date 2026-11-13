<%@ include file="/WEB-INF/jsp/commun/taglibs.jspf" %>
<%@ page isErrorPage="true" %>
<c:set var="titre" value="Erreur"/>
<%@ include file="/WEB-INF/jsp/commun/entete.jspf" %>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<div class="carte">
    <h1>
        <c:choose>
            <c:when test="${code == 403}">Accès refusé</c:when>
            <c:when test="${code == 404}">Page introuvable</c:when>
            <c:otherwise>Une erreur est survenue</c:otherwise>
        </c:choose>
    </h1>
    <p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
    <p><a class="btn" href="${ctx}/">Retour à l'accueil</a></p>
</div>
<%@ include file="/WEB-INF/jsp/commun/pied.jspf" %>
