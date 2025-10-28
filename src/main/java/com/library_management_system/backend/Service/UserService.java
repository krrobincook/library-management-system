package com.library_management_system.backend.Service;

import com.library_management_system.backend.DTO.UserDTO;
import com.library_management_system.backend.Entity.User;
import com.library_management_system.backend.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet; // ✅ 1. Import HashSet
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    // ✅ MODIFIED: This method now replaces the user's roles.
    @Transactional
    public UserDTO promoteUserToAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        // Create a new set of roles to replace the old one.
        Set<String> newRoles = new HashSet<>();
        newRoles.add("ROLE_ADMIN"); // Add only the admin role.

        user.setRoles(newRoles); // Set the new, admin-only roles.

        User updatedUser = userRepository.save(user);
        return convertToDto(updatedUser);
    }

    private UserDTO convertToDto(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getRealUsername());
        dto.setEmail(user.getEmail());
        dto.setRoles(user.getRoles());
        return dto;
    }
}