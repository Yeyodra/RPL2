package appcontext;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * APPCONTEXT - konfigurasi Hibernate.
 * Membuat SessionFactory sekali (singleton) dari hibernate.cfg.xml.
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = build();

    private HibernateUtil() {
    }

    private static SessionFactory build() {
        try {
            return new Configuration().configure().buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("Gagal membuat SessionFactory: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }
}
