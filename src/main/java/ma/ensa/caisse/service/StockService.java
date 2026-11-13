package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.MouvementStockDao;
import ma.ensa.caisse.dao.ProduitDao;
import ma.ensa.caisse.model.MouvementStock;
import ma.ensa.caisse.model.Produit;
import ma.ensa.caisse.model.TypeMouvement;
import ma.ensa.caisse.model.Utilisateur;
import ma.ensa.caisse.util.MetierException;

import java.util.List;

/** Gestion du stock par l'admin (BF-34, BF-35). Les sorties liées aux ventes sont dans CommandeService. */
public class StockService {

    private final ProduitDao produitDao = new ProduitDao();
    private final MouvementStockDao mouvementDao = new MouvementStockDao();

    public void reapprovisionner(Long produitId, int quantite, Utilisateur admin) {
        Produit p = suivi(produitId);
        if (quantite <= 0) throw new MetierException("La quantité ajoutée doit être positive.");
        p.setQuantiteStock(p.getQuantiteStock() + quantite);
        mouvementDao.enregistrer(new MouvementStock(p, admin, TypeMouvement.REAPPRO, quantite));
    }

    /** Correction après inventaire : on fixe la quantité réelle. */
    public void ajuster(Long produitId, int quantiteReelle, Integer seuil, Utilisateur admin) {
        Produit p = suivi(produitId);
        if (quantiteReelle < 0) throw new MetierException("La quantité ne peut pas être négative.");
        if (seuil != null) {
            if (seuil < 0) throw new MetierException("Le seuil ne peut pas être négatif.");
            p.setSeuilAlerte(seuil);
        }
        int delta = quantiteReelle - p.getQuantiteStock();
        if (delta != 0) {
            p.setQuantiteStock(quantiteReelle);
            mouvementDao.enregistrer(new MouvementStock(p, admin, TypeMouvement.AJUSTEMENT, delta));
        }
    }

    public List<Produit> produitsSuivis() { return produitDao.suivisEnStock(); }

    public List<Produit> alertes() { return produitDao.enAlerte(); }

    public List<MouvementStock> derniersMouvements() { return mouvementDao.recents(50); }

    private Produit suivi(Long id) {
        Produit p = produitDao.trouver(id);
        if (p == null) throw new MetierException("Produit introuvable.");
        if (!p.isSuiviStock()) throw new MetierException("Le stock de " + p.getNom() + " n'est pas suivi.");
        return p;
    }
}
