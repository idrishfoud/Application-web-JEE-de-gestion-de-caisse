package ma.ensa.caisse.service;

import ma.ensa.caisse.model.*;
import ma.ensa.caisse.util.MetierException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de la logique de saisie / modification (sans base de données). */
class CommandeServiceTest {

    private Utilisateur serveur;
    private Produit cafe;
    private Produit coca;
    private Commande commande;

    @BeforeEach
    void preparer() throws Exception {
        serveur = new Utilisateur("Youssef", "youssef", "x", Role.SERVEUR);
        Categorie boissons = new Categorie("Boissons");
        cafe = produit(1L, "Café", "10.00", boissons);
        coca = produit(2L, "Coca", "12.00", boissons);
        coca.setSuiviStock(true);
        coca.setQuantiteStock(5);
        commande = new Commande(new TableRestaurant(1, 4), serveur);
    }

    private static Produit produit(Long id, String nom, String prix, Categorie c) throws Exception {
        Produit p = new Produit(nom, new BigDecimal(prix), c);
        Field f = Produit.class.getDeclaredField("id"); // l'id est normalement donné par la base
        f.setAccessible(true);
        f.set(p, id);
        return p;
    }

    private static Map<Produit, Integer> quantites(Object... paires) {
        Map<Produit, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < paires.length; i += 2) m.put((Produit) paires[i], (Integer) paires[i + 1]);
        return m;
    }

    @Test
    void creation_calculeLeTotal_etDecrementeLeStock() {
        List<MouvementStock> mvts = CommandeService.appliquerQuantites(commande, quantites(cafe, 2, coca, 3), serveur, false);

        assertEquals(new BigDecimal("56.00"), commande.getTotal());          // 2×10 + 3×12
        assertEquals(2, coca.getQuantiteStock());                            // 5 - 3
        assertEquals(1, mvts.size());                                        // seul le coca est suivi
        assertEquals(-3, mvts.get(0).getQuantite());
        assertTrue(commande.getModifications().isEmpty());                   // pas d'historique à la création
    }

    @Test
    void prixCopie_dansLaLigne() {
        CommandeService.appliquerQuantites(commande, quantites(cafe, 1), serveur, false);
        cafe.setPrix(new BigDecimal("15.00"));                               // l'admin augmente le prix
        assertEquals(new BigDecimal("10.00"), commande.getTotal());          // RG-06
    }

    @Test
    void modification_neTraceQueLesDifferences() {
        CommandeService.appliquerQuantites(commande, quantites(cafe, 2, coca, 1), serveur, false);
        commande.setStatut(StatutCommande.SERVIE);

        CommandeService.appliquerQuantites(commande, quantites(cafe, 1, coca, 3), serveur, true);

        assertEquals(2, commande.getVersion());
        List<String> bon = commande.modificationsDeVersion(2).stream().map(ModificationCommande::getDescription).toList();
        assertEquals(List.of("-1 Café", "+2 Coca"), bon);
        assertEquals(2, coca.getQuantiteStock());                            // 5 - 1 - 2
        assertEquals(StatutCommande.EN_PREPARATION, commande.getStatut());   // ajout ⇒ retour en cuisine
    }

    @Test
    void modification_quantiteZero_supprimeLaLigne() {
        CommandeService.appliquerQuantites(commande, quantites(cafe, 2, coca, 1), serveur, false);
        CommandeService.appliquerQuantites(commande, quantites(coca, 0), serveur, true);

        assertNull(commande.ligneDe(2L));
        assertEquals(5, coca.getQuantiteStock());                            // stock remis
    }

    @Test
    void stockInsuffisant_refuse_sansRienModifier() {
        MetierException e = assertThrows(MetierException.class,
                () -> CommandeService.appliquerQuantites(commande, quantites(cafe, 1, coca, 6), serveur, false));
        assertTrue(e.getMessage().contains("Stock insuffisant"));
        assertTrue(commande.getLignes().isEmpty());                          // validation AVANT modification
        assertEquals(5, coca.getQuantiteStock());
    }

    @Test
    void produitIndisponible_refuse() {
        cafe.setDisponible(false);
        assertThrows(MetierException.class,
                () -> CommandeService.appliquerQuantites(commande, quantites(cafe, 1), serveur, false));
    }

    @Test
    void modificationQuiViderait_laCommande_refusee() {
        CommandeService.appliquerQuantites(commande, quantites(cafe, 1), serveur, false);
        assertThrows(MetierException.class,
                () -> CommandeService.appliquerQuantites(commande, quantites(cafe, 0), serveur, true));
    }

    @Test
    void aucuneDifference_pasDeNouvelleVersion() {
        CommandeService.appliquerQuantites(commande, quantites(cafe, 1), serveur, false);
        CommandeService.appliquerQuantites(commande, quantites(cafe, 1), serveur, true);
        assertEquals(1, commande.getVersion());
    }
}
