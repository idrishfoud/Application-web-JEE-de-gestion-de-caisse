package ma.ensa.caisse.model;

import jakarta.persistence.*;
import ma.ensa.caisse.util.Formats;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Objet central du système (voir diagramme de classes, étape 5). */
@Entity
@Table(name = "commande")
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    private TableRestaurant table;

    @ManyToOne(optional = false)
    @JoinColumn(name = "serveur_id")
    private Utilisateur serveur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut = StatutCommande.SAISIE;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @Column(length = 255)
    private String remarque;

    @Column(name = "motif_annulation", length = 255)
    private String motifAnnulation;

    /** Incrémentée à chaque modification : sert au bon de modification. */
    @Column(nullable = false)
    private int version = 1;

    /** Composition : les lignes vivent et meurent avec la commande. */
    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<LigneCommande> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Paiement> paiements = new ArrayList<>();

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ModificationCommande> modifications = new ArrayList<>();

    public Commande() { }

    public Commande(TableRestaurant table, Utilisateur serveur) {
        this.table = table;
        this.serveur = serveur;
    }

    // ---------- Calculs (RG-07, RG-08) : jamais stockés, toujours recalculés ----------

    public BigDecimal getTotal() {
        return lignes.stream().map(LigneCommande::getSousTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Somme des montants payés, pourboires exclus. */
    public BigDecimal getTotalPaye() {
        return paiements.stream().map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalPourboires() {
        return paiements.stream().map(Paiement::getPourboire).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getResteAPayer() {
        BigDecimal reste = getTotal().subtract(getTotalPaye());
        return reste.signum() < 0 ? BigDecimal.ZERO : reste;
    }

    public boolean estEntierementPayee() {
        return getTotalPaye().compareTo(getTotal()) >= 0;
    }

    // ---------- Gestion des lignes ----------

    public LigneCommande ligneDe(Long produitId) {
        return lignes.stream()
                .filter(l -> Objects.equals(l.getProduit().getId(), produitId))
                .findFirst().orElse(null);
    }

    public int quantiteDe(Long produitId) {
        LigneCommande l = ligneDe(produitId);
        return l == null ? 0 : l.getQuantite();
    }

    public void ajouterLigne(LigneCommande ligne) {
        ligne.setCommande(this);
        lignes.add(ligne);
    }

    public void retirerLigne(LigneCommande ligne) {
        lignes.remove(ligne);
        ligne.setCommande(null);
    }

    public void ajouterPaiement(Paiement p) {
        p.setCommande(this);
        paiements.add(p);
    }

    public void ajouterModification(ModificationCommande m) {
        m.setCommande(this);
        modifications.add(m);
    }

    public List<ModificationCommande> modificationsDeVersion(int v) {
        return modifications.stream().filter(m -> m.getVersion() == v).toList();
    }

    public int getNombreArticles() {
        return lignes.stream().mapToInt(LigneCommande::getQuantite).sum();
    }

    // ---------- Accesseurs ----------

    public Long getId() { return id; }
    public TableRestaurant getTable() { return table; }
    public void setTable(TableRestaurant table) { this.table = table; }
    public Utilisateur getServeur() { return serveur; }
    public void setServeur(Utilisateur serveur) { this.serveur = serveur; }
    public StatutCommande getStatut() { return statut; }
    public void setStatut(StatutCommande statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public String getRemarque() { return remarque; }
    public void setRemarque(String remarque) { this.remarque = remarque; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public List<LigneCommande> getLignes() { return lignes; }
    public List<Paiement> getPaiements() { return paiements; }
    public List<ModificationCommande> getModifications() { return modifications; }

    /** Pour les JSP : les dates java.time ne passent pas par fmt:formatDate. */
    public String getDateCreationTexte() { return Formats.dateHeure(dateCreation); }
    public String getHeureTexte() { return Formats.heure(dateCreation); }
    public boolean isOuverte() { return statut.estOuverte(); }
}
