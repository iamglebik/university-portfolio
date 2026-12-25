package by.bsu.devteam.dao;

import by.bsu.devteam.entity.Developer;
import by.bsu.devteam.exception.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import java.util.List;

public class DeveloperJpqlDao {
    public List<Developer> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createNamedQuery("Developer.findAll", Developer.class).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении списка разработчиков (JPQL)", e);
        }
    }

    public List<Developer> findByProject(int projectId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createNamedQuery("Developer.findByProject", Developer.class)
                    .setParameter("projectId", projectId)
                    .getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении разработчиков проекта (JPQL)", e);
        }
    }
}