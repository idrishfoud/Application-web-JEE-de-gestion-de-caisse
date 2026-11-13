package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.CommandeDao;
import ma.ensa.caisse.dao.MouvementStockDao;
import ma.ensa.caisse.dao.ProduitDao;
import ma.ensa.caisse.dao.TableDao;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.MetierException;

import java.util.*;

/**
 * Règles métier des commandes : saisie, modification, annulation, statuts.
 * Voir les diagrammes de séquence 3.2 et 3.3.
 */
public class CommandeService {

    private final CommandeDao commandeDao = new CommandeDao();
    private final ProduitDao produitDao = new ProduitDao();
    private final TableDao tableDao = new TableDao();
    private final MouvementStockDao mouvementDao = new MouvementStockDao();

    // ------------------------------------------------------------------ Saisie (CU-02)

    public Commande creer(Long tableId, Utilisateur serveur, Map<Long, Integer> quantites, String remarque) {
        TableRestaurant table = tableDao.trouver(tableId);
        if (table == null || !table.isActive()) {
            throw new MetierException("Table introuvable.");
        }
        if (commandeDao.ouverteDeLaTable(tableId) != null) {
            throw new MetierException("La table " + table.getNumero() + " a déjà une commande ouverte."); // RG-03
        }
        Map<Produit, Integer> demandes = chargerProduits(quantites);
        if (demandes.values().stream().allMatch(q -> q == 0)) {
            throw new MetierException("La commande est vide.");
        }

        Commande commande = new Commande(table, serveur);
        commande.setRemarque(nettoyer(remarque));
        List<MouvementStock> mouvements = appliquerQuantites(commande, demandes, serveur, false);

        commandeDao.enregistrer(commande); // cascade : les lignes sont enregistrées avec la commande
        mouvements.forEach(mouvementDao::enregistrer);
        return commande;
    }

    // ------------------------------------------------------------------ Modification (CU-03)

    /** @return le numéro de version créé, ou 0 si rien n'a changé. */
    public int modifier(Long commandeId, Utilisateur auteur, Map<Long, Integer> quantites, String remarque) {
        Commande commande = trouverOuverte(commandeId);
        Map<Produit, Integer> demandes = chargerProduits(quantites);

        int versionAvant = commande.getVersion();
        List<MouvementStock> mouvements = appliquerQuantites(commande, demandes, auteur, true);

        String nouvelleRemarque = nettoyer(remarque);
        if (!Objects.equals(nouvelleRemarque, commande.getRemarque())) {
            int v = commande.getVersion() == versionAvant ? versionAvant + 1 : commande.getVersion();
            commande.setVersion(v);
            commande.setRemarque(nouvelleRemarque);
            commande.ajouterModification(new ModificationCommande(auteur, v,
                    "Remarque : " + (nouvelleRemarque == null ? "(supprimée)" : nouvelleRemarque)));
        }
        mouvements.forEach(mouvementDao::enregistrer);
        return commande.getVersion() == versionAvant ? 0 : commande.getVersion();
    }

    /**
     * Cœur de la saisie et de la modification : compare les nouvelles quantités aux anciennes
     * et applique les différences (lignes, stock, historique).
     * Méthode sans accès à la base : elle est testée unitairement.
     *
     * @param tracer true pour une modification (historique + nouvelle version), false pour une création
     * @return les mouvements de stock à enregistrer
     */
    static List<MouvementStock> appliquerQuantites(Commande commande, Map<Produit, Integer> demandes,
                                                   Utilisateur auteur, boolean tracer) {
        // 1) Tout vérifier AVANT de modifier quoi que ce soit
        int totalApres = commande.getNombreArticles();
        for (Map.Entry<Produit, Integer> e : demandes.entrySet()) {
            Produit p = e.getKey();
            int nouvelle = e.getValue();
            if (nouvelle < 0) throw new MetierException("Quantité invalide pour " + p.getNom() + ".");
            int delta = nouvelle - commande.quantiteDe(p.getId());
            totalApres += delta;
            if (delta > 0 && !p.isDisponible()) {
                throw new MetierException(p.getNom() + " n'est pas disponible."); // RG-12
            }
            if (delta > 0 && !p.stockSuffisant(delta)) {
                throw new MetierException("Stock insuffisant pour " + p.getNom()
                        + " (reste " + p.getQuantiteStock() + ")."); // RG-11
            }
        }
        if (tracer && totalApres == 0) {
            throw new MetierException("La commande serait vide : utilisez « Annuler la commande ».");
        }

        // 2) Appliquer les différences
        int version = commande.getVersion() + 1;
        boolean change = false;
        boolean ajout = false;
        List<MouvementStock> mouvements = new ArrayList<>();

        for (Map.Entry<Produit, Integer> e : demandes.entrySet()) {
            Produit p = e.getKey();
            int nouvelle = e.getValue();
            LigneCommande ligne = commande.ligneDe(p.getId());
            int ancienne = ligne == null ? 0 : ligne.getQuantite();
            int delta = nouvelle - ancienne;
            if (delta == 0) continue;
            change = true;
            ajout |= delta > 0;

            if (ligne == null) {
                commande.ajouterLigne(new LigneCommande(p, nouvelle)); // prix copié (RG-06)
            } else if (nouvelle == 0) {
                commande.retirerLigne(ligne);
            } else {
                ligne.setQuantite(nouvelle);
            }

            if (p.isSuiviStock()) {
                p.setQuantiteStock(p.getQuantiteStock() - delta);
                mouvements.add(new MouvementStock(p, auteur,
                        delta > 0 ? TypeMouvement.VENTE : TypeMouvement.RETOUR, -delta));
            }
            if (tracer) {
                String signe = delta > 0 ? "+" : "-";
                commande.ajouterModification(new ModificationCommande(auteur, version,
                        signe + Math.abs(delta) + " " + p.getNom()));
            }
        }

        if (tracer && change) {
            commande.setVersion(version);
            // Un ajout sur une commande déjà prête ou servie repart en cuisine (diagramme d'états)
            if (ajout && (commande.getStatut() == StatutCommande.PRETE
                    || commande.getStatut() == StatutCommande.SERVIE)) {
                commande.setStatut(StatutCommande.EN_PREPARATION);
            }
        }
        return mouvements;
    }

