package org.chat.server;

import lombok.Getter;
import lombok.Setter;
import org.chat.model.User;
import org.chat.server.config.DatabaseManager;
import org.chat.server.handler.CommandProcessor;
import org.chat.server.managers.RoomManager;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.chat.server.managers.UserManager;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ClientHandler implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());

    private final Socket clientSocket;
    private final Map<String, List<ClientHandler>> rooms;
    private final EntityManagerFactory emf;

    private PrintWriter out;
    @Setter
    @Getter
    private User currentUser;
    @Setter
    @Getter
    private String currentRoom;

    public ClientHandler(Socket socket, Map<String, List<ClientHandler>> rooms) {
        this.clientSocket = socket;
        this.rooms = rooms;
        this.emf = DatabaseManager.getEntityManagerFactory();
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            sendMessage("Comandos disponíveis:\n" +
                    "- REGISTER <username> <email> <password>\n" +
                    "- LOGIN <email> <password>\n" +
                    "- UPDATE_USER <email> <username> <password>\n" +
                    "- CREATE_ROOM <nome> (pública) ou CREATE_ROOM @<username> (privada)\n" +
                    "- JOIN_ROOM <nome>\n" +
                    "- JOIN_PRIVATE_ROOM @<username>\n" +
                    "- SEND_MESSAGE <room_name> <mensagem> ou SEND_MESSAGE @<username> <mensagem>\n" +
                    "- BACK_LOBBY\n" +
                    "- LIST_ROOMS\n" +
                    "- DELETE_ROOM <nome> (pública) ou DELETE_ROOM @<username> (privada)\n" +
                    "- LOGOUT\n" +
                    "- DELETE_USER <email> <password>");
            processClientRequests(in);
        } catch (IOException e) {
            LOGGER.severe("Erro no ClientHandler: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void processClientRequests(BufferedReader in) throws IOException {
        String inputLine;
        while ((inputLine = in.readLine()) != null) {
            LOGGER.info("Comando recebido: " + inputLine);
            EntityManager em = emf.createEntityManager();
            RoomManager roomManager = new RoomManager(em);
            UserManager userManager = new UserManager(em);
            CommandProcessor commandProcessor = new CommandProcessor(this, roomManager, userManager);
            try {
                em.getTransaction().begin();

                String[] parts = inputLine.split(" ", 4);
                Command command = Command.parse(parts[0]);

                if (needsAuthentication(command) && !isAuthenticated()) {
                    sendError("Autentique-se primeiro");
                    em.getTransaction().rollback();
                    continue;
                }
                commandProcessor.processCommand(command, parts, inputLine);
                em.getTransaction().commit();

            } catch (Exception e) {
                LOGGER.severe("Erro no processamento: " + e.getMessage());
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
            } finally {
                em.close();
            }
        }
    }

    private boolean needsAuthentication(Command command) {
        return command != Command.REGISTER && command != Command.LOGIN;
    }

    private void cleanup() {
        if (currentRoom != null) {
            ChatServer.removeFromRoom(currentRoom, this);
        }
        try {
            clientSocket.close();
        } catch (IOException e) {
            LOGGER.severe("Erro ao fechar socket: " + e.getMessage());
        }
    }

    public void forceClose() {
        try {
            clientSocket.close();
        } catch (IOException e) {
            LOGGER.severe("Erro ao forçar fechamento: " + e.getMessage());
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    public void sendError(String error) {
        sendMessage("ERRO: " + error);
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }
}