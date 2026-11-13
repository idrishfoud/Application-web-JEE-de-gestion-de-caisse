package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.SessionCaisse;

import java.time.LocalDate;
import java.util.List;

public class SessionCaisseDao extends GenericDao<SessionCaisse> {

    public SessionCaisseDao() { super(SessionCaisse.class); }

    public SessionCaisse duJour(LocalDate jour) {
        return session().createQuery("from SessionCaisse where jour = :j", SessionCaisse.class)
                .setParameter("j", jour).uniqueResult();
    }

    /** Sessions déjà fermées, les plus récentes d'abord. */
    public List<SessionCaisse> fermeesRecentes(int nombre) {
        return session().createQuery(
                        "from SessionCaisse s join fetch s.ouvertePar where s.dateFermeture is not null order by s.jour desc",
                        SessionCaisse.class)
                .setMaxResults(nombre)
                .getResultList();
    }
}
