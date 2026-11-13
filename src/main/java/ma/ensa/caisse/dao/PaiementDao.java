package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.ModePaiement;
import ma.ensa.caisse.model.Paiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaiementDao extends GenericDao<Paiement> {

    public PaiementDao() { super(Paiement.class); }

    public BigDecimal totalMontant(LocalDateTime debut, LocalDateTime fin, ModePaiement mode) {
        BigDecimal r = session().createQuery(
                        "select sum(p.montant) from Paiement p where p.date >= :d and p.date < :f and p.mode = :m",
                        BigDecimal.class)
                .setParameter("d", debut).setParameter("f", fin).setParameter("m", mode)
                .getSingleResult();
        return r == null ? BigDecimal.ZERO : r;
    }

    public BigDecimal totalPourboires(LocalDateTime debut, LocalDateTime fin) {
        BigDecimal r = session().createQuery(
                        "select sum(p.pourboire) from Paiement p where p.date >= :d and p.date < :f", BigDecimal.class)
                .setParameter("d", debut).setParameter("f", fin)
                .getSingleResult();
        return r == null ? BigDecimal.ZERO : r;
    }

    public List<Paiement> entre(LocalDateTime debut, LocalDateTime fin) {
        return session().createQuery(
                        "from Paiement p join fetch p.commande c join fetch c.table join fetch p.caissier "
                                + "where p.date >= :d and p.date < :f order by p.date", Paiement.class)
                .setParameter("d", debut).setParameter("f", fin)
                .getResultList();
    }
}
