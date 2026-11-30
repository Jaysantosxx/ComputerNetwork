package org.chat.server.handler;

import org.chat.model.User;
import org.chat.server.ClientHandler;
import org.chat.server.managers.UserManager;
import org.chat.server.util.ValidationHelper;

public class UserCommandHandler {
    private final ClientHandler clientHandler;
    private final UserManager userManager;

    public UserCommandHandler(ClientHandler clientHandler, UserManager userManager) {
        this.clientHandler = clientHandler;
        this.userManager = userManager;
    }

    public void handleRegister(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 4)) {
            clientHandler.sendError("REGISTER <username> <email> <password>");
            return;
        }

        String username = parts[1];
        String email = parts[2];
        String password = parts[3];

        if (!ValidationHelper.validateUserNotExists(clientHandler, userManager, username, email)) {
            return;
        }

        try {
            userManager.registerUser(username, email, password);
            clientHandler.sendMessage("Registro bem-sucedido! Faça login.");
        } catch (Exception e) {
            clientHandler.sendError("Erro inesperado no registro: " + e.getMessage());
        }
    }

    public void handleLogin(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 3)) {
            clientHandler.sendError("LOGIN <email> <password>");
            return;
        }
        if (userManager.verifyUser(parts[1], parts[2])) {
            clientHandler.setCurrentUser(userManager.getUserByEmail(parts[1]));
            clientHandler.sendMessage("Login bem-sucedido! Bem-vindo, " +
                    clientHandler.getCurrentUser().getUsername());
        } else {
            clientHandler.sendError("Credenciais inválidas");
        }
    }

    public void handleDeleteUser(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 3)) {
            clientHandler.sendError("DELETE_USER <email> <password>");
            return;
        }
        String email = parts[1];
        String password = parts[2];
        try {
            if (!clientHandler.getCurrentUser().getEmail().equals(email)) {
                clientHandler.sendError("Email não corresponde ao usuário logado");
                return;
            }
            if (!userManager.verifyUser(email, password)) {
                clientHandler.sendError("Senha incorreta. Exclusão não autorizada.");
                return;
            }
            userManager.deleteUser(clientHandler.getCurrentUser());
            clientHandler.sendMessage("ACCOUNT_DELETED");
            clientHandler.setCurrentUser(null);
            clientHandler.setCurrentRoom(null);
            clientHandler.forceClose();
        } catch (Exception e) {
            clientHandler.sendError("Falha ao excluir usuário: " + e.getMessage());
        }
    }

    public void handleUpdateUser(String[] parts) {
        if (!ValidationHelper.validateParameters(clientHandler, parts, 4)) {
            clientHandler.sendError("UPDATE_USER <email> <username> <password>");
            return;
        }
        try {
            User updatedUser = userManager.updateUser(
                    clientHandler.getCurrentUser(),
                    parts[1],
                    parts[2],
                    parts[3]
            );
            clientHandler.setCurrentUser(updatedUser);
            clientHandler.sendMessage("Dados atualizados com sucesso!");
        } catch (Exception e) {
            clientHandler.sendError("Erro na atualização: " + e.getMessage());
        }
    }

    public void handleLogout() {
        if (!clientHandler.isAuthenticated()) {
            clientHandler.sendError("Autentique-se primeiro");
            return;
        }
        clientHandler.sendMessage("LOGOUT_SUCCESS");
        clientHandler.setCurrentUser(null);
        clientHandler.setCurrentRoom(null);
        clientHandler.forceClose();
    }
}