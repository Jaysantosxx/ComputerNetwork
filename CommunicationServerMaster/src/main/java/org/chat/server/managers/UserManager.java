package org.chat.server.managers;

import jakarta.persistence.EntityManager;
import org.chat.model.User;
import org.chat.server.repositories.UserRepository;
import org.chat.server.repositories.UserRepositoryImpl;
import org.jasypt.util.password.StrongPasswordEncryptor;

public class UserManager {
    private final StrongPasswordEncryptor encryptor = new StrongPasswordEncryptor();
    private final UserRepository userRepository;
    private final EntityManager em;

    public UserManager(EntityManager em) {
        this.em = em;
        this.userRepository = new UserRepositoryImpl(em);
    }

    public void registerUser(String username, String email, String password) {
        if (userRepository.findByEmail(email) != null) {
            System.out.println("Erro: Email já registrado!");
            return;
        }
        if (userRepository.findByUsername(username) != null) {
            System.out.println("Erro: Username já registrado!");
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        String passwordHash = encryptor.encryptPassword(password);
        user.setPasswordHash(passwordHash);

        try {
            userRepository.save(user);
            System.out.println("Usuário registrado: " + username);
        } catch (Exception e) {
            System.out.println("Erro ao registrar usuário: " + e.getMessage());
        }
    }

    public boolean verifyUser(String email, String password) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return false;
        }
        return encryptor.checkPassword(password, user.getPasswordHash());
    }

    public User updateUser(User currentUser, String newEmail, String newUsername, String newPassword) {
        User existingEmailUser = userRepository.findByEmail(newEmail);
        if (existingEmailUser != null && !existingEmailUser.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Email já está em uso por outro usuário");
        }

        User existingUsernameUser = userRepository.findByUsername(newUsername);
        if (existingUsernameUser != null && !existingUsernameUser.getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException("Username já está em uso por outro usuário");
        }

        currentUser.setEmail(newEmail);
        currentUser.setUsername(newUsername);
        if (newPassword != null && !newPassword.isEmpty()) {
            String passwordHash = encryptor.encryptPassword(newPassword);
            currentUser.setPasswordHash(passwordHash);
        }

        try {
            userRepository.update(currentUser);
            return currentUser;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar usuário: " + e.getMessage());
        }
    }

    public void deleteUser(User user) {
        userRepository.delete(user);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User getUserByName(String name) {
        return userRepository.findByUsername(name);
    }
}