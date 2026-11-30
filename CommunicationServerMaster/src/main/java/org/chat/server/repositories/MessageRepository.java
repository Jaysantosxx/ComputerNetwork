package org.chat.server.repositories;
import org.chat.model.Message;
import org.chat.model.Room;
import java.util.List;

public interface MessageRepository {
    void save(Message message);
    List<Message> findByRoom(Room room);
    void deleteByRoom(Room room);
}