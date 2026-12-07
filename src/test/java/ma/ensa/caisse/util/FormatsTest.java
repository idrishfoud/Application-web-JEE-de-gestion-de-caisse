package ma.ensa.caisse.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatsTest {

    @Test
    void montantALaFrancaise() {
        assertEquals("15,00", Formats.montant(new BigDecimal("15")));
        assertEquals("1 234,50", Formats.montant(new BigDecimal("1234.5")));
        assertEquals("", Formats.montant(null));
    }
}
