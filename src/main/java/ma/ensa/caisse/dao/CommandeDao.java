package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.Commande;
import ma.ensa.caisse.model.StatutCommande;
import ma.ensa.caisse.model.Utilisateur;

import java.time.LocalDateTime;
import java.util.List;

public class CommandeDao extends GenericDao<Commande> {

    private static final String OUVERTE = "c.statut not in (:fermes)";
    private static final List<StatutCommande> FERMES = List.of(StatutCommande.PAYEE, StatutCommande.ANNULEE);

    public CommandeDao() { super(Commande.class); }

    /** RG-03 : au plus une commande ouverte par table. */
    public Commande ouverteDeLaTable(Long tableId) {
        return session().createQuery(
                        "from Commande c where c.table.id = :t and " + OUVERTE, Commande.class)
                .setParameter("t", tableId)
                .setParameter("fermes", FERMES)
                .setMaxResults(1)
                .uniqueResult();
    }

    public List<Commande> ouvertes() {
        return session().createQuery(
                        "from Commande c join fetch c.table join fetch c.serveur where " + OUVERTE
                                + " order by c.dateCreation", Commande.class)
                .setParameter("fermes", FERMES)
                .getResultList();
    }

    public List<Commande> ouvertesDuServeur(Utilisateur serveur) {
        return session().createQuery(
                        "from Commande c join fetch c.table where c.serveur = :s and " + OUVERTE
                                + " order by c.dateCreation", Commande.class)
                .setParameter("s", serveur)
                .setParameter("fermes", FERMES)
                .getResultList();
    }

    public long compterPourTable(Long tableId) {
        return session().createQuery("select count(c) from Commande c where c.table.id = :t", Long.class)
                .setParameter("t", tableId).getSingleResult();
    }

    public long compterPourUtilisateur(Long utilisateurId) {
        return session().createQuery("select count(c) from Commande c where c.serveur.id = :u", Long.class)
                .setParameter("u", utilisateurId).getSingleResult();
    }

    /** Historique (BF-36), avec filtre facultatif sur le statut. */
    public List<Commande> entre(LocalDateTime debut, LocalDateTime fin, StatutCommande statut) {
        String hql = "from Commande c join fetch c.table join fetch c.serveur "
                + "where c.dateCreation >= :d and c.dateCreation < :f"
                + (statut != null ? " and c.statut = :st" : "")
                + " order by c.dateCreation desc";
        var q = session().createQuery(hql, Commande.class)
                .setParameter("d", debut)
                .setParameter("f", fin);
        if (statut != null) q.setParameter("st", statut);
        return q.getResultList();
    }

    public long compterEntre(LocalDateTime debut, LocalDateTime fin, StatutCommande statut) {
        return session().createQuery(
                        "select count(c) from Commande c where c.dateCreation >= :d and c.dateCreation < :f "
                                + "and c.statut = :st", Long.class)
                .setParameter("d", debut)
                .setParameter("f", fin)
                .setParameter("st", statut)
                .getSingleResult();
    }
}
