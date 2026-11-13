package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Cas d'utilisation « Ouvrir / Fermer la caisse ».
 * Une session par jour : ouverte le matin avec un fond de caisse, fermée le soir
 * avec le bilan figé de la journée (BF-27, RG-15).
 */
@Entity
@Table(name = "session_caisse")
public class SessionCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate jour;

    // ---- Ouverture
    @Column(name = "date_ouverture", nullable = false)
    private LocalDateTime dateOuverture = LocalDateTime.now();

    @ManyToOne(optional = false)
    @JoinColumn(name = "ouverte_par_id")
    private Utilisateur ouvertePar;

    /** Monnaie mise dans le tiroir à l'ouverture. */
    @Column(name = "fond_de_caisse", nullable = false, precision = 10, scale = 2)
    private BigDecimal fondDeCaisse = BigDecimal.ZERO;

    // ---- Fermeture (null tant que la caisse est ouverte)
    @Column(name = "date_fermeture")
    private LocalDateTime dateFermeture;

    @ManyToOne
    @JoinColumn(name = "fermee_par_id")
    private Utilisateur fermeePar;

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

    public SessionCaisse() { }

    public SessionCaisse(LocalDate jour, Utilisateur ouvertePar, BigDecimal fondDeCaisse) {
        this.jour = jour;
        this.ouvertePar = ouvertePar;
        this.fondDeCaisse = fondDeCaisse;
    }

    /** La caisse accepte des paiements tant qu'elle n'est pas fermée. */
    public boolean isOuverte() { return dateFermeture == null; }

    public BigDecimal getTotalVentes() { return totalEspeces.add(totalCarte); }

    /** Espèces qui doivent être dans le tiroir à la fermeture : fond de caisse + ventes en espèces (pourboires à part). */
    public BigDecimal getEspecesAttendues() { return fondDeCaisse.add(totalEspeces); }

    public void fermer(Utilisateur caissier) {
        this.fermeePar = caissier;
        this.dateFermeture = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDate getJour() { return jour; }
    public void setJour(LocalDate jour) { this.jour = jour; }
    public LocalDateTime getDateOuverture() { return dateOuverture; }
    public void setDateOuverture(LocalDateTime dateOuverture) { this.dateOuverture = dateOuverture; }
    public Utilisateur getOuvertePar() { return ouvertePar; }
    public BigDecimal getFondDeCaisse() { return fondDeCaisse; }
    public LocalDateTime getDateFermeture() { return dateFermeture; }
    public void setDateFermeture(LocalDateTime dateFermeture) { this.dateFermeture = dateFermeture; }
    public Utilisateur getFermeePar() { return fermeePar; }
    public void setFermeePar(Utilisateur fermeePar) { this.fermeePar = fermeePar; }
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
    public String getDateOuvertureTexte() { return Formats.dateHeure(dateOuverture); }
    public String getDateFermetureTexte() { return Formats.dateHeure(dateFermeture); }
}
