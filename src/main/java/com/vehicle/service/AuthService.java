package com.vehicle.service;

import com.vehicle.config.JwtService;
import com.vehicle.dto.*;
import com.vehicle.exception.DuplicateResourceException;
import com.vehicle.exception.InvalidOperationException;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.model.Owner;
import com.vehicle.model.Role;
import com.vehicle.model.User;
import com.vehicle.repository.OwnerRepository;
import com.vehicle.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepository,
                       OwnerRepository ownerRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken.");
        }
        if (userRepository.existsByEmail(email) || ownerRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email '" + email + "' is already registered.");
        }

        String license = (request.getLicenseNumber() != null && !request.getLicenseNumber().isBlank())
                ? request.getLicenseNumber().trim().toUpperCase()
                : "KA-DL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        if (ownerRepository.existsByLicenseNumber(license)) {
            throw new DuplicateResourceException("License number '" + license + "' is already registered.");
        }

        User user = new User(
                request.getFullName().trim(),
                email,
                username,
                passwordEncoder.encode(request.getPassword()),
                Role.OWNER,
                request.getPhone().trim()
        );
        user = userRepository.save(user);

        Owner owner = new Owner(
                user,
                user.getFullName(),
                user.getEmail(),
                request.getPhone().trim(),
                request.getAddress() != null && !request.getAddress().isBlank() ? request.getAddress().trim() : "Bengaluru, Karnataka",
                license,
                request.getCity() != null && !request.getCity().isBlank() ? request.getCity().trim() : "Bengaluru"
        );
        owner = ownerRepository.save(owner);

        String token = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole().name()));
        return new AuthResponse(token, user.getId(), owner.getId(), user.getUsername(),
                user.getFullName(), user.getEmail(), user.getPhone(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail().trim(), request.getPassword())
        );

        User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail().trim(), request.getUsernameOrEmail().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        Long ownerId = ownerRepository.findByUserId(user.getId()).map(Owner::getId).orElse(null);
        String token = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole().name()));

        return new AuthResponse(token, user.getId(), ownerId, user.getUsername(),
                user.getFullName(), user.getEmail(), user.getPhone(), user.getRole().name());
    }

    @Transactional(readOnly = true)
    public User getCurrentUserEntity(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found: " + username));
    }

    @Transactional(readOnly = true)
    public AuthResponse getProfile(String username) {
        User user = getCurrentUserEntity(username);
        Long ownerId = ownerRepository.findByUserId(user.getId()).map(Owner::getId).orElse(null);
        return new AuthResponse(null, user.getId(), ownerId, user.getUsername(),
                user.getFullName(), user.getEmail(), user.getPhone(), user.getRole().name());
    }

    public AuthResponse updateProfile(String username, ProfileUpdateRequest request) {
        User user = getCurrentUserEntity(username);
        String newEmail = request.getEmail().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(newEmail) && userRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException("Email '" + newEmail + "' is already in use.");
        }

        user.setFullName(request.getFullName().trim());
        user.setEmail(newEmail);
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setPhone(request.getPhone().trim());
        }
        userRepository.save(user);

        Long ownerId = ownerRepository.findByUserId(user.getId()).map(owner -> {
            owner.setFullName(user.getFullName());
            owner.setEmail(user.getEmail());
            if (request.getPhone() != null && !request.getPhone().isBlank()) owner.setPhone(request.getPhone().trim());
            if (request.getAddress() != null && !request.getAddress().isBlank()) owner.setAddress(request.getAddress().trim());
            if (request.getCity() != null && !request.getCity().isBlank()) owner.setCity(request.getCity().trim());
            ownerRepository.save(owner);
            return owner.getId();
        }).orElse(null);

        return new AuthResponse(null, user.getId(), ownerId, user.getUsername(),
                user.getFullName(), user.getEmail(), user.getPhone(), user.getRole().name());
    }

    public void changePassword(String username, PasswordChangeRequest request) {
        User user = getCurrentUserEntity(username);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidOperationException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
