package ma.ensa.caisse.web;

import ma.ensa.caisse.model.Role;

/** Expose aux tests la règle d'accès (package-private) d'AuthFilter. */
public final class AuthFilterAcces {
    private AuthFilterAcces() { }

    public static boolean autorise(String chemin, Role role) {
        return AuthFilter.autorise(chemin, role);
    }
}
