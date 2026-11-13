package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.*;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.MetierException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Bilan et clôture de la journée (BF-27, RG-15). */
public class ClotureService {

    private final PaiementDao paiementDao = new PaiementDao();
    private final CommandeDao commandeDao = new CommandeDao();
    private final ClotureDao clotureDao = new ClotureDao();
    private final StatistiqueDao statistiqueDao = new StatistiqueDao();

    /** Calcule le bilan du jour sans l'enregistrer (aperçu avant clôture). */
    public ClotureCaisse bilan(LocalDate jour) {
        LocalDateTime debut = jour.atStartOfDay();
        LocalDateTime fin = jour.plusDays(1).atStartOfDay();
        ClotureCaisse b = new ClotureCaisse();
        b.setJour(jour);
        b.setTotalEspeces(paiementDao.totalMontant(debut, fin, ModePaiement.ESPECES));
        b.setTotalCarte(paiementDao.totalMontant(debut, fin, ModePaiement.CARTE));
        b.setTotalPourboires(paiementDao.totalPourboires(debut, fin));
        b.setNbCommandes((int) statistiqueDao.commandesPayees(debut, fin));
        b.setNbAnnulations((int) commandeDao.compterEntre(debut, fin, StatutCommande.ANNULEE));
        return b;
    }

    public List<Paiement> paiementsDuJour(LocalDate jour) {
        return paiementDao.entre(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());
    }

    public ClotureCaisse duJour(LocalDate jour) {
        return clotureDao.duJour(jour);
    }

    public List<ClotureCaisse> historique() {
        return clotureDao.toutesRecentes();
    }

    public ClotureCaisse cloturer(LocalDate jour, Utilisateur caissier) {
        if (clotureDao.journeeCloturee(jour)) {
            throw new MetierException("Cette journée est déjà clôturée.");
        }
        int ouvertes = commandeDao.ouvertes().size();
        if (ouvertes > 0) {
            throw new MetierException("Impossible de clôturer : " + ouvertes
                    + " commande(s) encore ouverte(s). Encaissez-les ou annulez-les.");
        }
        ClotureCaisse c = bilan(jour);
        c.setCaissier(caissier);
        clotureDao.enregistrer(c);
        return c;
    }
}
