package ma.ensa.caisse.web.serveur;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.CommandeService;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-10 : plan des tables (libres / occupées). */
@WebServlet("/serveur/tables")
public class TablesServlet extends BaseServlet {

    private final CommandeService commandeService = new CommandeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("plan", commandeService.planDesTables());
        vue(req, resp, "serveur/tables");
    }
}
