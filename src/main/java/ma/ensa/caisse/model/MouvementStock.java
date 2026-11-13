package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.time.LocalDateTime;

@Entity
@Table(name = "mouvement_stock")
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "produit_id")
    private Produit produit;

    @ManyToOne(optional = false)
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeMouvement type;

    /** Positif = entrée, négatif = sortie. */
    @Column(nullable = false)
    private int quantite;

    public MouvementStock() { }

    public MouvementStock(Produit produit, Utilisateur utilisateur, TypeMouvement type, int quantite) {
        this.produit = produit;
        this.utilisateur = utilisateur;
        this.type = type;
        this.quantite = quantite;
    }

    public Long getId() { return id; }
    public Produit getProduit() { return produit; }
    public Utilisateur getUtilisateur() { return utilisateur; }
    public LocalDateTime getDate() { return date; }
    public TypeMouvement getType() { return type; }
    public int getQuantite() { return quantite; }
    public String getDateTexte() { return Formats.dateHeure(date); }
}
