package ma.ensa.caisse.util;

import ma.ensa.caisse.dao.*;
import ma.ensa.caisse.model.*;
import ma.ensa.caisse.service.AuthService;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Données de démonstration, insérées une seule fois (base vide) :
 * comptes, 40 tables, menu, et 60 jours d'historique pour que les statistiques aient du sens.
 *
 * Comptes créés (à changer en production) :
 *   admin / admin123 · caissier / caisse123 · youssef, karim, salma / serveur123
 */
public class DonneesInitiales {

    private final Random hasard = new Random(42); // graine fixe : mêmes données à chaque installation
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    private Session session() {
        return HibernateUtil.getSessionFactory().getCurrentSession();
    }

    public void remplirSiVide() {
        if (utilisateurDao.compter() > 0) return;

        Utilisateur admin = utilisateur("Administrateur", "admin", "admin123", Role.ADMIN);
        Utilisateur caissier = utilisateur("Nadia", "caissier", "caisse123", Role.CAISSIER);
        List<Utilisateur> serveurs = List.of(
                utilisateur("Youssef", "youssef", "serveur123", Role.SERVEUR),
                utilisateur("Karim", "karim", "serveur123", Role.SERVEUR),
                utilisateur("Salma", "salma", "serveur123", Role.SERVEUR));

        List<TableRestaurant> tables = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            TableRestaurant t = new TableRestaurant(i, i % 5 == 0 ? 6 : (i % 2 == 0 ? 4 : 2));
            session().persist(t);
            tables.add(t);
        }

        List<Produit> menu = new ArrayList<>();
        Categorie chaudes = categorie("Boissons chaudes");
        menu.add(produit("Café noir", "10", chaudes));
        menu.add(produit("Café crème", "12", chaudes));
        menu.add(produit("Nous-nous", "12", chaudes));
        menu.add(produit("Thé à la menthe", "10", chaudes));
        menu.add(produit("Chocolat chaud", "15", chaudes));
        Categorie fraiches = categorie("Boissons fraîches");
        menu.add(produitStock("Coca-Cola 33cl", "12", fraiches, 48, 10, admin));
        menu.add(produitStock("Fanta 33cl", "12", fraiches, 8, 10, admin));
        menu.add(produitStock("Eau minérale 50cl", "6", fraiches, 60, 12, admin));
        menu.add(produit("Jus d'orange pressé", "15", fraiches));
        menu.add(produit("Jus d'avocat", "20", fraiches));
        Categorie petitDej = categorie("Petit-déjeuner");
        menu.add(produit("Msemen", "8", petitDej));
        menu.add(produit("Harcha", "8", petitDej));
        menu.add(produit("Petit-déjeuner complet", "35", petitDej));
        menu.add(produit("Omelette", "20", petitDej));
        Categorie plats = categorie("Plats");
        menu.add(produit("Tajine de poulet", "60", plats));
        menu.add(produit("Tajine de kefta", "55", plats));
        menu.add(produit("Couscous", "60", plats));
        menu.add(produit("Pizza margherita", "45", plats));
        menu.add(produit("Panini poulet", "30", plats));
        menu.add(produit("Salade marocaine", "20", plats));
        Categorie desserts = categorie("Desserts");
        menu.add(produit("Crêpe au chocolat", "20", desserts));
        menu.add(produit("Salade de fruits", "18", desserts));
        menu.add(produitStock("Pâtisserie marocaine", "6", desserts, 30, 8, admin));

