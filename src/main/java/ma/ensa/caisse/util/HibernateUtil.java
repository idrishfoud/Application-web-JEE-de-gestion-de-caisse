package ma.ensa.caisse.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Fabrique unique de sessions Hibernate (coûteuse à créer : une seule par application).
 * Créée au démarrage par {@link ma.ensa.caisse.web.DemarrageListener}.
 */
public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() { }

    public static synchronized void demarrer() {
        if (sessionFactory != null) return;
        Configuration cfg = new Configuration().configure(); // lit hibernate.cfg.xml
        surcharger(cfg, "DB_URL", "hibernate.connection.url");
        surcharger(cfg, "DB_USER", "hibernate.connection.username");
        surcharger(cfg, "DB_PASSWORD", "hibernate.connection.password");
        sessionFactory = cfg.buildSessionFactory();
    }

    /** Variable d'environnement ou propriété système (-DDB_URL=...) prioritaire sur le fichier. */
    private static void surcharger(Configuration cfg, String variable, String propriete) {
        String valeur = System.getProperty(variable, System.getenv(variable));
        if (valeur != null && !valeur.isBlank()) {
            cfg.setProperty(propriete, valeur);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) demarrer();
        return sessionFactory;
    }

    public static synchronized void arreter() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
