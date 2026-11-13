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
}
