package com.functions.project.services;

import com.functions.project.models.User;
import java.util.List;

public interface UserService {
    User registerUser(User user);

    User loginUser(String email, String password);

    String forgotPassword(String email, String newPassword);

    User findByEmail(String email);

    List<User> getAllUsers();
}
