package ma.ensa.caisse.web.caisse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.ClotureService;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;
import java.time.LocalDate;

/** BF-20 + BF-26 : commandes à encaisser et calculatrice. */
@WebServlet("/caisse")
public class CaisseServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();
    private final ClotureService clotureService = new ClotureService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("commandes", commandeService.ouvertes());
        req.setAttribute("bilan", clotureService.bilan(LocalDate.now()));
        req.setAttribute("cloturee", clotureService.duJour(LocalDate.now()) != null);
        vue(req, resp, "caisse/caisse");
    }
}
