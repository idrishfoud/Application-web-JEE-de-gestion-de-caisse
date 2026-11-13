package ma.ensa.caisse.web.caisse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.CaisseService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;

/**
 * Cas d'utilisation « Ouvrir / Fermer la caisse ».
 *  GET  : état de la caisse du jour + bilan
 *  POST : action = ouvrir (avec le fond de caisse) | fermer
 */
@WebServlet("/caisse/session")
public class SessionCaisseServlet extends BaseServlet {

    private final CaisseService caisseService = new CaisseService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate jour = LocalDate.now();
        req.setAttribute("caisseJour", caisseService.sessionDuJour(jour));
        req.setAttribute("bilan", caisseService.bilan(jour));
        req.setAttribute("paiements", caisseService.paiementsDuJour(jour));
        req.setAttribute("historique", caisseService.historique());
        vue(req, resp, "caisse/session");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("ouvrir".equals(req.getParameter("action"))) {
                caisseService.ouvrir(LocalDate.now(), utilisateur(req), lireDecimal(req, "fondDeCaisse"));
                succes(req, "Caisse ouverte.");
            } else {
                caisseService.fermer(LocalDate.now(), utilisateur(req));
                succes(req, "Caisse fermée. Le bilan de la journée est figé.");
            }
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/caisse/session");
    }
}
