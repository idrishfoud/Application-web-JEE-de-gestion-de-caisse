package ma.ensa.caisse.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensa.caisse.dao.CategorieDao;

import java.io.IOException;

/** Cas d'utilisation « Consulter le menu » (Serveur, Caissier) : lecture seule. */
@WebServlet("/menu")
public class MenuServlet extends BaseServlet {

    private final CategorieDao categorieDao = new CategorieDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", categorieDao.toutesTriees());
        vue(req, resp, "commun/menu");
    }
}
