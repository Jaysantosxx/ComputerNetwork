package org.chat.server.repositories;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.chat.model.Room;
import org.chat.model.User;

import java.util.List;

public class UserRepositoryImpl implements UserRepository {
    private final EntityManager em;

    public UserRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public void save(User user) {
        em.persist(user);
    }

    @Override
    public User findByEmail(String email) {
        try {
            return em.createQuery("FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public User findByUsername(String username) {
        try {
            return em.createQuery("FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public void update(User user) {
        em.merge(user);
    }

    public void delete(User user) {
        // Remove todas as dependências antes de deletar o usuário
        // 1. Deleta salas criadas pelo usuário (cascateia para UserRooms e Messages via @OnDelete)
        List<Room> roomsCreated = em.createQuery("SELECT r FROM Room r WHERE r.creator = :user", Room.class)
                .setParameter("user", user)
                .getResultList();
        for (Room room : roomsCreated) {
            em.remove(room);
        }

        // 2. Remove associações em UserRoom
        em.createQuery("DELETE FROM UserRoom ur WHERE ur.user = :user")
                .setParameter("user", user)
                .executeUpdate();

        // 3. Remove mensagens do usuário
        em.createQuery("DELETE FROM Message m WHERE m.user = :user")
                .setParameter("user", user)
                .executeUpdate();

        // 4. Remove o usuário
        User managedUser = em.contains(user) ? user : em.merge(user);
        em.remove(managedUser);
    }
}