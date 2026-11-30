package org.chat.server.handler;

import org.chat.server.*;
import org.chat.server.managers.RoomManager;
import org.chat.server.managers.UserManager;
import java.util.logging.Logger;

public class CommandProcessor {
    private static final Logger LOGGER = Logger.getLogger(CommandProcessor.class.getName());
    private final UserCommandHandler userHandler;
    private final RoomCommandHandler roomHandler;
    private final MessageCommandHandler messageHandler;
    private final ClientHandler clientHandler;

    public CommandProcessor(ClientHandler client, RoomManager roomManager, UserManager userManager) {
        this.userHandler = new UserCommandHandler(client, userManager);
        this.roomHandler = new RoomCommandHandler(client, roomManager, userManager);
        this.messageHandler = new MessageCommandHandler(client, roomManager, userManager);
        this.clientHandler = client;
    }

    public void processCommand(Command command, String[] parts, String inputLine) {
        LOGGER.info("Processando comando: " + command);
        switch (command) {
            case REGISTER -> userHandler.handleRegister(parts);
            case LOGIN -> userHandler.handleLogin(parts);
            case DELETE_USER -> userHandler.handleDeleteUser(parts);
            case UPDATE_USER -> userHandler.handleUpdateUser(parts);
            case CREATE_ROOM -> roomHandler.handleCreateRoom(parts);
            case JOIN_ROOM -> roomHandler.handleJoinRoom(parts);
            case JOIN_PRIVATE_ROOM -> roomHandler.handleJoinPrivateRoom(parts);
            case DELETE_ROOM -> roomHandler.handleDeleteRoom(parts);
            case SEND_MESSAGE -> messageHandler.handleSendMessage(parts, inputLine);
            case BACK_LOBBY -> roomHandler.handleBackToLobby();
            case LIST_ROOMS -> roomHandler.handleListRooms();
            case LOGOUT -> userHandler.handleLogout();
            default -> clientHandler.sendError("Comando inválido");
        }
    }
}