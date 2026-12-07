package ma.ensa.caisse.web.caisse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.model.ModePaiement;
import ma.ensa.caisse.model.Paiement;
import ma.ensa.caisse.model.StatutCommande;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.service.PaiementService;
import ma.ensa.caisse.util.Formats;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** CU-04 : encaisser (espèces / carte, addition partagée, pourboire, rendu de monnaie). */
@WebServlet("/caisse/encaisser")
public class EncaissementServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();
    private final PaiementService paiementService = new PaiementService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Commande c = commandeService.trouver(lireLong(req, "id"));
        req.setAttribute("commande", c);
        req.setAttribute("modes", ModePaiement.values());
        vue(req, resp, "caisse/encaisser");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = lireLong(req, "id");
        try {
            String mode = req.getParameter("mode");
            Paiement p = paiementService.payer(id, utilisateur(req),
                    mode == null ? null : ModePaiement.valueOf(mode),
                    lireDecimal(req, "montant"), lireDecimal(req, "montantRecu"), lireDecimal(req, "pourboire"));
            String message = "Paiement de " + Formats.montant(p.getMontant()) + " DH enregistré";
            if (p.getMode() == ModePaiement.ESPECES) message += " · Rendu : " + Formats.montant(p.getRenduMonnaie()) + " DH";
            if (p.getCommande().getStatut() == StatutCommande.PAYEE) {
                // « Encaisser une commande » <<include>> « Générer un ticket » : le ticket est produit
                // automatiquement ; l'imprimer reste un choix (<<extend>> « Imprimer un ticket »).
                succes(req, message + " · Commande soldée, table libérée.");
                rediriger(req, resp, "/ticket/client?id=" + id);
                return;
            }
            succes(req, message);
        } catch (MetierException e) {
            erreur(req, e);
        } catch (IllegalArgumentException e) {
            erreur(req, new MetierException("Mode de paiement invalide."));
        }
        rediriger(req, resp, "/caisse/encaisser?id=" + id);
    }
}
