package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.StockService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-34, BF-35 : stock, réapprovisionnement, inventaire, alertes. */
@WebServlet("/admin/stock")
public class StockServlet extends BaseServlet {

    private final StockService stockService = new StockService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("produits", stockService.produitsSuivis());
        req.setAttribute("mouvements", stockService.derniersMouvements());
        vue(req, resp, "admin/stock");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = lireLong(req, "produitId");
            if ("ajuster".equals(req.getParameter("action"))) {
                stockService.ajuster(id, lireInt(req, "quantite", -1),
                        req.getParameter("seuil") == null ? null : lireInt(req, "seuil", 0), utilisateur(req));
                succes(req, "Stock corrigé.");
            } else {
                stockService.reapprovisionner(id, lireInt(req, "quantite", 0), utilisateur(req));
                succes(req, "Réapprovisionnement enregistré.");
            }
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/admin/stock");
    }
}
