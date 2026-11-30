package org.chat.server.repositories;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.chat.model.Room;
import org.chat.model.User;

import java.util.List;

public class RoomRepositoryImpl implements RoomRepository {
    private final EntityManager em;

    public RoomRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public void save(Room room) {
        em.persist(room);
    }

    @Override
    public Room findByName(String name) {
        try {
            return em.createQuery("FROM Room r WHERE r.name = :name", Room.class)
                    .setParameter("name", name)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    @Override
    public List<Room> findAllPublicRooms() {
        return em.createQuery("FROM Room r WHERE r.privateRoom = false", Room.class)
                .getResultList();
    }

    @Override
    public List<Room> findAll() {
        return em.createQuery("FROM Room", Room.class).getResultList();
    }

    @Override
    public void delete(Room room) {
        Room managedRoom = em.contains(room) ? room : em.merge(room);
        em.remove(managedRoom);
    }

    @Override
    public Room findById(Long id) {
        return em.find(Room.class, id);
    }

    @Override
    public Room findPrivateRoomBetweenUsers(User user1, User user2) {
        try {
            return em.createQuery(
                            "SELECT r FROM Room r " +
                                    "WHERE r.privateRoom = true " +
                                    "AND EXISTS (SELECT ur1 FROM UserRoom ur1 WHERE ur1.room = r AND ur1.user = :user1) " +
                                    "AND EXISTS (SELECT ur2 FROM UserRoom ur2 WHERE ur2.room = r AND ur2.user = :user2) " +
                                    "AND (SELECT COUNT(ur) FROM UserRoom ur WHERE ur.room = r) = 2",
                            Room.class
                    )
                    .setParameter("user1", user1)
                    .setParameter("user2", user2)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}

