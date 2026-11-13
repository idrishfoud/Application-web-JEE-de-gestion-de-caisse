package ma.ensa.caisse.dao;

import ma.ensa.caisse.util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;

/**
 * CRUD commun à toutes les entités.
 * La session et la transaction sont ouvertes par TransactionFilter :
 * le DAO se contente de récupérer la session courante (getCurrentSession).
 */
public abstract class GenericDao<T> {

    private final Class<T> type;

    protected GenericDao(Class<T> type) {
        this.type = type;
    }

    protected Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    public T trouver(Long id) {
        return id == null ? null : session().get(type, id);
    }

    public List<T> tous() {
        return session().createQuery("from " + type.getSimpleName(), type).getResultList();
    }

    public void enregistrer(T entite) {
        session().persist(entite);
    }

    public void supprimer(T entite) {
        session().remove(entite);
    }

    public long compter() {
        return session().createQuery("select count(e) from " + type.getSimpleName() + " e", Long.class)
                .getSingleResult();
    }
}
