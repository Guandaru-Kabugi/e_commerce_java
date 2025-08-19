package com.ecommerce.user.service;

import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse ;
import com.ecommerce.user.model.AppUser;

import java.util.List;
import java.util.Optional;

public interface UserInterface {

    List<UserResponse> fetchAllUsers();

    AppUser addNewUser(UserRequest userRequest);

    Optional<UserResponse> fetchUserById(Long id);
    AppUser updateUser(UserRequest userRequest, Long id);

    void deleteUserById(Long id);
}
