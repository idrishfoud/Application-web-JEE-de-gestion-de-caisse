package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.model.ModificationCommande;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.util.MetierException;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Détail d'une commande : lignes, paiements, historique des modifications par version (BF-36). */
@WebServlet("/commandes/detail")
public class DetailCommandeServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Commande c = commandeService.trouver(lireLong(req, "id"));
            Map<Integer, List<ModificationCommande>> versions = c.getModifications().stream()
                    .collect(Collectors.groupingBy(ModificationCommande::getVersion, TreeMap::new, Collectors.toList()));
            req.setAttribute("commande", c);
            req.setAttribute("versions", versions);
            vue(req, resp, "commun/detail-commande");
        } catch (MetierException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
