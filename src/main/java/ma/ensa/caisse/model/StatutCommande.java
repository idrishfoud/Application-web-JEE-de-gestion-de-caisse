package ma.ensa.caisse.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'une commande (diagramme d'états, étape 4).
 * Les transitions autorisées sont centralisées ici.
 */
public enum StatutCommande {
    SAISIE("Saisie"),
    EN_PREPARATION("En préparation"),
    PRETE("Prête"),
    SERVIE("Servie"),
    PAYEE("Payée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutCommande(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    /** Une commande ouverte occupe sa table et peut encore être modifiée (RG-03, RG-04). */
    public boolean estOuverte() {
        return this != PAYEE && this != ANNULEE;
    }

    /** Transitions autorisées du diagramme d'états. */
    public boolean peutPasserA(StatutCommande cible) {
        return transitions().contains(cible);
    }

    private Set<StatutCommande> transitions() {
        return switch (this) {
            case SAISIE -> EnumSet.of(EN_PREPARATION, PAYEE, ANNULEE);
            case EN_PREPARATION -> EnumSet.of(PRETE, PAYEE, ANNULEE);
            case PRETE -> EnumSet.of(EN_PREPARATION, SERVIE, PAYEE, ANNULEE);
            case SERVIE -> EnumSet.of(EN_PREPARATION, PAYEE, ANNULEE);
            case PAYEE, ANNULEE -> EnumSet.noneOf(StatutCommande.class);
        };
    }

    /** Statut suivant proposé au serveur (bouton « étape suivante »), ou null. */
    public StatutCommande suivant() {
        return switch (this) {
            case SAISIE -> EN_PREPARATION;
            case EN_PREPARATION -> PRETE;
            case PRETE -> SERVIE;
            default -> null;
        };
    }
}
