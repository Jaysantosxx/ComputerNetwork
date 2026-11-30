package org.chat.server.managers;

import lombok.Getter;
import jakarta.persistence.EntityManager;
import org.chat.model.Message;
import org.chat.model.Room;
import org.chat.model.User;
import org.chat.model.UserRoom;
import org.chat.server.repositories.MessageRepository;
import org.chat.server.repositories.MessageRepositoryImpl;
import org.chat.server.repositories.RoomRepository;
import org.chat.server.repositories.RoomRepositoryImpl;
import org.chat.server.repositories.UserRoomRepository;
import org.chat.server.repositories.UserRoomRepositoryImpl;
import java.util.List;
import java.util.stream.Collectors;

public class RoomManager {
    private final RoomRepository roomRepository;
    private final UserRoomRepository userRoomRepository;
    private final MessageRepository messageRepository;
    @Getter
    private final EntityManager em;

    public RoomManager(EntityManager em) {
        this.em = em;
        this.roomRepository = new RoomRepositoryImpl(em);
        this.userRoomRepository = new UserRoomRepositoryImpl(em);
        this.messageRepository = new MessageRepositoryImpl(em);
    }

    public Room createRoom(String name, boolean isPrivate, User creator) {
        Room existingRoom = roomRepository.findByName(name);
        if (existingRoom != null) {
            throw new IllegalArgumentException("Sala já existe.");
        }

        Room room = new Room();
        room.setName(name);
        room.setPrivateRoom(isPrivate);
        room.setCreator(creator);
        roomRepository.save(room);

        em.flush();
        joinRoom(creator, room);

        return room;
    }

    public Room createPrivateRoom(User creator, User otherUser) {
        Room room = new Room();
        room.setName(null);
        room.setPrivateRoom(true);
        room.setCreator(creator);
        roomRepository.save(room);

        joinRoom(creator, room);
        joinRoom(otherUser, room);

        return room;
    }

    public void joinRoom(User user, Room room) {
        UserRoom userRoom = new UserRoom();
        userRoom.setUser(user);
        userRoom.setRoom(room);
        userRoomRepository.save(userRoom);
    }

    public void deleteRoom(Room room) {
        roomRepository.delete(room);
    }

    public Room findRoomByName(String name) {
        return roomRepository.findByName(name);
    }

    public boolean isUserInRoom(User user, Room room) {
        return userRoomRepository.existsByUserAndRoom(user, room);
    }

    public List<Room> getPublicRooms() {
        return roomRepository.findAllPublicRooms();
    }

    public List<Room> getUserRooms(User user) {
        return userRoomRepository.findRoomsByUser(user);
    }

    public void saveMessage(Message message) {
        messageRepository.save(message);
    }

    public Room findRoomById(String id) {
        return roomRepository.findById(Long.valueOf(id));
    }

    public Room findPrivateRoomBetweenUsers(User user1, User user2) {
        return roomRepository.findPrivateRoomBetweenUsers(user1, user2);
    }

    public List<Message> getRoomMessages(Room room) {
        return messageRepository.findByRoom(room);
    }

    public List<String> getPrivateRoomsWithOtherUserNames(User user) {
        List<Room> privateRooms = userRoomRepository.findRoomsByUser(user).stream()
                .filter(Room::isPrivateRoom)
                .toList();

        return privateRooms.stream()
                .map(room -> {
                    User otherUser = userRoomRepository.findOtherUserInPrivateRoom(room, user);
                    return otherUser != null ? otherUser.getUsername() : "Unknown";
                })
                .collect(Collectors.toList());
    }
}