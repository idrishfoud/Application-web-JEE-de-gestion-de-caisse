package ma.ensa.caisse.web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.ensa.caisse.util.DonneesInitiales;
import ma.ensa.caisse.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

/** Au démarrage de Tomcat : création des tables (Hibernate) puis données initiales. */
@WebListener
public class DemarrageListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        HibernateUtil.demarrer();
        Session session = HibernateUtil.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        try {
            new DonneesInitiales().remplirSiVide();
            tx.commit();
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        HibernateUtil.arreter();
    }
}
