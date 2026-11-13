package ma.ensa.caisse.dao;

import ma.ensa.caisse.model.Categorie;

import java.util.List;

public class CategorieDao extends GenericDao<Categorie> {

    public CategorieDao() { super(Categorie.class); }

    public List<Categorie> toutesTriees() {
        return session().createQuery("from Categorie order by nom", Categorie.class).getResultList();
    }

    public Categorie parNom(String nom) {
        return session().createQuery("from Categorie where lower(nom) = lower(:n)", Categorie.class)
                .setParameter("n", nom).uniqueResult();
    }

    public long nombreDeProduits(Categorie c) {
        return session().createQuery("select count(p) from Produit p where p.categorie = :c", Long.class)
                .setParameter("c", c).getSingleResult();
    }
}
