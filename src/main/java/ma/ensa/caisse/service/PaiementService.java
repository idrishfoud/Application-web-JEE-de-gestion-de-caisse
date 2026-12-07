package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.CommandeDao;
import ma.ensa.caisse.dao.PaiementDao;
import ma.ensa.caisse.dao.SessionCaisseDao;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.Formats;
import ma.ensa.caisse.util.MetierException;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Encaissement (CU-04, diagramme de séquence 3.4). */
public class PaiementService {

    private final CommandeDao commandeDao = new CommandeDao();
    private final PaiementDao paiementDao = new PaiementDao();
    private final SessionCaisseDao sessionDao = new SessionCaisseDao();

    public Paiement payer(Long commandeId, Utilisateur caissier, ModePaiement mode,
                          BigDecimal montant, BigDecimal montantRecu, BigDecimal pourboire) {
        SessionCaisse caisse = sessionDao.duJour(LocalDate.now());
        if (caisse == null) {
            throw new MetierException("La caisse n'est pas ouverte : ouvrez-la avant d'encaisser."); // RG-16
        }
        if (!caisse.isOuverte()) {
            throw new MetierException("La caisse est fermée : aucun paiement possible aujourd'hui."); // RG-15
        }
        Commande commande = commandeDao.trouver(commandeId);
        if (commande == null) throw new MetierException("Commande introuvable.");
        if (!commande.getStatut().estOuverte()) {
            throw new MetierException("Cette commande est déjà " + commande.getStatut().getLibelle().toLowerCase() + ".");
        }

        Paiement paiement = construire(commande.getResteAPayer(), caissier, mode, montant, montantRecu, pourboire);
        commande.ajouterPaiement(paiement);
        paiementDao.enregistrer(paiement);

        if (commande.estEntierementPayee()) {
            commande.setStatut(StatutCommande.PAYEE); // RG-08 : la table est libérée
        }
        return paiement;
    }

    /**
     * Vérifie un paiement et calcule le rendu de monnaie (RG-09).
     * Sans accès à la base : testé unitairement.
     */
    static Paiement construire(BigDecimal reste, Utilisateur caissier, ModePaiement mode,
                               BigDecimal montant, BigDecimal montantRecu, BigDecimal pourboire) {
        if (mode == null) throw new MetierException("Choisissez un mode de paiement.");
        if (montant == null || montant.signum() <= 0) throw new MetierException("Le montant doit être positif.");
        if (montant.compareTo(reste) > 0) {
            throw new MetierException("Le montant dépasse le reste à payer (" + Formats.montant(reste) + " DH).");
        }
        BigDecimal tip = pourboire == null ? BigDecimal.ZERO : pourboire;
        if (tip.signum() < 0) throw new MetierException("Le pourboire ne peut pas être négatif.");

        BigDecimal du = montant.add(tip);
        BigDecimal recu;
        BigDecimal rendu;
        if (mode == ModePaiement.CARTE) {
            recu = du;
            rendu = BigDecimal.ZERO;
        } else {
            recu = montantRecu == null ? du : montantRecu;
            if (recu.compareTo(du) < 0) {
                throw new MetierException("Montant reçu insuffisant : il faut au moins " + Formats.montant(du) + " DH.");
            }
            rendu = recu.subtract(du);
        }
        return new Paiement(caissier, mode, montant, recu, rendu, tip);
    }
}