    // ------------------------------------------------------------------ Annulation

    /** @return le numéro de version du bon d'annulation. */
    public int annuler(Long commandeId, Utilisateur auteur, String motif) {
        Commande commande = trouverOuverte(commandeId);
        String m = nettoyer(motif);
        if (m == null) throw new MetierException("Le motif d'annulation est obligatoire."); // RG-02
        if (!commande.getPaiements().isEmpty()) {
            throw new MetierException("Impossible d'annuler : un paiement a déjà été enregistré.");
        }
        int version = commande.getVersion() + 1;
        for (LigneCommande l : commande.getLignes()) {
            Produit p = l.getProduit();
            if (p.isSuiviStock()) { // le stock est remis (RG-11)
                p.setQuantiteStock(p.getQuantiteStock() + l.getQuantite());
                mouvementDao.enregistrer(new MouvementStock(p, auteur, TypeMouvement.RETOUR, l.getQuantite()));
            }
            commande.ajouterModification(new ModificationCommande(auteur, version,
                    "ANNULÉ : " + l.getQuantite() + " × " + p.getNom()));
        }
        commande.ajouterModification(new ModificationCommande(auteur, version, "Motif : " + m));
        commande.setVersion(version);
        commande.setMotifAnnulation(m);
        commande.setStatut(StatutCommande.ANNULEE);
        return version;
    }

    // ------------------------------------------------------------------ Statuts

    public void changerStatut(Long commandeId, StatutCommande cible) {
        Commande commande = trouverOuverte(commandeId);
        if (cible == StatutCommande.PAYEE || cible == StatutCommande.ANNULEE) {
            throw new MetierException("Utilisez l'encaissement ou l'annulation.");
        }
        if (!commande.getStatut().peutPasserA(cible)) {
            throw new MetierException("Passage de « " + commande.getStatut().getLibelle()
                    + " » à « " + cible.getLibelle() + " » interdit.");
        }
        commande.setStatut(cible);
    }

    // ------------------------------------------------------------------ Lectures

    public Commande trouver(Long id) {
        Commande c = commandeDao.trouver(id);
        if (c == null) throw new MetierException("Commande introuvable.");
        return c;
    }

    public Commande ouverteDeLaTable(Long tableId) {
        return commandeDao.ouverteDeLaTable(tableId);
    }

    public List<Commande> ouvertes() {
        return commandeDao.ouvertes();
    }

    public List<Commande> ouvertesDuServeur(Utilisateur serveur) {
        return commandeDao.ouvertesDuServeur(serveur);
    }

    /** Plan des tables (BF-10) : chaque table active avec sa commande ouverte éventuelle. */
    public List<EtatTable> planDesTables() {
        Map<Long, Commande> parTable = new HashMap<>();
        for (Commande c : commandeDao.ouvertes()) parTable.put(c.getTable().getId(), c);
        return tableDao.actives().stream().map(t -> new EtatTable(t, parTable.get(t.getId()))).toList();
    }

    // ------------------------------------------------------------------ Outils

    private Commande trouverOuverte(Long id) {
        Commande c = trouver(id);
        if (!c.getStatut().estOuverte()) {
            throw new MetierException("Cette commande est " + c.getStatut().getLibelle().toLowerCase()
                    + " : elle ne peut plus être modifiée."); // RG-04
        }
        return c;
    }

    /** Transforme {idProduit → quantité} en {Produit → quantité}. Ordre conservé pour les tickets. */
    private Map<Produit, Integer> chargerProduits(Map<Long, Integer> quantites) {
        Map<Produit, Integer> resultat = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> e : quantites.entrySet()) {
            Produit p = produitDao.trouver(e.getKey());
            if (p == null) throw new MetierException("Produit introuvable.");
            resultat.put(p, e.getValue());
        }
        return resultat;
    }

    private static String nettoyer(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
