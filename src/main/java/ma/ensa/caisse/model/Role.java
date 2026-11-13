package ma.ensa.caisse.model;

/** Rôle d'un utilisateur : détermine l'espace auquel il a accès. */
public enum Role {
    ADMIN("Administrateur"),
    CAISSIER("Caissier"),
    SERVEUR("Serveur");

    private final String libelle;

    Role(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}
