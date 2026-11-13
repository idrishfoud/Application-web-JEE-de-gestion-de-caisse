package ma.ensa.caisse.web.caisse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.ClotureService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;

/** BF-27 : bilan du jour et clôture de caisse. */
@WebServlet("/caisse/cloture")
public class ClotureServlet extends BaseServlet {

    private final ClotureService clotureService = new ClotureService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate jour = LocalDate.now();
        var cloture = clotureService.duJour(jour);
        req.setAttribute("cloture", cloture);
        req.setAttribute("bilan", cloture != null ? cloture : clotureService.bilan(jour));
        req.setAttribute("paiements", clotureService.paiementsDuJour(jour));
        req.setAttribute("historique", clotureService.historique());
        vue(req, resp, "caisse/cloture");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            clotureService.cloturer(LocalDate.now(), utilisateur(req));
            succes(req, "Journée clôturée.");
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/caisse/cloture");
    }
}
