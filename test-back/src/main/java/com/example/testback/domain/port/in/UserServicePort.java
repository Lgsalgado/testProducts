package com.example.testback.domain.port.in;

import com.example.testback.domain.model.User;

public interface UserServicePort {
    User registerUser(User user);
}
