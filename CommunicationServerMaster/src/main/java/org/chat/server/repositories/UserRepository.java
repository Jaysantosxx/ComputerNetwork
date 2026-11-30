package org.chat.server.repositories;
import org.chat.model.User;

public interface UserRepository {
    void save(User user);
    User findByEmail(String email);
    User findByUsername(String username);
    void update(User user);
    void delete(User user);
}