package ma.ensa.caisse.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Compare une période à la précédente (jour / semaine / mois) : BF-37. */
public class Comparaison {

    private final String periode;
    private final BigDecimal actuel;
    private final BigDecimal precedent;
    private final long commandesActuel;
    private final long commandesPrecedent;

    public Comparaison(String periode, BigDecimal actuel, BigDecimal precedent,
                       long commandesActuel, long commandesPrecedent) {
        this.periode = periode;
        this.actuel = actuel;
        this.precedent = precedent;
        this.commandesActuel = commandesActuel;
        this.commandesPrecedent = commandesPrecedent;
    }

    /** Variation en %, ou null si la période précédente vaut 0 (division impossible). */
    public static BigDecimal variation(BigDecimal actuel, BigDecimal precedent) {
        if (precedent == null || precedent.signum() == 0) return null;
        return actuel.subtract(precedent)
                .multiply(BigDecimal.valueOf(100))
                .divide(precedent, 1, RoundingMode.HALF_UP);
    }

    public BigDecimal getVariation() { return variation(actuel, precedent); }

    public BigDecimal getPanierMoyen() {
        return commandesActuel == 0 ? BigDecimal.ZERO
                : actuel.divide(BigDecimal.valueOf(commandesActuel), 2, RoundingMode.HALF_UP);
    }

    public String getPeriode() { return periode; }
    public BigDecimal getActuel() { return actuel; }
    public BigDecimal getPrecedent() { return precedent; }
    public long getCommandesActuel() { return commandesActuel; }
    public long getCommandesPrecedent() { return commandesPrecedent; }
}
