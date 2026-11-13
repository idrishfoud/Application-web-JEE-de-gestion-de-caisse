package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.time.LocalDateTime;

/** Trace d'une modification (RG-05). Une ligne = un changement, ex. "+1 Café". */
@Entity
@Table(name = "modification_commande")
public class ModificationCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    /** Numéro de version de la commande auquel appartient ce changement. */
    @Column(nullable = false)
    private int version;

    @Column(nullable = false, length = 255)
    private String description;

    public ModificationCommande() { }

    public ModificationCommande(Utilisateur auteur, int version, String description) {
        this.auteur = auteur;
        this.version = version;
        this.description = description;
    }

    public Long getId() { return id; }
    public Commande getCommande() { return commande; }
    void setCommande(Commande commande) { this.commande = commande; }
    public Utilisateur getAuteur() { return auteur; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public int getVersion() { return version; }
    public String getDescription() { return description; }
    public String getDateTexte() { return Formats.dateHeure(date); }
}
