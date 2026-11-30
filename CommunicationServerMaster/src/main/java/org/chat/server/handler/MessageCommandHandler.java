package org.chat.server.handler;

import org.chat.model.Message;
import org.chat.model.Room;
import org.chat.model.User;
import org.chat.server.ChatServer;
import org.chat.server.ClientHandler;
import org.chat.server.managers.RoomManager;
import org.chat.server.managers.UserManager;
import org.chat.server.util.ValidationHelper;
import java.time.format.DateTimeFormatter;

public class MessageCommandHandler {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ClientHandler clientHandler;
    private final RoomManager roomManager;
    private final UserManager userManager;

    public MessageCommandHandler(ClientHandler clientHandler, RoomManager roomManager, UserManager userManager) {
        this.clientHandler = clientHandler;
        this.roomManager = roomManager;
        this.userManager = userManager;
    }

    public void handleSendMessage(String[] parts, String inputLine) {
        try {
            if (!ValidationHelper.validateParameters(clientHandler, parts, 3)) {
                return;
            }

            String target = parts[1];
            int messageStartIndex = "SEND_MESSAGE".length() + 1 + target.length() + 1;
            String messageContent = inputLine.substring(messageStartIndex);

            if (target.startsWith("@")) {
                String username = target.substring(1);
                User otherUser = userManager.getUserByName(username);
                if (otherUser == null) {
                    clientHandler.sendError("Usuário " + username + " não encontrado");
                    return;
                }
                Room privateRoom = roomManager.findPrivateRoomBetweenUsers(clientHandler.getCurrentUser(), otherUser);
                if (privateRoom == null) {
                    privateRoom = roomManager.createPrivateRoom(clientHandler.getCurrentUser(), otherUser);
                }
                Message message = createMessage(messageContent, privateRoom);
                roomManager.saveMessage(message);
                broadcastMessage(message, privateRoom);
            } else {
                Room room = roomManager.findRoomByName(target);
                if (room == null) {
                    clientHandler.sendError("Sala não encontrada");
                    return;
                }
                if (!roomManager.isUserInRoom(clientHandler.getCurrentUser(), room)) {
                    clientHandler.sendError("Você não está nesta sala");
                    return;
                }
                Message message = createMessage(messageContent, room);
                roomManager.saveMessage(message);
                broadcastMessage(message, room);
            }
        } catch (StringIndexOutOfBoundsException e) {
            clientHandler.sendError("Formato inválido. Use: SEND_MESSAGE <sala ou @username> <mensagem>");
        } catch (Exception e) {
            clientHandler.sendError("Erro ao enviar mensagem: " + e.getMessage());
        }
    }

    private Message createMessage(String text, Room room) {
        Message message = new Message();
        message.setTextMessage(text);
        message.setRoom(room);
        message.setUser(clientHandler.getCurrentUser());
        return message;
    }

    private void broadcastMessage(Message message, Room room) {
        String formatted = String.format("[%s] %s: %s",
                message.getTime().format(FORMATTER),
                message.getUser().getUsername(),
                message.getTextMessage()
        );
        ChatServer.broadcastMessage(room.getId().toString(), formatted);
    }
}