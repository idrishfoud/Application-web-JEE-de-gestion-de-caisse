package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.AdministrationService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-30 : CRUD des catégories. */
@WebServlet("/admin/categories")
public class CategorieServlet extends BaseServlet {

    private final AdministrationService admin = new AdministrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", admin.categories());
        req.setAttribute("edition", admin.categorie(lireLong(req, "edit")));
        vue(req, resp, "admin/categories");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("supprimer".equals(req.getParameter("action"))) {
                admin.supprimerCategorie(lireLong(req, "id"));
                succes(req, "Catégorie supprimée.");
            } else {
                admin.enregistrerCategorie(lireLong(req, "id"), req.getParameter("nom"));
                succes(req, "Catégorie enregistrée.");
            }
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/admin/categories");
    }
}
