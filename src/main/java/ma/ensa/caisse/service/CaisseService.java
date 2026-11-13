package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.*;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.MetierException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Cas d'utilisation « Ouvrir / Fermer la caisse » + bilan du jour (BF-27, RG-15, RG-16). */
public class CaisseService {

    private final SessionCaisseDao sessionDao = new SessionCaisseDao();
    private final PaiementDao paiementDao = new PaiementDao();
    private final CommandeDao commandeDao = new CommandeDao();
    private final StatistiqueDao statistiqueDao = new StatistiqueDao();

    public SessionCaisse sessionDuJour(LocalDate jour) {
        return sessionDao.duJour(jour);
    }

    /** Ouvre la caisse du jour avec un fond de caisse. */
    public SessionCaisse ouvrir(LocalDate jour, Utilisateur caissier, BigDecimal fondDeCaisse) {
        SessionCaisse existante = sessionDao.duJour(jour);
        if (existante != null) {
            throw new MetierException(existante.isOuverte()
                    ? "La caisse est déjà ouverte."
                    : "La caisse de ce jour a déjà été fermée : elle ne peut pas être rouverte.");
        }
        if (fondDeCaisse == null || fondDeCaisse.signum() < 0) {
            throw new MetierException("Indiquez le fond de caisse (0 ou plus).");
        }
        SessionCaisse s = new SessionCaisse(jour, caissier, fondDeCaisse);
        sessionDao.enregistrer(s);
        return s;
    }

    /** Ferme la caisse : fige le bilan de la journée. */
    public SessionCaisse fermer(LocalDate jour, Utilisateur caissier) {
        SessionCaisse s = sessionDao.duJour(jour);
        if (s == null) throw new MetierException("La caisse n'a pas été ouverte aujourd'hui.");
        if (!s.isOuverte()) throw new MetierException("La caisse est déjà fermée.");
        int ouvertes = commandeDao.ouvertes().size();
        if (ouvertes > 0) {
            throw new MetierException("Impossible de fermer : " + ouvertes
                    + " commande(s) encore ouverte(s). Encaissez-les ou annulez-les.");
        }
        remplirTotaux(s, jour);
        s.fermer(caissier);
        return s;
    }

    /**
     * Bilan à afficher : la session fermée telle quelle, sinon les totaux calculés en direct
     * (dans une copie non enregistrée, pour ne rien écrire en base en lisant une page).
     */
    public SessionCaisse bilan(LocalDate jour) {
        SessionCaisse s = sessionDao.duJour(jour);
        if (s != null && !s.isOuverte()) return s;
        SessionCaisse b = new SessionCaisse(jour, s == null ? null : s.getOuvertePar(),
                s == null ? BigDecimal.ZERO : s.getFondDeCaisse());
        remplirTotaux(b, jour);
        return b;
    }

    public List<Paiement> paiementsDuJour(LocalDate jour) {
        return paiementDao.entre(jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());
    }

    public List<SessionCaisse> historique() {
        return sessionDao.fermeesRecentes(14);
    }

    private void remplirTotaux(SessionCaisse s, LocalDate jour) {
        LocalDateTime debut = jour.atStartOfDay();
        LocalDateTime fin = jour.plusDays(1).atStartOfDay();
        s.setTotalEspeces(paiementDao.totalMontant(debut, fin, ModePaiement.ESPECES));
        s.setTotalCarte(paiementDao.totalMontant(debut, fin, ModePaiement.CARTE));
        s.setTotalPourboires(paiementDao.totalPourboires(debut, fin));
        s.setNbCommandes((int) statistiqueDao.commandesPayees(debut, fin));
        s.setNbAnnulations((int) commandeDao.compterEntre(debut, fin, StatutCommande.ANNULEE));
    }
}
