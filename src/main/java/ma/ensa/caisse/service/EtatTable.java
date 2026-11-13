package ma.ensa.caisse.service;

import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.model.TableRestaurant;

/** Une case du plan des tables : la table et sa commande ouverte (null si libre). */
public class EtatTable {

    private final TableRestaurant table;
    private final Commande commande;

    public EtatTable(TableRestaurant table, Commande commande) {
        this.table = table;
        this.commande = commande;
    }

    public TableRestaurant getTable() { return table; }
    public Commande getCommande() { return commande; }
    public boolean isLibre() { return commande == null; }
}
