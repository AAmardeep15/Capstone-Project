package com.fincrime.detection.service;

import com.fincrime.detection.dto.request.UpdateUserRequest;
import com.fincrime.detection.dto.response.UserResponse;

import java.util.List;

/**
 * User management service contract.
 */
public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse getUserByEmail(String email);
    UserResponse updateUser(Long id, UpdateUserRequest request);
    void deleteUser(Long id);
    void blacklistUser(Long id, boolean blacklisted);
    List<UserResponse> searchUsers(String query);
    UserResponse getCurrentUser(String email);
}
