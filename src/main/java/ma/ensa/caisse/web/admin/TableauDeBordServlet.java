package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.StatistiqueService;
import ma.ensa.caisse.service.StockService;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Set;

/** BF-37 à BF-39 : statistiques de l'admin. Paramètre "jours" = période analysée (7, 30, 90, 365). */
@WebServlet("/admin")
public class TableauDeBordServlet extends BaseServlet {

    private static final Set<Integer> PERIODES = Set.of(7, 30, 90, 365);

    private final StatistiqueService stats = new StatistiqueService();
    private final StockService stockService = new StockService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int jours = lireInt(req, "jours", 30);
        if (!PERIODES.contains(jours)) jours = 30;
        LocalDate aujourdhui = LocalDate.now();
        LocalDate debut = aujourdhui.minusDays(jours - 1L);
        LocalDate fin = aujourdhui.plusDays(1);

        req.setAttribute("jours", jours);
        req.setAttribute("comparaisons", stats.comparaisons(aujourdhui));
        req.setAttribute("evolution", stats.evolutionParJour(aujourdhui, 30));
        req.setAttribute("topProduits", stats.topProduits(debut, fin));
        req.setAttribute("parCategorie", stats.parCategorie(debut, fin));
        req.setAttribute("pourboires", stats.pourboiresParServeur(debut, fin));
        req.setAttribute("modifications", stats.modificationsParAuteur(debut, fin));
        req.setAttribute("annulations", stats.annulationsParServeur(debut, fin));
        req.setAttribute("alertes", stockService.alertes());
        vue(req, resp, "admin/tableau-de-bord");
    }
}
