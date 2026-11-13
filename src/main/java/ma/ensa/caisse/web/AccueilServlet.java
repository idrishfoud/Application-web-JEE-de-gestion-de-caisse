package ma.ensa.caisse.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Role;
import ma.ensa.caisse.model.Utilisateur;

import java.io.IOException;

/** Racine de l'application : redirige vers l'espace du rôle (BF-02). */
@WebServlet("")
public class AccueilServlet extends BaseServlet {

    static String espaceDe(Role role) {
        return switch (role) {
            case ADMIN -> "/admin";
            case CAISSIER -> "/caisse";
            case SERVEUR -> "/serveur/tables";
        };
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute(AuthFilter.UTILISATEUR);
        rediriger(req, resp, espaceDe(u.getRole()));
    }
}
