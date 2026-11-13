package ma.ensa.caisse.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categorie")
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nom;

    /** Côté "un" de la relation : la clé étrangère est dans produit (mappedBy). */
    @OneToMany(mappedBy = "categorie")
    @OrderBy("nom")
    private List<Produit> produits = new ArrayList<>();

    public Categorie() { }

    public Categorie(String nom) { this.nom = nom; }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public List<Produit> getProduits() { return produits; }
}
