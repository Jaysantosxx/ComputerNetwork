package org.chat.server.handler;

import org.chat.model.Message;
import org.chat.model.Room;
import org.chat.model.User;
import org.chat.server.ChatServer;
import org.chat.server.ClientHandler;
import org.chat.server.managers.RoomManager;
import org.chat.server.managers.UserManager;
import org.chat.server.util.ResponseHelper;
import org.chat.server.util.ValidationHelper;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class RoomCommandHandler {
    private static final DateTimeFormatter MESSAGE_FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private final ClientHandler clientHandler;
    private final RoomManager roomManager;
    private final UserManager userManager;

    public RoomCommandHandler(ClientHandler clientHandler, RoomManager roomManager, UserManager userManager) {
        this.clientHandler = clientHandler;
        this.roomManager = roomManager;
        this.userManager = userManager;
    }

    public void handleCreateRoom(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 2)) {
            clientHandler.sendError("Uso: CREATE_ROOM <nome> (pública) ou CREATE_ROOM @<username> (privada)");
            return;
        }

        String param = parts[1];
        try {
            if (param.startsWith("@")) {
                handleCreatePrivateRoom(param.substring(1));
            } else {
                handleCreatePublicRoom(param);
            }
        } catch (Exception e) {
            clientHandler.sendError("Erro: " + e.getMessage());
        }
    }

    private void handleCreatePrivateRoom(String username) {
        User otherUser = ValidationHelper.validateUserExists(clientHandler, userManager, username);
        if (otherUser == null) return;

        Room room = roomManager.createPrivateRoom(clientHandler.getCurrentUser(), otherUser);
        clientHandler.sendMessage("Sala privada com " + username + " criada!");
    }

    private void handleCreatePublicRoom(String roomName) {
        Room room = roomManager.createRoom(roomName, false, clientHandler.getCurrentUser());
        clientHandler.sendMessage("Sala pública " + roomName + " criada!");
    }

    public void handleJoinPrivateRoom(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 2)) {
            clientHandler.sendError("Uso: JOIN_PRIVATE_ROOM @<username>");
            return;
        };

        String username = parts[1].startsWith("@") ?
                parts[1].substring(1) : parts[1];

        User otherUser = ValidationHelper.validateUserExists(clientHandler, userManager, username);
        if (otherUser == null){
            clientHandler.sendError("Usuário " + username + " não encontrado");
            return;
        }

        Room room = roomManager.findPrivateRoomBetweenUsers(
                clientHandler.getCurrentUser(),
                otherUser
        );

        if (room == null) {
            clientHandler.sendError("Nenhuma sala privada com " + username);
            return;
        }

        updateClientRoom(room.getId().toString());
        clientHandler.sendMessage("Entrou na sala privada com " + username);
        loadRoomHistory(room);
    }

    public void handleJoinRoom(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 2)) {
            clientHandler.sendError("JOIN_ROOM <nome>");
            return;
        }

        Room room = roomManager.findRoomByName(parts[1]);
        if (room == null) {
            clientHandler.sendError("Sala não encontrada");
            return;
        }

        if (!roomManager.isUserInRoom(clientHandler.getCurrentUser(), room)) {
            roomManager.joinRoom(clientHandler.getCurrentUser(), room);
        }

        updateClientRoom(room.getId().toString());
        clientHandler.sendMessage("Entrou na sala: " + room.getName());
        loadRoomHistory(room);
    }

    public void handleDeleteRoom(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 2)) {
            clientHandler.sendError("Uso: DELETE_ROOM <nome> (pública) ou DELETE_ROOM @<username> (privada)");
            return;
        }

        String target = parts[1];
        User currentUser = clientHandler.getCurrentUser();
        Room room;

        if (target.startsWith("@")) {
            String username = target.substring(1);
            User otherUser = userManager.getUserByName(username);
            if (otherUser == null) {
                clientHandler.sendError("Usuário " + username + " não encontrado");
                return;
            }

            room = roomManager.findPrivateRoomBetweenUsers(currentUser, otherUser);
            if (room == null) {
                clientHandler.sendError("Nenhuma sala privada com " + username);
                return;
            }

            if (!roomManager.isUserInRoom(currentUser, room)) {
                clientHandler.sendError("Você não está nesta sala privada");
                return;
            }

            roomManager.deleteRoom(room);
            ChatServer.removeRoom(room.getId().toString());
            clientHandler.sendMessage("Sala privada com " + username + " excluída com sucesso");
        } else {
            room = roomManager.findRoomByName(target);
            if (room == null) {
                clientHandler.sendError("Sala " + target + " não encontrada");
                return;
            }

            if (room.isPrivateRoom()) {
                clientHandler.sendError("Use DELETE_ROOM @<username> para salas privadas");
                return;
            }

            if (!room.getCreator().equals(currentUser)) {
                clientHandler.sendError("Apenas o criador pode excluir uma sala pública");
                return;
            }

            roomManager.deleteRoom(room);
            ChatServer.removeRoom(room.getName());
            clientHandler.sendMessage("Sala pública " + target + " excluída com sucesso");
        }

        if (clientHandler.getCurrentRoom() != null && clientHandler.getCurrentRoom().equals(room.getId().toString())) {
            clientHandler.setCurrentRoom(null);
        }
    }

    private void updateClientRoom(String roomId) {
        Room room = roomManager.findRoomById(roomId);
        if (clientHandler.getCurrentRoom() != null) {
            ChatServer.removeFromRoom(clientHandler.getCurrentRoom(), clientHandler);
        }
        ChatServer.addToRoom(room.getId().toString(), clientHandler);
        clientHandler.setCurrentRoom(roomId);
    }

    public void handleBackToLobby() {
        if (clientHandler.getCurrentRoom() == null) {
            clientHandler.sendMessage("Você já está no lobby");
            return;
        }

        ChatServer.removeFromRoom(clientHandler.getCurrentRoom(), clientHandler);
        clientHandler.setCurrentRoom(null);
        clientHandler.sendMessage("Você voltou ao lobby");
        handleListRooms();
    }

    private void loadRoomHistory(Room room) {
        List<Message> messages = roomManager.getRoomMessages(room);
        if (messages.isEmpty()) {
            clientHandler.sendMessage("Nenhum histórico de mensagens nesta sala.");
            return;
        }

        clientHandler.sendMessage("=== Histórico da Sala ===");
        messages.forEach(msg -> {
            String formatted = String.format("[%s] %s: %s",
                    msg.getTime().format(MESSAGE_FORMATTER),
                    msg.getUser().getUsername(),
                    msg.getTextMessage()
            );
            clientHandler.sendMessage(formatted);
        });
    }

    public void handleListRooms() {
        if (!clientHandler.isAuthenticated()) {
            clientHandler.sendError("Faça login primeiro");
            return;
        }

        User user = clientHandler.getCurrentUser();

        List<Room> userRooms = roomManager.getUserRooms(user);
        List<Room> publicRooms = roomManager.getPublicRooms();

        List<Room> publicUserRooms = userRooms.stream()
                .filter(room -> !room.isPrivateRoom())
                .collect(Collectors.toList());

        List<String> privateRoomsWithOtherUserNames = roomManager.getPrivateRoomsWithOtherUserNames(user);

        List<Room> availablePublicRooms = publicRooms.stream()
                .filter(room -> !userRooms.contains(room))
                .collect(Collectors.toList());

        String response = ResponseHelper.buildRoomListResponse(
                publicUserRooms,
                privateRoomsWithOtherUserNames,
                availablePublicRooms
        );

        clientHandler.sendMessage(response);
    }
}