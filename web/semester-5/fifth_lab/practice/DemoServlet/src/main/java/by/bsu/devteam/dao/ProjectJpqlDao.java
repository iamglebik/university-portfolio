package by.bsu.devteam.dao;

import by.bsu.devteam.entity.Project;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ProjectJpqlDao {
    public List<Project> findByCustomer(int customerId) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createNamedQuery("Project.findByCustomer", Project.class)
                    .setParameter("customerId", customerId)
                    .getResultList();
        }
    }
}