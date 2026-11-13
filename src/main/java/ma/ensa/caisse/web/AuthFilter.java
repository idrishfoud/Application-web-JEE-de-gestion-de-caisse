package ma.ensa.caisse.web;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Role;
import ma.ensa.caisse.model.Utilisateur;

import java.io.IOException;
import java.util.EnumSet;
import java.util.Set;

/**
 * Contrôle d'accès sur CHAQUE URL (BF-04, BNF-02) :
 *  - pas de session      → page de connexion ;
 *  - mauvais rôle        → erreur 403.
 */
public class AuthFilter implements Filter {

    public static final String UTILISATEUR = "utilisateur";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String chemin = req.getRequestURI().substring(req.getContextPath().length());

        if (chemin.equals("/login") || chemin.startsWith("/css/") || chemin.startsWith("/js/")) {
            chain.doFilter(request, response);
            return;
        }

        var session = req.getSession(false);
        Utilisateur u = session == null ? null : (Utilisateur) session.getAttribute(UTILISATEUR);
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!autorise(chemin, u.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé à un autre rôle.");
            return;
        }
        chain.doFilter(request, response);
    }

    /** Règles d'accès par préfixe d'URL. */
    static boolean autorise(String chemin, Role role) {
        Set<Role> roles;
        // Diagramme de cas d'utilisation : « Gérer les tables » est relié à l'Admin ET au Serveur
        if (chemin.startsWith("/admin/tables")) roles = EnumSet.of(Role.ADMIN, Role.SERVEUR);
        else if (chemin.startsWith("/admin")) roles = EnumSet.of(Role.ADMIN);
        else if (chemin.startsWith("/caisse")) roles = EnumSet.of(Role.CAISSIER, Role.ADMIN);
        else if (chemin.startsWith("/serveur")) roles = EnumSet.of(Role.SERVEUR, Role.ADMIN);
        else roles = EnumSet.allOf(Role.class); // accueil, écran des commandes, tickets, déconnexion
        return roles.contains(role);
    }
}
