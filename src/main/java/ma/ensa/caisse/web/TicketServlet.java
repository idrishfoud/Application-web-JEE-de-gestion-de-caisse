package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.service.ClotureService;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.util.MetierException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tickets imprimables au format 80 mm (imprimante thermique ou PDF) :
 *  /ticket/cuisine?id=..                 reçu cuisine (BF-12)
 *  /ticket/modification?id=..&version=.. bon de modification : seulement les différences (BF-14)
 *  /ticket/client?id=..                  ticket client (BF-25)
 *  /ticket/bilan                         bilan du jour (BF-27)
 */
@WebServlet("/ticket/*")
public class TicketServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();
    private final ClotureService clotureService = new ClotureService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String type = req.getPathInfo() == null ? "" : req.getPathInfo().substring(1);
        req.setAttribute("maintenant", ma.ensa.caisse.util.Formats.dateHeure(LocalDateTime.now()));
        try {
            if (type.equals("bilan")) {
                LocalDate jour = LocalDate.now();
                var cloture = clotureService.duJour(jour);
                req.setAttribute("bilan", cloture != null ? cloture : clotureService.bilan(jour));
                req.setAttribute("cloturee", cloture != null);
                vue(req, resp, "ticket/bilan");
                return;
            }
            Commande c = commandeService.trouver(lireLong(req, "id"));
            req.setAttribute("commande", c);
            switch (type) {
                case "cuisine" -> vue(req, resp, "ticket/cuisine");
                case "client" -> vue(req, resp, "ticket/client");
                case "modification" -> {
                    int version = lireInt(req, "version", c.getVersion());
                    req.setAttribute("version", version);
                    req.setAttribute("changements", c.modificationsDeVersion(version));
                    vue(req, resp, "ticket/modification");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (MetierException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
