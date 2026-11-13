package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.ClotureCaisse;

import java.time.LocalDate;
import java.util.List;

public class ClotureDao extends GenericDao<ClotureCaisse> {

    public ClotureDao() { super(ClotureCaisse.class); }

    public ClotureCaisse duJour(LocalDate jour) {
        return session().createQuery("from ClotureCaisse where jour = :j", ClotureCaisse.class)
                .setParameter("j", jour).uniqueResult();
    }

    public boolean journeeCloturee(LocalDate jour) {
        return duJour(jour) != null;
    }

    public List<ClotureCaisse> toutesRecentes() {
        return session().createQuery("from ClotureCaisse c join fetch c.caissier order by c.jour desc",
                ClotureCaisse.class).getResultList();
    }
}
