package by.bsu.devteam.dao;

import by.bsu.devteam.entity.Project;
import by.bsu.devteam.exception.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

public class ProjectDao {

    public List<Project> findByCustomer(int customerId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Project> cq = cb.createQuery(Project.class);
            Root<Project> root = cq.from(Project.class);
            cq.select(root).where(cb.equal(root.get("customer").get("id"), customerId));
            return em.createQuery(cq).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении проектов заказчика", e);
        }
    }

    public List<Project> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Project> cq = cb.createQuery(Project.class);
            Root<Project> root = cq.from(Project.class);
            cq.select(root);
            return em.createQuery(cq).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении списка проектов", e);
        }
    }
}