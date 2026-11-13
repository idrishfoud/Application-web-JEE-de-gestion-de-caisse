package ma.ensa.caisse.web.serveur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-17 : commandes en cours du serveur connecté. */
@WebServlet("/serveur/mes-commandes")
public class MesCommandesServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("commandes", commandeService.ouvertesDuServeur(utilisateur(req)));
        vue(req, resp, "serveur/mes-commandes");
    }
}
