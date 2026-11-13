package ma.ensa.caisse.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.service.AdministrationService;
import ma.ensa.caisse.util.MetierException;
import ma.ensa.caisse.web.BaseServlet;

import java.io.IOException;

/** BF-32 : CRUD des tables du restaurant. */
@WebServlet("/admin/tables")
public class TableAdminServlet extends BaseServlet {

    private final AdministrationService admin = new AdministrationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("tables", admin.tables());
        req.setAttribute("edition", admin.table(lireLong(req, "edit")));
        vue(req, resp, "admin/tables");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            if ("supprimer".equals(req.getParameter("action"))) {
                admin.supprimerTable(lireLong(req, "id"));
                succes(req, "Table supprimée.");
            } else {
                admin.enregistrerTable(lireLong(req, "id"), lireInt(req, "numero", 0),
                        lireInt(req, "capacite", 0), lireBooleen(req, "active"));
                succes(req, "Table enregistrée.");
            }
        } catch (MetierException e) {
            erreur(req, e);
        }
        rediriger(req, resp, "/admin/tables");
    }
}
