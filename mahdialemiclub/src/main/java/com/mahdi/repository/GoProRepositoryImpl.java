package com.mahdi.repository;

import com.mahdi.entity.GoPro;
import com.mahdi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class GoProRepositoryImpl implements GoProRepository {

    @Override
    public GoPro findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(GoPro.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta GoPro: " + e.getMessage(), e);
        }
    }

    @Override
    public List<GoPro> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<GoPro> query = session.createQuery("FROM GoPro", GoPro.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta GoPros: " + e.getMessage(), e);
        }
    }

    @Override
    public List<GoPro> findAvailable() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<GoPro> query = session.createQuery(
                    "FROM GoPro g WHERE g.isAvailable = true", GoPro.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta tillgängliga GoPros: " + e.getMessage(), e);
        }
    }

    @Override
    public GoPro update(GoPro goPro) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            goPro = (GoPro) session.merge(goPro);
            transaction.commit();
            return goPro;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Kunde inte uppdatera GoPro: " + e.getMessage(), e);
        }
    }
}