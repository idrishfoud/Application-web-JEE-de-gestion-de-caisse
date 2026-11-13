package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.*;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.MetierException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** CRUD de l'espace admin (BF-30 à BF-33) avec leurs règles de validation. */
public class AdministrationService {

    private final CategorieDao categorieDao = new CategorieDao();
    private final ProduitDao produitDao = new ProduitDao();
    private final TableDao tableDao = new TableDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final CommandeDao commandeDao = new CommandeDao();
    private final MouvementStockDao mouvementDao = new MouvementStockDao();

    // ================================================================ Catégories

    public List<Categorie> categories() { return categorieDao.toutesTriees(); }

    public Categorie categorie(Long id) { return categorieDao.trouver(id); }

    public void enregistrerCategorie(Long id, String nom) {
        nom = obligatoire(nom, "Le nom");
        Categorie existante = categorieDao.parNom(nom);
        if (existante != null && !Objects.equals(existante.getId(), id)) {
            throw new MetierException("La catégorie « " + nom + " » existe déjà.");
        }
        if (id == null) {
            categorieDao.enregistrer(new Categorie(nom));
        } else {
            trouver(categorieDao.trouver(id), "Catégorie").setNom(nom);
        }
    }

    public void supprimerCategorie(Long id) {
        Categorie c = trouver(categorieDao.trouver(id), "Catégorie");
        if (categorieDao.nombreDeProduits(c) > 0) {
            throw new MetierException("Impossible : la catégorie contient des produits.");
        }
        categorieDao.supprimer(c);
    }

    // ================================================================ Produits

    public List<Produit> produits() { return produitDao.tousTries(); }

    public Produit produit(Long id) { return produitDao.trouver(id); }

    public void enregistrerProduit(Long id, String nom, BigDecimal prix, Long categorieId, boolean disponible,
                                   boolean suiviStock, int seuil, int stockInitial, Utilisateur admin) {
        nom = obligatoire(nom, "Le nom");
        if (prix == null || prix.signum() <= 0) throw new MetierException("Le prix doit être positif.");
        if (seuil < 0 || stockInitial < 0) throw new MetierException("Les quantités ne peuvent pas être négatives.");
        Categorie categorie = trouver(categorieDao.trouver(categorieId), "Catégorie");

        Produit p;
        if (id == null) {
            p = new Produit(nom, prix, categorie);
            p.setSuiviStock(suiviStock);
            p.setQuantiteStock(suiviStock ? stockInitial : 0);
            produitDao.enregistrer(p);
            if (suiviStock && stockInitial > 0) {
                mouvementDao.enregistrer(new MouvementStock(p, admin, TypeMouvement.REAPPRO, stockInitial));
            }
        } else {
            p = trouver(produitDao.trouver(id), "Produit");
            p.setNom(nom);
            p.setPrix(prix); // les anciennes commandes gardent leur prix (RG-06)
            p.setCategorie(categorie);
            p.setSuiviStock(suiviStock);
        }
        p.setDisponible(disponible);
        p.setSeuilAlerte(seuil);
    }

    public void supprimerProduit(Long id) {
        Produit p = trouver(produitDao.trouver(id), "Produit");
        if (produitDao.nombreDeLignes(p) > 0) {
            throw new MetierException("Ce produit figure dans des commandes : rendez-le indisponible au lieu de le supprimer.");
        }
        produitDao.supprimer(p);
    }

    // ================================================================ Tables

    public List<TableRestaurant> tables() { return tableDao.toutesTriees(); }

    public TableRestaurant table(Long id) { return tableDao.trouver(id); }

    public void enregistrerTable(Long id, int numero, int capacite, boolean active) {
        if (numero <= 0) throw new MetierException("Le numéro doit être positif.");
        if (capacite <= 0) throw new MetierException("La capacité doit être positive.");
        TableRestaurant existante = tableDao.parNumero(numero);
        if (existante != null && !Objects.equals(existante.getId(), id)) {
            throw new MetierException("La table n°" + numero + " existe déjà.");
        }
        TableRestaurant t;
        if (id == null) {
            t = new TableRestaurant(numero, capacite);
            tableDao.enregistrer(t);
        } else {
            t = trouver(tableDao.trouver(id), "Table");
            if (!active && commandeDao.ouverteDeLaTable(id) != null) {
                throw new MetierException("Impossible de désactiver une table qui a une commande ouverte.");
            }
            t.setNumero(numero);
            t.setCapacite(capacite);
        }
        t.setActive(active);
    }

    public void supprimerTable(Long id) {
        TableRestaurant t = trouver(tableDao.trouver(id), "Table");
        if (commandeDao.compterPourTable(id) > 0) {
            throw new MetierException("Cette table a un historique de commandes : désactivez-la au lieu de la supprimer.");
        }
        tableDao.supprimer(t);
    }

    // ================================================================ Utilisateurs

    public List<Utilisateur> utilisateurs() { return utilisateurDao.tousTries(); }

    public Utilisateur utilisateur(Long id) { return utilisateurDao.trouver(id); }

    public void enregistrerUtilisateur(Long id, String nom, String login, String motDePasse, Role role,
                                       boolean actif, Utilisateur courant) {
        nom = obligatoire(nom, "Le nom");
        login = obligatoire(login, "L'identifiant").toLowerCase();
        if (role == null) throw new MetierException("Choisissez un rôle.");
        boolean nouveauMdp = motDePasse != null && !motDePasse.isBlank();
        if (nouveauMdp && motDePasse.length() < 4) {
            throw new MetierException("Le mot de passe doit contenir au moins 4 caractères.");
        }
        Utilisateur existant = utilisateurDao.trouverParLogin(login);
        if (existant != null && !Objects.equals(existant.getId(), id)) {
            throw new MetierException("L'identifiant « " + login + " » est déjà utilisé.");
        }

        Utilisateur u;
        if (id == null) {
            if (!nouveauMdp) throw new MetierException("Le mot de passe est obligatoire.");
            u = new Utilisateur(nom, login, AuthService.hacher(motDePasse), role);
            utilisateurDao.enregistrer(u);
        } else {
            u = trouver(utilisateurDao.trouver(id), "Utilisateur");
            if (Objects.equals(u.getId(), courant.getId()) && (!actif || role != Role.ADMIN)) {
                throw new MetierException("Vous ne pouvez pas désactiver votre propre compte ni retirer votre rôle admin.");
            }
            u.setNom(nom);
            u.setLogin(login);
            u.setRole(role);
            if (nouveauMdp) u.setMotDePasseHash(AuthService.hacher(motDePasse));
        }
        u.setActif(actif);
    }

    // ================================================================ Outils

    private static String obligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) throw new MetierException(champ + " est obligatoire.");
        return valeur.trim();
    }

    private static <T> T trouver(T entite, String type) {
        if (entite == null) throw new MetierException(type + " introuvable.");
        return entite;
    }
}
