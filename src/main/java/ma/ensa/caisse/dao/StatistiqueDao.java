package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.StatutCommande;
import ma.ensa.caisse.service.LigneStat;
import ma.ensa.caisse.util.HibernateUtil;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Requêtes d'agrégation HQL (group by / sum / count) pour l'espace admin. */
public class StatistiqueDao {

    private Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    /** (date, montant) de chaque paiement de la période : agrégé ensuite en Java par jour/semaine/mois. */
    public List<Object[]> paiements(LocalDateTime debut, LocalDateTime fin) {
        return session().createQuery(
                        "select p.date, p.montant from Paiement p where p.date >= :d and p.date < :f", Object[].class)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList();
    }

    public long commandesPayees(LocalDateTime debut, LocalDateTime fin) {
        return session().createQuery(
                        "select count(distinct p.commande) from Paiement p where p.date >= :d and p.date < :f "
                                + "and p.commande.statut = :st", Long.class)
                .setParameter("d", debut).setParameter("f", fin).setParameter("st", StatutCommande.PAYEE)
                .getSingleResult();
    }

    /** Produits les plus vendus (BF-38). */
    public List<LigneStat> topProduits(LocalDateTime debut, LocalDateTime fin, int limite) {
        return convertir(session().createQuery(
                        "select l.produit.nom, sum(l.quantite), sum(l.prixUnitaire * l.quantite) "
                                + "from LigneCommande l where l.commande.statut = :st "
                                + "and l.commande.dateCreation >= :d and l.commande.dateCreation < :f "
                                + "group by l.produit.nom order by sum(l.quantite) desc", Object[].class)
                .setParameter("st", StatutCommande.PAYEE)
                .setParameter("d", debut).setParameter("f", fin)
                .setMaxResults(limite)
                .getResultList());
    }

    /** Consommation par catégorie (BF-38). */
    public List<LigneStat> parCategorie(LocalDateTime debut, LocalDateTime fin) {
        return convertir(session().createQuery(
                        "select l.produit.categorie.nom, sum(l.quantite), sum(l.prixUnitaire * l.quantite) "
                                + "from LigneCommande l where l.commande.statut = :st "
                                + "and l.commande.dateCreation >= :d and l.commande.dateCreation < :f "
                                + "group by l.produit.categorie.nom order by sum(l.prixUnitaire * l.quantite) desc",
                        Object[].class)
                .setParameter("st", StatutCommande.PAYEE)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList());
    }

    /** Pourboires par serveur : (nom, nb commandes, total pourboires) (BF-39). */
    public List<LigneStat> pourboiresParServeur(LocalDateTime debut, LocalDateTime fin) {
        return convertir(session().createQuery(
                        "select p.commande.serveur.nom, count(distinct p.commande), sum(p.pourboire) "
                                + "from Paiement p where p.date >= :d and p.date < :f "
                                + "group by p.commande.serveur.nom order by sum(p.pourboire) desc", Object[].class)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList());
    }

    /** Commandes modifiées par serveur : (nom, nb commandes modifiées, nb changements) (BF-39). */
    public List<LigneStat> modificationsParAuteur(LocalDateTime debut, LocalDateTime fin) {
        return convertir(session().createQuery(
                        "select m.auteur.nom, count(distinct m.commande), count(m) "
                                + "from ModificationCommande m where m.date >= :d and m.date < :f "
                                + "group by m.auteur.nom order by count(m) desc", Object[].class)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList());
    }

    /** Annulations par serveur : (nom, nb annulations, 0). */
    public List<LigneStat> annulationsParServeur(LocalDateTime debut, LocalDateTime fin) {
        return convertir(session().createQuery(
                        "select c.serveur.nom, count(c), 0 from Commande c where c.statut = :st "
                                + "and c.dateCreation >= :d and c.dateCreation < :f "
                                + "group by c.serveur.nom order by count(c) desc", Object[].class)
                .setParameter("st", StatutCommande.ANNULEE)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList());
    }

    private static List<LigneStat> convertir(List<Object[]> lignes) {
        return lignes.stream()
                .map(r -> new LigneStat((String) r[0], ((Number) r[1]).longValue(), versDecimal(r[2])))
                .toList();
    }

    private static BigDecimal versDecimal(Object o) {
        if (o == null) return BigDecimal.ZERO;
        if (o instanceof BigDecimal b) return b;
        return new BigDecimal(o.toString());
    }
}
