
package com.fashionstore.dao;

import java.util.List;
import com.fashionstore.model.User;

public interface UserDAO {

    // Customer registration
    boolean registerUser(User user);

    // Customer login
    User loginUser(String email, String password);

    // Retrieve user by ID
    User getUserById(int userId);

    // Retrieve user by email
    User getUserByEmail(String email);

    // Retrieve user by phone number
    User getUserByPhoneNumber(String phoneNumber);

    // Update customer profile
    boolean updateUser(User user);

    // Update customer password
    boolean updatePassword(int userId, String newPassword);

    // Check whether a user exists
    boolean userExists(int userId);

    // Check whether email already exists
    boolean emailExists(String email);

    // Check whether phone number already exists
    boolean phoneNumberExists(String phoneNumber);

    // Retrieve all users
    List<User> getAllUsers();

}
