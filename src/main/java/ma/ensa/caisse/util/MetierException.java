package ma.ensa.caisse.util;

/** Violation d'une règle de gestion : le message est affiché tel quel à l'utilisateur. */
public class MetierException extends RuntimeException {
    public MetierException(String message) { super(message); }
}
