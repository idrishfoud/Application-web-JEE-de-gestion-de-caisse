package ma.ensa.caisse.model;

public enum ModePaiement {
    ESPECES("Espèces"),
    CARTE("Carte");

    private final String libelle;

    ModePaiement(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}
