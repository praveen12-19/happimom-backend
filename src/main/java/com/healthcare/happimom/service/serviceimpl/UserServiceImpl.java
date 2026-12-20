package com.healthcare.happimom.service.serviceimpl;

import com.healthcare.happimom.dto.AuthResponseDTO;
import com.healthcare.happimom.dto.LoginDTO;
import com.healthcare.happimom.dto.RegisterDTO;
import com.healthcare.happimom.dto.UserProfileDTO;
import com.healthcare.happimom.entity.User;
import com.healthcare.happimom.exception.InvalidCredentialsException;
import com.healthcare.happimom.exception.UserAlreadyExistsException;
import com.healthcare.happimom.exception.UserNotFoundException;
import com.healthcare.happimom.repository.UserRepository;
import com.healthcare.happimom.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public AuthResponseDTO register(RegisterDTO registerDTO) {
        if (registerDTO == null || registerDTO.getEmail() == null || registerDTO.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (registerDTO.getPassword() == null || registerDTO.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        String normalizedEmail = registerDTO.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new UserAlreadyExistsException("An account with this email already exists");
        }

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setProfileComplete(false);

        User savedUser = userRepository.save(user);

        return new AuthResponseDTO(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.isProfileComplete(),
                "User registered successfully");
    }

    @Override
    public AuthResponseDTO login(LoginDTO loginDTO) {
        if (loginDTO == null || loginDTO.getEmail() == null || loginDTO.getEmail().isBlank()
                || loginDTO.getPassword() == null || loginDTO.getPassword().isBlank()) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String normalizedEmail = loginDTO.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return new AuthResponseDTO(
                user.getId(),
                user.getEmail(),
                user.isProfileComplete(),
                "Login successful");
    }

    @Override
    public User completeProfile(Long userId, UserProfileDTO profileDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));

        user.setName(profileDTO.getName());
        user.setAge(profileDTO.getAge());
        user.setDob(profileDTO.getDob());
        user.setHusbandName(profileDTO.getHusbandName());
        user.setHusbandContact(profileDTO.getHusbandContact());
        user.setParentName(profileDTO.getParentName());
        user.setParentContact(profileDTO.getParentContact());
        user.setMarriageDate(profileDTO.getMarriageDate());
        user.setPregnancyDate(profileDTO.getPregnancyDate());

        user.setBloodGroup(profileDTO.getBloodGroup());
        user.setHeight(profileDTO.getHeight());
        user.setWeight(profileDTO.getWeight());
        user.setEmergencyContact(profileDTO.getEmergencyContact());
        user.setAddress(profileDTO.getAddress());
        user.setCity(profileDTO.getCity());
        user.setState(profileDTO.getState());
        user.setCountry(profileDTO.getCountry());
        user.setZipCode(profileDTO.getZipCode());

        user.setMedicalConditions(profileDTO.getMedicalConditions());
        user.setAllergies(profileDTO.getAllergies());

        user.setProfileComplete(true);

        return userRepository.save(user);
    }

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
    }
}
