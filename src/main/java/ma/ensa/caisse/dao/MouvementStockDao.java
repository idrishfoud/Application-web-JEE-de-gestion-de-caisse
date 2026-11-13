package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.MouvementStock;

import java.util.List;

public class MouvementStockDao extends GenericDao<MouvementStock> {

    public MouvementStockDao() { super(MouvementStock.class); }

    public List<MouvementStock> recents(int nombre) {
        return session().createQuery(
                        "from MouvementStock m join fetch m.produit join fetch m.utilisateur order by m.date desc",
                        MouvementStock.class)
                .setMaxResults(nombre)
                .getResultList();
    }
}
