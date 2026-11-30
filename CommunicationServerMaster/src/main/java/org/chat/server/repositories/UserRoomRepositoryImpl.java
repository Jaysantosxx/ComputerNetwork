package org.chat.server.repositories;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.chat.model.Room;
import org.chat.model.User;
import org.chat.model.UserRoom;

import java.util.List;

public class UserRoomRepositoryImpl implements UserRoomRepository {
    private final EntityManager em;

    public UserRoomRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public void save(UserRoom userRoom) {
        em.persist(userRoom);
    }

    @Override
    public List<Room> findRoomsByUser(User user) {
        return em.createQuery("SELECT ur.room FROM UserRoom ur WHERE ur.user = :user", Room.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    public boolean existsByUserAndRoom(User user, Room room) {
        try {
            em.createQuery("FROM UserRoom ur WHERE ur.user = :user AND ur.room = :room", UserRoom.class)
                    .setParameter("user", user)
                    .setParameter("room", room)
                    .getSingleResult();
            return true;
        } catch (NoResultException e) {
            return false;
        }
    }

    @Override
    public void deleteByRoom(Room room) {
        try {
            em.getTransaction().begin();
            em.createQuery("DELETE FROM UserRoom ur WHERE ur.room = :room")
                    .setParameter("room", room)
                    .executeUpdate();
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }
    @Override
    public User findOtherUserInPrivateRoom(Room room, User currentUser) {
        try {
            return em.createQuery(
                            "SELECT ur.user FROM UserRoom ur WHERE ur.room = :room AND ur.user != :currentUser", User.class)
                    .setParameter("room", room)
                    .setParameter("currentUser", currentUser)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
