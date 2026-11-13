package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.AdministrationService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-31 : CRUD des produits. */
@WebServlet("/admin/produits")
public class ProduitServlet extends BaseServlet {

    private final AdministrationService admin = new AdministrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("produits", admin.produits());
        req.setAttribute("categories", admin.categories());
        req.setAttribute("edition", admin.produit(lireLong(req, "edit")));
        vue(req, resp, "admin/produits");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("supprimer".equals(req.getParameter("action"))) {
                admin.supprimerProduit(lireLong(req, "id"));
                succes(req, "Produit supprimé.");
            } else {
                admin.enregistrerProduit(lireLong(req, "id"), req.getParameter("nom"), lireDecimal(req, "prix"),
                        lireLong(req, "categorieId"), lireBooleen(req, "disponible"), lireBooleen(req, "suiviStock"),
                        lireInt(req, "seuilAlerte", 0), lireInt(req, "stockInitial", 0), utilisateur(req));
                succes(req, "Produit enregistré.");
            }
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/admin/produits");
    }
}
