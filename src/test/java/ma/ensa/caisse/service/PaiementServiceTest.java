package ma.ensa.caisse.service;

import ma.ensa.caisse.model.ModePaiement;
import ma.ensa.caisse.model.Paiement;
import ma.ensa.caisse.util.MetierException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du calcul du rendu de monnaie et des contrôles de paiement (RG-08, RG-09). */
class PaiementServiceTest {

    private static BigDecimal dh(String v) { return new BigDecimal(v); }

    @Test
    void especes_renduCorrect_pourboireExclu() {
        // commande de 90, le client donne 100 dont 10 de pourboire : rendu 0
        Paiement p = PaiementService.construire(dh("90"), null, ModePaiement.ESPECES, dh("90"), dh("100"), dh("10"));
        assertEquals(0, p.getRenduMonnaie().compareTo(BigDecimal.ZERO));
        assertEquals(dh("90"), p.getMontant());
    }

    @Test
    void especes_avecRendu() {
        Paiement p = PaiementService.construire(dh("56"), null, ModePaiement.ESPECES, dh("56"), dh("100"), null);
        assertEquals(dh("44"), p.getRenduMonnaie());
    }

    @Test
    void additionPartagee_montantPartiel_accepte() {
        Paiement p = PaiementService.construire(dh("56"), null, ModePaiement.CARTE, dh("28"), null, null);
        assertEquals(dh("28"), p.getMontant());
        assertEquals(BigDecimal.ZERO, p.getRenduMonnaie());
    }

    @Test
    void montantSuperieurAuReste_refuse() {
        assertThrows(MetierException.class,
                () -> PaiementService.construire(dh("20"), null, ModePaiement.CARTE, dh("25"), null, null));
    }

    @Test
    void recuInsuffisant_refuse() {
        assertThrows(MetierException.class,
                () -> PaiementService.construire(dh("50"), null, ModePaiement.ESPECES, dh("50"), dh("40"), null));
    }

    @Test
    void montantNul_refuse() {
        assertThrows(MetierException.class,
                () -> PaiementService.construire(dh("50"), null, ModePaiement.ESPECES, dh("0"), null, null));
    }

    @Test
    void pourboireNegatif_refuse() {
        assertThrows(MetierException.class,
                () -> PaiementService.construire(dh("50"), null, ModePaiement.CARTE, dh("50"), null, dh("-5")));
    }

    @Test
    void variation_enPourcentage() {
        assertEquals(dh("25.0"), Comparaison.variation(dh("125"), dh("100")));
        assertEquals(dh("-50.0"), Comparaison.variation(dh("50"), dh("100")));
        assertNull(Comparaison.variation(dh("50"), BigDecimal.ZERO));
    }
}
