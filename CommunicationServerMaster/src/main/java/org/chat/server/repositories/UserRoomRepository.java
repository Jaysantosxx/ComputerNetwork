package org.chat.server.repositories;
import org.chat.model.Room;
import org.chat.model.User;
import org.chat.model.UserRoom;

import java.util.List;

public interface UserRoomRepository {
    void save(UserRoom userRoom);
    boolean existsByUserAndRoom(User user, Room room);
    List<Room> findRoomsByUser(User user);
    void deleteByRoom(Room room);
    User findOtherUserInPrivateRoom(Room room, User currentUser);
}