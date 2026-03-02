package se.example.fulkopingslibrary.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration().configure();

            String dbHost = System.getenv("DB_HOST");
            if (dbHost != null && !dbHost.isEmpty()) {
                String url = "jdbc:mysql://" + dbHost + ":3306/bibliotek?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                configuration.setProperty("hibernate.connection.url", url);
            }

            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}