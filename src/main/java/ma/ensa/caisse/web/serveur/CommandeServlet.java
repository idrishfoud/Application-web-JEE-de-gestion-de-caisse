package ma.ensa.caisse.web.serveur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.dao.CategorieDao;
import ma.ensa.caisse.dao.TableDao;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Saisie (CU-02), modification (CU-03), annulation et changement de statut d'une commande.
 *  GET  /serveur/commande?table=ID   nouvelle commande (ou ouverture de la commande existante)
 *  GET  /serveur/commande?id=ID      modification
 *  POST action = enregistrer | annuler | statut
 */
@WebServlet("/serveur/commande")
public class CommandeServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();
    private final CategorieDao categorieDao = new CategorieDao();
    private final TableDao tableDao = new TableDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long id = lireLong(req, "id");
        Long tableId = lireLong(req, "table");
        Commande commande = null;
        TableRestaurant table;

        if (id != null) {
            commande = commandeService.trouver(id);
            table = commande.getTable();
        } else {
            table = tableDao.trouver(tableId);
            if (table == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Table introuvable");
                return;
            }
            Commande existante = commandeService.ouverteDeLaTable(tableId);
            if (existante != null) { // CU-02 A2 : table occupée → modification
                rediriger(req, resp, "/serveur/commande?id=" + existante.getId());
                return;
            }
        }

        Map<Long, Integer> quantites = new HashMap<>();
        if (commande != null) {
            for (LigneCommande l : commande.getLignes()) quantites.put(l.getProduit().getId(), l.getQuantite());
        }
        req.setAttribute("commande", commande);
        req.setAttribute("table", table);
        req.setAttribute("quantites", quantites);
        req.setAttribute("categories", categorieDao.toutesTriees());
        vue(req, resp, "serveur/commande");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        Long id = lireLong(req, "id");
        Utilisateur moi = utilisateur(req);
        try {
            switch (action == null ? "" : action) {
                case "enregistrer" -> enregistrer(req, resp, id, moi);
                case "annuler" -> {
                    int version = commandeService.annuler(id, moi, req.getParameter("motif"));
                    succes(req, "Commande annulée. Remettez le bon d'annulation au chef.");
                    rediriger(req, resp, "/ticket/modification?id=" + id + "&version=" + version);
                }
                case "statut" -> {
                    StatutCommande cible = StatutCommande.valueOf(req.getParameter("statut"));
                    commandeService.changerStatut(id, cible);
                    succes(req, "Statut : " + cible.getLibelle());
                    rediriger(req, resp, retour(req));
                }
                default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (MetierException e) {
            erreur(req, e);
            Long table = lireLong(req, "table");
            rediriger(req, resp, id != null ? "/serveur/commande?id=" + id
                    : table != null ? "/serveur/commande?table=" + table : "/serveur/tables");
        } catch (IllegalArgumentException e) { // statut inconnu
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp, Long id, Utilisateur moi)
            throws IOException {
        Map<Long, Integer> quantites = lireQuantites(req);
        String remarque = req.getParameter("remarque");
        if (id == null) {
            Commande c = commandeService.creer(lireLong(req, "table"), moi, quantites, remarque);
            succes(req, "Commande enregistrée. Imprimez le reçu pour la cuisine.");
            rediriger(req, resp, "/ticket/cuisine?id=" + c.getId());
        } else {
            int version = commandeService.modifier(id, moi, quantites, remarque);
            if (version == 0) {
                succes(req, "Aucune modification.");
                rediriger(req, resp, "/serveur/commande?id=" + id);
            } else {
                succes(req, "Commande modifiée. Imprimez le bon de modification pour la cuisine.");
                rediriger(req, resp, "/ticket/modification?id=" + id + "&version=" + version);
            }
        }
    }

    /** Les champs du formulaire s'appellent q_{idProduit}. */
    private static Map<Long, Integer> lireQuantites(HttpServletRequest req) {
        Map<Long, Integer> quantites = new LinkedHashMap<>();
        for (String nom : req.getParameterMap().keySet()) {
            if (!nom.startsWith("q_")) continue;
            try {
                long produitId = Long.parseLong(nom.substring(2));
                String v = req.getParameter(nom);
                quantites.put(produitId, v == null || v.isBlank() ? 0 : Integer.parseInt(v.trim()));
            } catch (NumberFormatException e) {
                throw new MetierException("Quantité invalide.");
            }
        }
        return quantites;
    }

    /** Page de retour après un changement de statut (chemin interne uniquement). */
    private static String retour(HttpServletRequest req) {
        String r = req.getParameter("retour");
        return r != null && r.startsWith("/") && !r.startsWith("//") ? r : "/serveur/mes-commandes";
    }
}
