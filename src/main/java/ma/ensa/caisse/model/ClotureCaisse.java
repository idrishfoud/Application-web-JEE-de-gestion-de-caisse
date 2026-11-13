package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Bilan figé d'une journée (BF-27, RG-15). */
@Entity
@Table(name = "cloture_caisse")
public class ClotureCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate jour;

    @Column(name = "date_cloture", nullable = false)
    private LocalDateTime dateCloture = LocalDateTime.now();

    @ManyToOne(optional = false)
    @JoinColumn(name = "caissier_id")
    private Utilisateur caissier;

    @Column(name = "nb_commandes", nullable = false)
    private int nbCommandes;

    @Column(name = "nb_annulations", nullable = false)
    private int nbAnnulations;

    @Column(name = "total_especes", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEspeces = BigDecimal.ZERO;

    @Column(name = "total_carte", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCarte = BigDecimal.ZERO;

    @Column(name = "total_pourboires", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPourboires = BigDecimal.ZERO;

    public ClotureCaisse() { }

    public BigDecimal getTotalVentes() { return totalEspeces.add(totalCarte); }

    public Long getId() { return id; }
    public LocalDate getJour() { return jour; }
    public void setJour(LocalDate jour) { this.jour = jour; }
    public LocalDateTime getDateCloture() { return dateCloture; }
    public Utilisateur getCaissier() { return caissier; }
    public void setCaissier(Utilisateur caissier) { this.caissier = caissier; }
    public int getNbCommandes() { return nbCommandes; }
    public void setNbCommandes(int nbCommandes) { this.nbCommandes = nbCommandes; }
    public int getNbAnnulations() { return nbAnnulations; }
    public void setNbAnnulations(int nbAnnulations) { this.nbAnnulations = nbAnnulations; }
    public BigDecimal getTotalEspeces() { return totalEspeces; }
    public void setTotalEspeces(BigDecimal totalEspeces) { this.totalEspeces = totalEspeces; }
    public BigDecimal getTotalCarte() { return totalCarte; }
    public void setTotalCarte(BigDecimal totalCarte) { this.totalCarte = totalCarte; }
    public BigDecimal getTotalPourboires() { return totalPourboires; }
    public void setTotalPourboires(BigDecimal totalPourboires) { this.totalPourboires = totalPourboires; }
    public String getJourTexte() { return Formats.date(jour); }
    public String getDateClotureTexte() { return Formats.dateHeure(dateCloture); }
}
