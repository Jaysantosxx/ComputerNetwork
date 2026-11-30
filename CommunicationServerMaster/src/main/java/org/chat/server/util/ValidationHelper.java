package org.chat.server.util;
import org.chat.model.User;
import org.chat.model.Room;
import org.chat.server.ClientHandler;
import org.chat.server.managers.UserManager;

public class ValidationHelper {
    public static boolean validateParameters(ClientHandler client, String[] parts, int required) {
        if (parts.length >= required) return true;
        client.sendError("Parâmetros insuficientes");
        return false;
    }

    public static User validateUserExists(ClientHandler client, UserManager userManager, String username) {
        User user = userManager.getUserByName(username);
        if (user == null) {
            client.sendError("Usuário '" + username + "' não encontrado");
        }
        return user;
    }

    public static boolean validateUserNotExists(ClientHandler client, UserManager userManager, String username, String email) {
        User byUsername = userManager.getUserByName(username);
        User byEmail = userManager.getUserByEmail(email);
        if (byUsername != null) {
            client.sendError("Username '" + username + "' já está registrado");
            return false;
        }
        if (byEmail != null) {
            client.sendError("Email '" + email + "' já está registrado");
            return false;
        }
        return true;
    }

}