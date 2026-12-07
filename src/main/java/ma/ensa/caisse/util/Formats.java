package ma.ensa.caisse.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formatage des dates pour l'affichage (JSTL ne gère pas java.time). */
public final class Formats {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

    private Formats() { }

    public static String date(LocalDate d) { return d == null ? "" : d.format(DATE); }
    public static String dateHeure(LocalDateTime d) { return d == null ? "" : d.format(DATE_HEURE); }
    public static String heure(LocalDateTime d) { return d == null ? "" : d.format(HEURE); }

    /** Montant à la française : 1 234,50 (pour les messages construits en Java). */
    public static String montant(java.math.BigDecimal m) {
        if (m == null) return "";
        java.text.DecimalFormat f = new java.text.DecimalFormat("#,##0.00",
                java.text.DecimalFormatSymbols.getInstance(java.util.Locale.FRANCE));
        return f.format(m).replace(' ', ' ').replace(' ', ' ');
    }
}
