package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Role;
import ma.ensa.caisse.service.AdministrationService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-33 : gestion des comptes. Pas de suppression : on désactive (RG-14). */
@WebServlet("/admin/utilisateurs")
public class UtilisateurServlet extends BaseServlet {

    private final AdministrationService admin = new AdministrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("utilisateurs", admin.utilisateurs());
        req.setAttribute("roles", Role.values());
        req.setAttribute("edition", admin.utilisateur(lireLong(req, "edit")));
        vue(req, resp, "admin/utilisateurs");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String role = req.getParameter("role");
            admin.enregistrerUtilisateur(lireLong(req, "id"), req.getParameter("nom"), req.getParameter("login"),
                    req.getParameter("motDePasse"), role == null || role.isBlank() ? null : Role.valueOf(role),
                    lireBooleen(req, "actif"), utilisateur(req));
            succes(req, "Utilisateur enregistré.");
        } catch (MetierException e) {
            erreur(req, e);
        } catch (IllegalArgumentException e) {
            erreur(req, new MetierException("Rôle invalide."));
        }
        rediriger(req, resp, "/admin/utilisateurs");
    }
}
