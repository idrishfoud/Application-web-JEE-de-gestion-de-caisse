package ma.ensa.caisse.service;

import java.math.BigDecimal;

/**
 * Une ligne d'un tableau de statistiques : un libellé, une quantité, un montant.
 * Classe avec getters (et non record) car l'EL de Tomcat 10 ne lit pas les accesseurs de records.
 */
public class LigneStat {

    private final String libelle;
    private final long quantite;
    private final BigDecimal montant;
    private int pourcentage; // largeur de la barre dans le graphique (0-100)

    public LigneStat(String libelle, long quantite, BigDecimal montant) {
        this.libelle = libelle;
        this.quantite = quantite;
        this.montant = montant;
    }

    public String getLibelle() { return libelle; }
    public long getQuantite() { return quantite; }
    public BigDecimal getMontant() { return montant; }
    public int getPourcentage() { return pourcentage; }
    public void setPourcentage(int pourcentage) { this.pourcentage = pourcentage; }
}
