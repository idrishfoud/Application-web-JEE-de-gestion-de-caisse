package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.UtilisateurDao;
import ma.ensa.caisse.model.Utilisateur;
import org.mindrot.jbcrypt.BCrypt;

/** Authentification (CU-01). */
public class AuthService {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    /** @return l'utilisateur si identifiants corrects et compte actif, sinon null (sans dire pourquoi). */
    public Utilisateur authentifier(String login, String motDePasse) {
        if (login == null || motDePasse == null) return null;
        Utilisateur u = utilisateurDao.trouverParLogin(login.trim());
        if (u == null || !u.isActif()) return null;       // RG-14
        return verifier(motDePasse, u.getMotDePasseHash()) ? u : null;
    }

    public static String hacher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt());
    }

    public static boolean verifier(String motDePasse, String hash) {
        try {
            return BCrypt.checkpw(motDePasse, hash);
        } catch (IllegalArgumentException e) { // hash mal formé
            return false;
        }
    }
}
