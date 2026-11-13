package ma.ensa.caisse.web;

import jakarta.servlet.*;
import ma.ensa.caisse.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.IOException;

/**
 * Patron « session par requête » : une transaction Hibernate entoure TOUTE la requête
 * (servlet + JSP). Avantages :
 *  - les DAO n'ont pas à gérer begin/commit ;
 *  - les relations LAZY restent accessibles dans les JSP ;
 *  - en cas d'erreur, tout est annulé (rollback) : aucune donnée à moitié enregistrée (BNF-05).
 */
public class TransactionFilter implements Filter {

    /** Attribut posé par une servlet pour demander l'annulation de la transaction. */
    public static final String ROLLBACK = "transaction.rollback";

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            chain.doFilter(req, resp);
            if (tx.isActive()) {
                if (Boolean.TRUE.equals(req.getAttribute(ROLLBACK))) tx.rollback();
                else tx.commit();
            }
        } catch (RuntimeException | IOException | ServletException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        }
    }
}
