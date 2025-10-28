package com.library_management_system.backend.Controller;

import com.library_management_system.backend.DTO.RegisterRequestDTO;
import com.library_management_system.backend.DTO.UserDTO;
import com.library_management_system.backend.Entity.User;
import com.library_management_system.backend.Service.AuthenticationService;
import com.library_management_system.backend.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*; // ✅ 1. Import PathVariable

import java.util.List;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private UserService userService;

    @PostMapping("/registerAdminUser")
    public ResponseEntity<User> registerAdminUser(@RequestBody RegisterRequestDTO registerRequestDTO){
        return ResponseEntity.ok(authenticationService.registerAdminUser(registerRequestDTO));
    }

    @GetMapping("/users/all")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // ✅ 2. Add the new endpoint to promote a user
    @PostMapping("/users/promote/{userId}")
    public ResponseEntity<UserDTO> promoteUser(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.promoteUserToAdmin(userId));
    }
}