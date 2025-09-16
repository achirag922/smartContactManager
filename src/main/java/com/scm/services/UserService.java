package com.scm.services;

import com.scm.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User saveUser(User user);
    Optional<User> getUserById(String id);
    Optional<User> UpdateUser(User user);
    void DeleteUser(String id);
    boolean isUserExists(String id);
    boolean isUserExistsByEmailId(String emailId);
    List<User> getAllUsers();
    User getUserByEmail(String emailId);

}
