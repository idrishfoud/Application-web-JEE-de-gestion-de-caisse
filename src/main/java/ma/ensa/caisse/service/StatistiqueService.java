package ma.ensa.caisse.service;

import ma.ensa.caisse.dao.StatistiqueDao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.ToLongFunction;

/** Analyses de l'espace admin (BF-37 à BF-39). */
public class StatistiqueService {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM");

    private final StatistiqueDao dao = new StatistiqueDao();

    /** Aujourd'hui / hier, cette semaine / la précédente, ce mois / le précédent. */
    public List<Comparaison> comparaisons(LocalDate aujourdhui) {
        LocalDate lundi = aujourdhui.with(DayOfWeek.MONDAY);
        LocalDate premierDuMois = aujourdhui.withDayOfMonth(1);
        return List.of(
                comparer("Jour", aujourdhui, aujourdhui.plusDays(1), aujourdhui.minusDays(1), aujourdhui),
                comparer("Semaine", lundi, lundi.plusWeeks(1), lundi.minusWeeks(1), lundi),
                comparer("Mois", premierDuMois, premierDuMois.plusMonths(1), premierDuMois.minusMonths(1), premierDuMois));
    }

    private Comparaison comparer(String nom, LocalDate debut, LocalDate fin, LocalDate debutPrec, LocalDate finPrec) {
        return new Comparaison(nom,
                chiffreAffaires(debut, fin), chiffreAffaires(debutPrec, finPrec),
                dao.commandesPayees(debut.atStartOfDay(), fin.atStartOfDay()),
                dao.commandesPayees(debutPrec.atStartOfDay(), finPrec.atStartOfDay()));
    }

    private BigDecimal chiffreAffaires(LocalDate debut, LocalDate fin) {
        return dao.paiements(debut.atStartOfDay(), fin.atStartOfDay()).stream()
                .map(r -> (BigDecimal) r[1])
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Chiffre d'affaires jour par jour sur les {@code jours} derniers jours (jours sans vente inclus). */
    public List<LigneStat> evolutionParJour(LocalDate aujourdhui, int jours) {
        LocalDate debut = aujourdhui.minusDays(jours - 1L);
        Map<LocalDate, BigDecimal> parJour = new TreeMap<>();
        for (LocalDate d = debut; !d.isAfter(aujourdhui); d = d.plusDays(1)) parJour.put(d, BigDecimal.ZERO);
        for (Object[] r : dao.paiements(debut.atStartOfDay(), aujourdhui.plusDays(1).atStartOfDay())) {
            LocalDate d = ((LocalDateTime) r[0]).toLocalDate();
            parJour.merge(d, (BigDecimal) r[1], BigDecimal::add);
        }
        List<LigneStat> resultat = new ArrayList<>();
        parJour.forEach((d, montant) -> resultat.add(new LigneStat(d.format(JOUR), 0, montant)));
        return barresSurMontant(resultat);
    }

    public List<LigneStat> topProduits(LocalDate debut, LocalDate fin) {
        return barres(dao.topProduits(debut.atStartOfDay(), fin.atStartOfDay(), 10), LigneStat::getQuantite);
    }

    public List<LigneStat> parCategorie(LocalDate debut, LocalDate fin) {
        return barresSurMontant(dao.parCategorie(debut.atStartOfDay(), fin.atStartOfDay()));
    }

    public List<LigneStat> pourboiresParServeur(LocalDate debut, LocalDate fin) {
        return barresSurMontant(dao.pourboiresParServeur(debut.atStartOfDay(), fin.atStartOfDay()));
    }

    public List<LigneStat> modificationsParAuteur(LocalDate debut, LocalDate fin) {
        return dao.modificationsParAuteur(debut.atStartOfDay(), fin.atStartOfDay());
    }

    public List<LigneStat> annulationsParServeur(LocalDate debut, LocalDate fin) {
        return dao.annulationsParServeur(debut.atStartOfDay(), fin.atStartOfDay());
    }

    // ---- largeur des barres du graphique (en % de la valeur maximale)

    private static List<LigneStat> barresSurMontant(List<LigneStat> lignes) {
        BigDecimal max = lignes.stream().map(LigneStat::getMontant).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        if (max.signum() > 0) {
            for (LigneStat l : lignes) {
                l.setPourcentage(l.getMontant().multiply(BigDecimal.valueOf(100))
                        .divide(max, 0, RoundingMode.HALF_UP).intValue());
            }
        }
        return lignes;
    }

    private static List<LigneStat> barres(List<LigneStat> lignes, ToLongFunction<LigneStat> valeur) {
        long max = lignes.stream().mapToLong(valeur).max().orElse(0);
        if (max > 0) lignes.forEach(l -> l.setPourcentage((int) (valeur.applyAsLong(l) * 100 / max)));
        return lignes;
    }
}
