package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.dao.CommandeDao;
import ma.ensa.caisse.model.StatutCommande;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** BF-36 : historique des commandes, filtré par période et statut. */
@WebServlet("/admin/historique")
public class HistoriqueServlet extends BaseServlet {

    private final CommandeDao commandeDao = new CommandeDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate du = date(req.getParameter("du"), LocalDate.now());
        LocalDate au = date(req.getParameter("au"), du);
        if (au.isBefore(du)) au = du;
        StatutCommande statut = null;
        String s = req.getParameter("statut");
        if (s != null && !s.isBlank()) {
            try { statut = StatutCommande.valueOf(s); } catch (IllegalArgumentException ignore) { }
        }
        req.setAttribute("du", du);
        req.setAttribute("au", au);
        req.setAttribute("statut", statut);
        req.setAttribute("statuts", StatutCommande.values());
        req.setAttribute("commandes", commandeDao.entre(du.atStartOfDay(), au.plusDays(1).atStartOfDay(), statut));
        vue(req, resp, "admin/historique");
    }

    private static LocalDate date(String v, LocalDate defaut) {
        try {
            return v == null || v.isBlank() ? defaut : LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            return defaut;
        }
    }
}
