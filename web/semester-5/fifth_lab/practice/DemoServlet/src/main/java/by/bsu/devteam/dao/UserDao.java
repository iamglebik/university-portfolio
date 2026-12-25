package by.bsu.devteam.dao;

import by.bsu.devteam.entity.User;
import jakarta.persistence.EntityManager;

import java.util.Optional;

public class UserDao {

    public Optional<User> findByLogin(String login) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery("select u from User u where u.login = :l", User.class)
                    .setParameter("l", login)
                    .getResultStream()
                    .findFirst();
        }
    }

    public boolean existsByLogin(String login) {
        return findByLogin(login).isPresent();
    }

    public void save(User user) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
        }
    }
}