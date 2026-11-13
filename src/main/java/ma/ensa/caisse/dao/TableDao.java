package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.TableRestaurant;

import java.util.List;

public class TableDao extends GenericDao<TableRestaurant> {

    public TableDao() { super(TableRestaurant.class); }

    public List<TableRestaurant> toutesTriees() {
        return session().createQuery("from TableRestaurant order by numero", TableRestaurant.class).getResultList();
    }

    public List<TableRestaurant> actives() {
        return session().createQuery("from TableRestaurant where active = true order by numero", TableRestaurant.class)
                .getResultList();
    }

    public TableRestaurant parNumero(int numero) {
        return session().createQuery("from TableRestaurant where numero = :n", TableRestaurant.class)
                .setParameter("n", numero).uniqueResult();
    }
}
