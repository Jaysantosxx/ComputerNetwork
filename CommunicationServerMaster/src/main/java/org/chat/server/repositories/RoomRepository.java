package org.chat.server.repositories;
import java.util.List;
import org.chat.model.Room;
import org.chat.model.User;

public interface RoomRepository {
    void save(Room room);
    Room findByName(String name);
    List<Room> findAll();
    List<Room> findAllPublicRooms();
    void delete(Room room);
    Room findById(Long id);
    Room findPrivateRoomBetweenUsers(User user1, User user2);
}