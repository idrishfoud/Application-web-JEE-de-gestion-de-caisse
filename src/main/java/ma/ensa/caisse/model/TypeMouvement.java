package ma.ensa.caisse.model;

/** Raison d'un mouvement de stock. */
public enum TypeMouvement {
    VENTE,       // sortie : produit commandé
    RETOUR,      // entrée : produit retiré d'une commande ou commande annulée
    REAPPRO,     // entrée : réapprovisionnement par l'admin
    AJUSTEMENT   // correction manuelle (inventaire)
}
