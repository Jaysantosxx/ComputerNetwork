package org.chat.server.repositories;
import jakarta.persistence.EntityManager;
import org.chat.model.Message;
import org.chat.model.Room;
import java.util.List;

public class MessageRepositoryImpl implements MessageRepository {
    private final EntityManager em;

    public MessageRepositoryImpl(EntityManager em) {
        this.em = em;
    }

    @Override
    public void save(Message message) {
        em.persist(message);
    }

    @Override
    public List<Message> findByRoom(Room room) {
        return em.createQuery("FROM Message m WHERE m.room = :room ORDER BY m.time ASC", Message.class)
                .setParameter("room", room)
                .getResultList();
    }

    @Override
    public void deleteByRoom(Room room) {
        em.createQuery("DELETE FROM Message m WHERE m.room = :room")
                .setParameter("room", room)
                .executeUpdate();
    }
}