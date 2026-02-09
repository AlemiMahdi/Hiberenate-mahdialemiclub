package com.mahdi.repository;

import com.mahdi.entity.Camera;
import com.mahdi.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class CameraRepositoryImpl implements CameraRepository {

    @Override
    public Camera findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Camera.class, id);
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta camera: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Camera> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Query<Camera> query = session.createQuery("FROM Camera", Camera.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta cameras: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Camera> findAvailable() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Query<Camera> query = session.createQuery(
                    "FROM Camera c WHERE c.isAvailable = true", Camera.class);
            return query.list();
        } catch (Exception e) {
            throw new RuntimeException("Kunde inte hämta tillgängliga cameras: " + e.getMessage(), e);
        }
    }

    @Override
    public Camera update(Camera camera) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            camera = (Camera) session.merge(camera);

            transaction.commit();
            return camera;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw new RuntimeException("Kunde inte uppdatera camera: " + e.getMessage(), e);
        }
    }
}