package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.dao.UtilisateurDao;
import ma.ensa.caisse.model.Utilisateur;
import ma.ensa.caisse.util.MetierException;

import java.io.IOException;
import java.math.BigDecimal;

/** Outils communs à tous les contrôleurs (C de MVC). */
public abstract class BaseServlet extends HttpServlet {

    /** Affiche la vue /WEB-INF/jsp/{nom}.jsp (les JSP ne sont pas accessibles directement). */
    protected void vue(HttpServletRequest req, HttpServletResponse resp, String nom)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + nom + ".jsp").forward(req, resp);
    }

    /** Redirection après un POST (patron Post/Redirect/Get : pas de double envoi avec F5). */
    protected void rediriger(HttpServletRequest req, HttpServletResponse resp, String chemin) throws IOException {
        resp.sendRedirect(req.getContextPath() + chemin);
    }

    /** Utilisateur connecté, rechargé depuis la base pour être "géré" par la session Hibernate. */
    protected Utilisateur utilisateur(HttpServletRequest req) {
        Utilisateur u = (Utilisateur) req.getSession().getAttribute(AuthFilter.UTILISATEUR);
        return new UtilisateurDao().trouver(u.getId());
    }

    protected void succes(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSucces", message);
    }

    /** Message d'erreur + annulation de la transaction en cours. */
    protected void erreur(HttpServletRequest req, MetierException e) {
        req.getSession().setAttribute("flashErreur", e.getMessage());
        req.setAttribute(TransactionFilter.ROLLBACK, true);
    }

    // ---------------------------------------------------------------- Lecture des paramètres

    protected static Long lireLong(HttpServletRequest req, String nom) {
        String v = req.getParameter(nom);
        try {
            return v == null || v.isBlank() ? null : Long.valueOf(v.trim());
        } catch (NumberFormatException e) {
            throw new MetierException("Valeur invalide : " + nom);
        }
    }

    protected static int lireInt(HttpServletRequest req, String nom, int defaut) {
        String v = req.getParameter(nom);
        try {
            return v == null || v.isBlank() ? defaut : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new MetierException("Nombre entier attendu pour « " + nom + " ».");
        }
    }

    /** Accepte "12.50" comme "12,50". */
    protected static BigDecimal lireDecimal(HttpServletRequest req, String nom) {
        String v = req.getParameter(nom);
        try {
            return v == null || v.isBlank() ? null : new BigDecimal(v.trim().replace(',', '.').replace(" ", ""));
        } catch (NumberFormatException e) {
            throw new MetierException("Montant invalide pour « " + nom + " ».");
        }
    }

    protected static boolean lireBooleen(HttpServletRequest req, String nom) {
        return req.getParameter(nom) != null;
    }
}
