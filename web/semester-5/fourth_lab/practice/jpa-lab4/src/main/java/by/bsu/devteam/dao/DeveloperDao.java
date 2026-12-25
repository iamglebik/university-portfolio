package by.bsu.devteam.dao;

import by.bsu.devteam.entity.Assignment;
import by.bsu.devteam.entity.Developer;
import by.bsu.devteam.exception.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import java.util.List;

public class DeveloperDao {

    public List<Developer> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Developer> cq = cb.createQuery(Developer.class);
            Root<Developer> root = cq.from(Developer.class);
            cq.select(root).orderBy(cb.asc(root.get("id")));
            return em.createQuery(cq).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении списка разработчиков", e);
        }
    }

    public List<Developer> findByProject(int projectId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Developer> cq = cb.createQuery(Developer.class);
            Root<Developer> root = cq.from(Developer.class);
            Join<Developer, Assignment> assignments = root.join("assignments");
            cq.select(root).where(cb.equal(assignments.get("project").get("id"), projectId));
            return em.createQuery(cq).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении разработчиков проекта", e);
        }
    }

    public Developer findById(int id) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.find(Developer.class, id);
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при поиске разработчика", e);
        }
    }
}