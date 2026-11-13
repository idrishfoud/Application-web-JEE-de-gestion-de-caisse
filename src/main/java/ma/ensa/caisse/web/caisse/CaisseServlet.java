package ma.ensa.caisse.web.caisse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.CaisseService;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;

/** Accueil du caissier : état de la caisse, commandes à encaisser et calculatrice. */
@WebServlet("/caisse")
public class CaisseServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();
    private final CaisseService caisseService = new CaisseService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LocalDate jour = LocalDate.now();
        req.setAttribute("commandes", commandeService.ouvertes());
        req.setAttribute("caisseJour", caisseService.sessionDuJour(jour));
        req.setAttribute("bilan", caisseService.bilan(jour));
        vue(req, resp, "caisse/caisse");
    }
}
