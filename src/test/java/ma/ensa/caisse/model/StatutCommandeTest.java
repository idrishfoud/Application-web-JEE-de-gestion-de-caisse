package ma.ensa.caisse.model;

import ma.ensa.caisse.web.AuthFilterAcces;
import org.junit.jupiter.api.Test;

import static ma.ensa.caisse.model.StatutCommande.*;
import static org.junit.jupiter.api.Assertions.*;

/** Vérifie que le code respecte le diagramme d'états (étape 4) et les règles d'accès. */
class StatutCommandeTest {

    @Test
    void cheminNormal() {
        assertTrue(SAISIE.peutPasserA(EN_PREPARATION));
        assertTrue(EN_PREPARATION.peutPasserA(PRETE));
        assertTrue(PRETE.peutPasserA(SERVIE));
        assertTrue(SERVIE.peutPasserA(PAYEE));
    }

    @Test
    void retourEnCuisineApresAjout() {
        assertTrue(SERVIE.peutPasserA(EN_PREPARATION));
        assertTrue(PRETE.peutPasserA(EN_PREPARATION));
    }

    @Test
    void etatsFinaux() {
        for (StatutCommande s : values()) {
            assertFalse(PAYEE.peutPasserA(s));
            assertFalse(ANNULEE.peutPasserA(s));
        }
        assertFalse(PAYEE.estOuverte());
        assertTrue(SERVIE.estOuverte());
    }

    @Test
    void sautsInterdits() {
        assertFalse(SAISIE.peutPasserA(SERVIE));
        assertFalse(SERVIE.peutPasserA(SERVIE));
    }

    @Test
    void controleDAccesParRole() {
        assertTrue(AuthFilterAcces.autorise("/admin/produits", Role.ADMIN));
        assertFalse(AuthFilterAcces.autorise("/admin/produits", Role.CAISSIER));
        assertFalse(AuthFilterAcces.autorise("/caisse", Role.SERVEUR));
        assertFalse(AuthFilterAcces.autorise("/serveur/tables", Role.CAISSIER));
        assertTrue(AuthFilterAcces.autorise("/commandes", Role.SERVEUR));
        assertTrue(AuthFilterAcces.autorise("/admin/tables", Role.SERVEUR));   // Serveur → Gérer les tables
        assertFalse(AuthFilterAcces.autorise("/admin/tables", Role.CAISSIER));
        assertFalse(AuthFilterAcces.autorise("/admin/categories", Role.SERVEUR));
        assertTrue(AuthFilterAcces.autorise("/menu", Role.CAISSIER));          // Consulter le menu
    }
}
