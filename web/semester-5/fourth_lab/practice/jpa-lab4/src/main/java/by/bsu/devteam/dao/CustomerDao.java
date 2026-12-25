package by.bsu.devteam.dao;

import by.bsu.devteam.entity.Customer;
import by.bsu.devteam.exception.DaoException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

public class CustomerDao {

    public List<Customer> findAll() {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Customer> cq = cb.createQuery(Customer.class);
            Root<Customer> root = cq.from(Customer.class);
            cq.select(root).orderBy(cb.asc(root.get("id")));
            return em.createQuery(cq).getResultList();
        } catch (PersistenceException e) {
            throw new DaoException("Ошибка при получении списка заказчиков", e);
        }
    }
}