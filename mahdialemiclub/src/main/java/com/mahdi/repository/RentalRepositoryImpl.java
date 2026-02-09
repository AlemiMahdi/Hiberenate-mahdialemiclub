package com.mahdi.repository;

import com.mahdi.entity.Rental;
import com.mahdi.entity.RentalType;
import com.mahdi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class RentalRepositoryImpl implements RentalRepository {

    @Override
    public Rental save(Rental rental) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(rental);
            transaction.commit();
            return rental;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw new RuntimeException("Kunde inte spara rental: " + e.getMessage(), e);
        }
    }

    @Override
    public Rental findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Rental.class, id);
        }
    }

    @Override
    public List<Rental> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Rental", Rental.class).list();
        }
    }

    @Override
    public List<Rental> findActiveRentals() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Rental> query = session.createQuery(
                    "FROM Rental r WHERE r.actualReturnDate IS NULL", Rental.class);
            return query.list();
        }
    }

    @Override
    public List<Rental> findCompletedRentals() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Rental> query = session.createQuery(
                    "FROM Rental r WHERE r.actualReturnDate IS NOT NULL", Rental.class);
            return query.list();
        }
    }

    @Override
    public List<Rental> findByMemberId(Long memberId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Rental> query = session.createQuery(
                    "FROM Rental r WHERE r.member.id = :memberId", Rental.class);
            query.setParameter("memberId", memberId);
            return query.list();
        }
    }

    @Override
    public boolean isItemCurrentlyRented(RentalType type, Long objectId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(r) FROM Rental r WHERE r.rentalType = :type " +
                            "AND r.rentalObjectId = :objectId AND r.actualReturnDate IS NULL",
                    Long.class);
            query.setParameter("type", type);
            query.setParameter("objectId", objectId);
            Long count = query.uniqueResult();
            return count != null && count > 0;

        }
    }

    @Override
    public Rental update(Rental rental) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            rental = (Rental) session.merge(rental);
            transaction.commit();
            return rental;
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw new RuntimeException("Kunde inte uppdatera rental: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(Long id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Rental rental = session.get(Rental.class, id);
            if (rental != null) {
                session.remove(rental);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null)
                transaction.rollback();
            throw new RuntimeException("Kunde inte ta bort rental: " + e.getMessage(), e);
        }
    }
}