package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.Role;
import ma.ensa.caisse.model.Utilisateur;

import java.util.List;

public class UtilisateurDao extends GenericDao<Utilisateur> {

    public UtilisateurDao() { super(Utilisateur.class); }

    public Utilisateur trouverParLogin(String login) {
        return session().createQuery("from Utilisateur where login = :login", Utilisateur.class)
                .setParameter("login", login)
                .uniqueResult();
    }

    public List<Utilisateur> tousTries() {
        return session().createQuery("from Utilisateur order by role, nom", Utilisateur.class).getResultList();
    }

    public List<Utilisateur> parRole(Role role) {
        return session().createQuery("from Utilisateur where role = :r order by nom", Utilisateur.class)
                .setParameter("r", role).getResultList();
    }
}