        genererHistorique(tables, menu, serveurs, caissier);
        genererJourneeEnCours(tables, menu, serveurs, caissier);
    }

    // ---------------------------------------------------------------- Historique (60 jours clôturés)

    private void genererHistorique(List<TableRestaurant> tables, List<Produit> menu,
                                   List<Utilisateur> serveurs, Utilisateur caissier) {
        LocalDate aujourdhui = LocalDate.now();
        for (int j = 60; j >= 1; j--) {
            LocalDate jour = aujourdhui.minusDays(j);
            boolean weekEnd = jour.getDayOfWeek().getValue() >= 6;
            int nb = (weekEnd ? 28 : 16) + hasard.nextInt(10);

            SessionCaisse journee = new SessionCaisse(jour, caissier, BigDecimal.valueOf(500));
            journee.setDateOuverture(jour.atTime(7, 45));
            for (int i = 0; i < nb; i++) {
                LocalDateTime heure = jour.atTime(8 + hasard.nextInt(15), hasard.nextInt(60));
                Commande c = commandeAleatoire(tables, menu, serveurs, heure);
                if (hasard.nextInt(100) < 6) {
                    annuler(c, heure.plusMinutes(10));
                    journee.setNbAnnulations(journee.getNbAnnulations() + 1);
                } else {
                    payer(c, caissier, heure.plusMinutes(30 + hasard.nextInt(60)));
                    journee.setNbCommandes(journee.getNbCommandes() + 1);
                    for (Paiement p : c.getPaiements()) {
                        if (p.getMode() == ModePaiement.ESPECES) journee.setTotalEspeces(journee.getTotalEspeces().add(p.getMontant()));
                        else journee.setTotalCarte(journee.getTotalCarte().add(p.getMontant()));
                        journee.setTotalPourboires(journee.getTotalPourboires().add(p.getPourboire()));
                    }
                }
                session().persist(c);
            }
            journee.setFermeePar(caissier);
            journee.setDateFermeture(jour.atTime(23, 45));
            session().persist(journee);
        }
    }

    // ---------------------------------------------------------------- Aujourd'hui : quelques commandes en cours

    private void genererJourneeEnCours(List<TableRestaurant> tables, List<Produit> menu,
                                       List<Utilisateur> serveurs, Utilisateur caissier) {
        LocalDateTime maintenant = LocalDateTime.now();
        // La caisse du jour est ouverte : on peut encaisser tout de suite
        SessionCaisse caisseDuJour = new SessionCaisse(LocalDate.now(), caissier, BigDecimal.valueOf(500));
        caisseDuJour.setDateOuverture(maintenant.minusHours(2));
        session().persist(caisseDuJour);
        int[] tablesPayees = {2, 9, 15};
        for (int n : tablesPayees) {
            Commande c = commandeAleatoire(List.of(tables.get(n - 1)), menu, serveurs, maintenant.minusMinutes(90 + n));
            payer(c, caissier, maintenant.minusMinutes(30 + n));
            session().persist(c);
        }
        StatutCommande[] statuts = {StatutCommande.SAISIE, StatutCommande.EN_PREPARATION,
                StatutCommande.PRETE, StatutCommande.SERVIE};
        int[] tablesOuvertes = {3, 7, 12, 18};
        for (int i = 0; i < tablesOuvertes.length; i++) {
            Commande c = commandeAleatoire(List.of(tables.get(tablesOuvertes[i] - 1)), menu, serveurs,
                    maintenant.minusMinutes(5 + 10L * i));
            c.setStatut(statuts[i]);
            session().persist(c);
        }
    }

    // ---------------------------------------------------------------- Outils

    private Commande commandeAleatoire(List<TableRestaurant> tables, List<Produit> menu,
                                       List<Utilisateur> serveurs, LocalDateTime heure) {
        Utilisateur serveur = serveurs.get(hasard.nextInt(serveurs.size()));
        Commande c = new Commande(tables.get(hasard.nextInt(tables.size())), serveur);
        c.setDateCreation(heure);
        int nbProduits = 1 + hasard.nextInt(4);
        Set<Produit> choisis = new LinkedHashSet<>();
        while (choisis.size() < nbProduits) choisis.add(menuPondere(menu));
        for (Produit p : choisis) c.ajouterLigne(new LigneCommande(p, 1 + hasard.nextInt(3)));

        if (hasard.nextInt(100) < 12) { // le serveur a oublié un article : modification
            Produit ajout = menuPondere(menu);
            LigneCommande l = c.ligneDe(ajout.getId());
            if (l == null) c.ajouterLigne(new LigneCommande(ajout, 1));
            else l.setQuantite(l.getQuantite() + 1);
            c.setVersion(2);
            ModificationCommande m = new ModificationCommande(serveur, 2, "+1 " + ajout.getNom());
            m.setDate(heure.plusMinutes(5));
            c.ajouterModification(m);
        }
        return c;
    }

    /** Les boissons chaudes sortent plus souvent : le "top produits" est réaliste. */
    private Produit menuPondere(List<Produit> menu) {
        return hasard.nextInt(100) < 45 ? menu.get(hasard.nextInt(5)) : menu.get(hasard.nextInt(menu.size()));
    }

    private void payer(Commande c, Utilisateur caissier, LocalDateTime date) {
        BigDecimal total = c.getTotal();
        boolean partage = total.compareTo(BigDecimal.valueOf(60)) > 0 && hasard.nextInt(100) < 25;
        BigDecimal[] parts = partage
                ? new BigDecimal[]{total.divide(BigDecimal.valueOf(2), 2, RoundingMode.DOWN), null}
                : new BigDecimal[]{total};
        if (partage) parts[1] = total.subtract(parts[0]);
        for (BigDecimal montant : parts) {
            ModePaiement mode = hasard.nextInt(100) < 65 ? ModePaiement.ESPECES : ModePaiement.CARTE;
            BigDecimal tip = hasard.nextInt(100) < 40 ? BigDecimal.valueOf(2 + 2L * hasard.nextInt(5)) : BigDecimal.ZERO;
            BigDecimal recu = montant.add(tip);
            if (mode == ModePaiement.ESPECES) recu = recu.divide(BigDecimal.TEN, 0, RoundingMode.UP).multiply(BigDecimal.TEN);
            Paiement p = new Paiement(caissier, mode, montant, recu, recu.subtract(montant).subtract(tip), tip);
            p.setDate(date);
            c.ajouterPaiement(p);
        }
        c.setStatut(StatutCommande.PAYEE);
    }

    private void annuler(Commande c, LocalDateTime date) {
        c.setStatut(StatutCommande.ANNULEE);
        c.setMotifAnnulation("Client parti avant d'être servi");
        c.setVersion(c.getVersion() + 1);
        ModificationCommande m = new ModificationCommande(c.getServeur(), c.getVersion(),
                "Motif : " + c.getMotifAnnulation());
        m.setDate(date);
        c.ajouterModification(m);
    }

    private Utilisateur utilisateur(String nom, String login, String mdp, Role role) {
        Utilisateur u = new Utilisateur(nom, login, AuthService.hacher(mdp), role);
        session().persist(u);
        return u;
    }

    private Categorie categorie(String nom) {
        Categorie c = new Categorie(nom);
        session().persist(c);
        return c;
    }

    private Produit produit(String nom, String prix, Categorie categorie) {
        Produit p = new Produit(nom, new BigDecimal(prix), categorie);
        session().persist(p);
        return p;
    }

    private Produit produitStock(String nom, String prix, Categorie categorie, int stock, int seuil, Utilisateur admin) {
        Produit p = produit(nom, prix, categorie);
        p.setSuiviStock(true);
        p.setQuantiteStock(stock);
        p.setSeuilAlerte(seuil);
        session().persist(new MouvementStock(p, admin, TypeMouvement.REAPPRO, stock));
        return p;
    }
}
