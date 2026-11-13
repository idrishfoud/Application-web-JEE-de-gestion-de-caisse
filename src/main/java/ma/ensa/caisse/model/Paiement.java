package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Un paiement (une commande peut en avoir plusieurs : addition partagée). */
@Entity
@Table(name = "paiement")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "commande_id")
    private Commande commande;

    @ManyToOne(optional = false)
    @JoinColumn(name = "caissier_id")
    private Utilisateur caissier;

    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ModePaiement mode;

    /** Part de la commande réglée par ce paiement (hors pourboire). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(name = "montant_recu", nullable = false, precision = 10, scale = 2)
    private BigDecimal montantRecu;

    @Column(name = "rendu_monnaie", nullable = false, precision = 10, scale = 2)
    private BigDecimal renduMonnaie;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pourboire = BigDecimal.ZERO;

    public Paiement() { }

    public Paiement(Utilisateur caissier, ModePaiement mode, BigDecimal montant,
                    BigDecimal montantRecu, BigDecimal renduMonnaie, BigDecimal pourboire) {
        this.caissier = caissier;
        this.mode = mode;
        this.montant = montant;
        this.montantRecu = montantRecu;
        this.renduMonnaie = renduMonnaie;
        this.pourboire = pourboire;
    }

    public Long getId() { return id; }
    public Commande getCommande() { return commande; }
    void setCommande(Commande commande) { this.commande = commande; }
    public Utilisateur getCaissier() { return caissier; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public ModePaiement getMode() { return mode; }
    public BigDecimal getMontant() { return montant; }
    public BigDecimal getMontantRecu() { return montantRecu; }
    public BigDecimal getRenduMonnaie() { return renduMonnaie; }
    public BigDecimal getPourboire() { return pourboire; }
    public String getDateTexte() { return Formats.dateHeure(date); }
}
