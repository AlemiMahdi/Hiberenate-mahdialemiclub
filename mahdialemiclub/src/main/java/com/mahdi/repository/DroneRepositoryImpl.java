package com.mahdi.repository;

import com.mahdi.entity.Drone;
import com.mahdi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class DroneRepositoryImpl implements DroneRepository {

    @Override
    public Drone findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Drone.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta drone: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Drone> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Drone> query = session.createQuery("FROM Drone", Drone.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta drones: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Drone> findAvailable() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Drone> query = session.createQuery(
                    "FROM Drone d WHERE d.isAvailable = true", Drone.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta tillgängliga drones: " + e.getMessage(), e);
        }
    }

    @Override
    public Drone update(Drone drone) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            drone = (Drone) session.merge(drone);
            transaction.commit();
            return drone;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Kunde inte uppdatera drone: " + e.getMessage(), e);
        }
    }
}