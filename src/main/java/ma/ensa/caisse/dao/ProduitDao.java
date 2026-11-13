package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.Produit;

import java.util.List;

public class ProduitDao extends GenericDao<Produit> {

    public ProduitDao() { super(Produit.class); }

    /** "join fetch" charge la catégorie dans la même requête (évite N+1 requêtes). */
    public List<Produit> tousTries() {
        return session().createQuery(
                "from Produit p join fetch p.categorie c order by c.nom, p.nom", Produit.class).getResultList();
    }

    public List<Produit> suivisEnStock() {
        return session().createQuery(
                "from Produit p join fetch p.categorie where p.suiviStock = true order by p.nom", Produit.class)
                .getResultList();
    }

    public List<Produit> enAlerte() {
        return session().createQuery(
                "from Produit p where p.suiviStock = true and p.quantiteStock <= p.seuilAlerte order by p.nom",
                Produit.class).getResultList();
    }

    public long nombreDeLignes(Produit p) {
        return session().createQuery("select count(l) from LigneCommande l where l.produit = :p", Long.class)
                .setParameter("p", p).getSingleResult();
    }
}
