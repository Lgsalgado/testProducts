package com.example.testback.domain.port.in;

import com.example.testback.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserUseCase {
    User createUser(User user);
    Optional<User> findUserById(Long id);
    List<User> getAllUsers();
    User updateUser(Long id, User user);
    void deleteUser(Long id);
}
