package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.model.StatutCommande;
import ma.ensa.caisse.service.CommandeService;

import java.io.IOException;
import java.util.*;

/** BF-40 : écran des commandes ouvertes, rangées par statut (rafraîchi automatiquement). */
@WebServlet("/commandes")
public class EcranCommandesServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<StatutCommande, List<Commande>> colonnes = new LinkedHashMap<>();
        for (StatutCommande s : List.of(StatutCommande.SAISIE, StatutCommande.EN_PREPARATION,
                StatutCommande.PRETE, StatutCommande.SERVIE)) {
            colonnes.put(s, new ArrayList<>());
        }
        for (Commande c : commandeService.ouvertes()) colonnes.get(c.getStatut()).add(c);
        req.setAttribute("colonnes", colonnes);
        vue(req, resp, "commun/ecran-commandes");
    }
}
