package ma.ensa.caisse.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produit")
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prix;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    /** Un produit indisponible ne peut pas être commandé (RG-12). */
    @Column(nullable = false)
    private boolean disponible = true;

    /** Le stock n'est suivi que pour certains produits (boissons en bouteille...). */
    @Column(name = "suivi_stock", nullable = false)
    private boolean suiviStock;

    @Column(name = "quantite_stock", nullable = false)
    private int quantiteStock;

    @Column(name = "seuil_alerte", nullable = false)
    private int seuilAlerte;

    public Produit() { }

    public Produit(String nom, BigDecimal prix, Categorie categorie) {
        this.nom = nom;
        this.prix = prix;
        this.categorie = categorie;
    }

    /** Stock bas (BF-35). */
    public boolean enAlerte() {
        return suiviStock && quantiteStock <= seuilAlerte;
    }

    /** Peut-on commander {@code quantite} unités de plus ? */
    public boolean stockSuffisant(int quantite) {
        return !suiviStock || quantiteStock >= quantite;
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public boolean isSuiviStock() { return suiviStock; }
    public void setSuiviStock(boolean suiviStock) { this.suiviStock = suiviStock; }
    public int getQuantiteStock() { return quantiteStock; }
    public void setQuantiteStock(int quantiteStock) { this.quantiteStock = quantiteStock; }
    public int getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    /** Pour JSP : ${p.alerte} */
    public boolean isAlerte() { return enAlerte(); }
}
