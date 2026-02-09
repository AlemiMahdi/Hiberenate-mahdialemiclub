package com.mahdi.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import com.mahdi.entity.*;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();
            configuration.configure();

            configuration.addAnnotatedClass(Member.class);
            configuration.addAnnotatedClass(Rental.class);
            configuration.addAnnotatedClass(Camera.class);
            configuration.addAnnotatedClass(Drone.class);
            configuration.addAnnotatedClass(GoPro.class);

            return configuration.buildSessionFactory();

        } catch (Exception e) {
            System.err.println("Problem vid skapandet av SessionFactory");
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            sessionFactory = buildSessionFactory();
            System.out.println("SessionFactory skapad");
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }
}
