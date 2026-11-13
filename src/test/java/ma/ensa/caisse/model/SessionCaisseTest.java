package ma.ensa.caisse.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Cas d'utilisation « Ouvrir / Fermer la caisse ». */
class SessionCaisseTest {

    private final Utilisateur caissier = new Utilisateur("Nadia", "caissier", "x", Role.CAISSIER);

    @Test
    void ouverte_puisFermee() {
        SessionCaisse s = new SessionCaisse(LocalDate.now(), caissier, new BigDecimal("500"));
        assertTrue(s.isOuverte());
        s.fermer(caissier);
        assertFalse(s.isOuverte());
        assertSame(caissier, s.getFermeePar());
        assertNotNull(s.getDateFermeture());
    }

    @Test
    void especesAttendues_fondPlusVentesEspeces() {
        SessionCaisse s = new SessionCaisse(LocalDate.now(), caissier, new BigDecimal("500"));
        s.setTotalEspeces(new BigDecimal("1240.50"));
        s.setTotalCarte(new BigDecimal("300"));
        assertEquals(new BigDecimal("1740.50"), s.getEspecesAttendues());
        assertEquals(new BigDecimal("1540.50"), s.getTotalVentes());
    }
}
