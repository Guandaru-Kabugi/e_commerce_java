package com.ecommerce.user.service;

import com.ecommerce.user.dto.AddressDTO;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.model.Address;
import com.ecommerce.user.model.AppUser;
import com.ecommerce.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService implements UserInterface{
    private final UserRepository userRepository;


    @Override
    public List<UserResponse> fetchAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::userToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AppUser addNewUser(UserRequest userRequest) {
        AppUser appUser = new AppUser();
        updateUserFromRequest(appUser,userRequest);
        return userRepository.save(appUser);
    }

    //modifying and creating A user: Map user request to repository user
    private void updateUserFromRequest(AppUser appUser, UserRequest userRequest) {
        appUser.setFirstName(userRequest.getFirstName());
        appUser.setLastName(userRequest.getLastName());
        appUser.setEmail(userRequest.getEmail());
        appUser.setPhoneNumber(String.valueOf(userRequest.getPhoneNumber()));

        if (userRequest.getAddress() != null) {
            Address address;

            if (appUser.getAddress() == null) {
                // No address yet → create new
                address = new Address();
            } else {
                // Reuse existing address to prevent ID change
                address = appUser.getAddress();
            }

            // Update fields regardless
            address.setStreet(userRequest.getAddress().getStreet());
            address.setCity(userRequest.getAddress().getCity());
            address.setCountry(userRequest.getAddress().getCountry());
            address.setZipcode(userRequest.getAddress().getZipcode());
            address.setState(userRequest.getAddress().getState());

            appUser.setAddress(address);
        }
    }


    @Override
    public Optional<UserResponse> fetchUserById(Long id) {
            return userRepository.findById(id)
                    .map(this::userToUserResponse);
    }

    @Override
    public AppUser updateUser(UserRequest updatedUserRequest, Long id) {

        //using streams instead
        return userRepository.findById(id).
                map(existingUser -> {
              updateUserFromRequest(existingUser,updatedUserRequest);
            userRepository.save(existingUser);
            return existingUser;
        }).orElse(null);


    }

    @Override
    public void deleteUserById(Long id) {
        if(userRepository.existsById(id)){
            userRepository.deleteById(id);
        }else{
            throw new EntityNotFoundException("User not found");
        }
    }

    //map a user object to user response

    public UserResponse userToUserResponse(AppUser appUser){
        UserResponse userResponse = new UserResponse();
        userResponse.setId(String.valueOf(appUser.getId()));
        userResponse.setFirstName(appUser.getFirstName());
        userResponse.setLastName(appUser.getLastName());
        userResponse.setEmail(appUser.getEmail());
        userResponse.setPhoneNumber(appUser.getPhoneNumber());
        userResponse.setRole(appUser.getRole());

        if(appUser.getAddress() != null){
            AddressDTO addressDTO = new AddressDTO();
            addressDTO.setStreet(appUser.getAddress().getStreet());
            addressDTO.setCity(appUser.getAddress().getCity());
            addressDTO.setState(appUser.getAddress().getState());
            addressDTO.setCountry(appUser.getAddress().getCountry());
            addressDTO.setZipcode(appUser.getAddress().getZipcode());
            userResponse.setAddress(addressDTO);
        }
        return userResponse;

    }

}
