package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.ensa.caisse.model.Utilisateur;
import ma.ensa.caisse.service.AuthService;

import java.io.IOException;

/** CU-01 : S'authentifier (diagramme de séquence 3.1). */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        vue(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = authService.authentifier(req.getParameter("login"), req.getParameter("motDePasse"));
        if (u == null) {
            req.setAttribute("erreur", "Identifiant ou mot de passe incorrect.");
            req.setAttribute("login", req.getParameter("login"));
            vue(req, resp, "login");
            return;
        }
        // Nouvelle session après connexion : protège contre la fixation de session
        HttpSession ancienne = req.getSession(false);
        if (ancienne != null) ancienne.invalidate();
        req.getSession(true).setAttribute(AuthFilter.UTILISATEUR, u);
        rediriger(req, resp, AccueilServlet.espaceDe(u.getRole()));
    }
}
