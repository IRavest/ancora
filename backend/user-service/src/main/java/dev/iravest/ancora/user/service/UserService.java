package dev.iravest.ancora.user.service;

import dev.iravest.ancora.user.dto.request.CreateUserRequest;
import dev.iravest.ancora.user.dto.request.UpdateUserRequest;
import dev.iravest.ancora.user.dto.request.UpdateUserStatusRequest;
import dev.iravest.ancora.user.dto.response.UserResponse;
import dev.iravest.ancora.user.entity.User;
import dev.iravest.ancora.user.entity.UserStatus;
import dev.iravest.ancora.user.exception.DuplicateResourceException;
import dev.iravest.ancora.user.exception.UserNotFoundException;
import dev.iravest.ancora.user.mapper.UserMapper;
import dev.iravest.ancora.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = normalizeEmail(request.email());
        String phone = request.phone().trim();

        if (userRepository.existsById(request.id())) {
            throw new DuplicateResourceException("User already exists with id: " + request.id());
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("User already exists with email: " + email);
        }
        if (userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("User already exists with phone: " + phone);
        }

        User user = new User(request.id(), request.fullName(), email, phone, UserStatus.ACTIVE);

        return userMapper.toUserResponse(userRepository.save(user));
    }

    public UserResponse getUserById(UUID id) {
        return userMapper.toUserResponse(findUserOrThrow(id));
    }

    public Page<UserResponse> getUsers(UserStatus status, Pageable pageable) {
        Page<User> page = (status != null)
                ? userRepository.findAllByStatus(status, pageable)
                : userRepository.findAll(pageable);

        return page.map(userMapper::toUserResponse);
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = findUserOrThrow(id);

        String fullName = hasText(request.fullName())
                ? request.fullName().trim()
                : user.getFullName();

        String phone = hasText(request.phone())
                ? request.phone().trim()
                : user.getPhone();

        String email = hasText(request.email())
                ? normalizeEmail(request.email())
                : user.getEmail();

        if (userRepository.existsByPhoneAndIdNot(phone, id)) {
            throw new DuplicateResourceException("Phone is already in use: " + phone);
        }
        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateResourceException("Email is already in use: " + email);
        }

        user.update(fullName, email, phone, user.getStatus());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    @Transactional
    public UserResponse updateUserStatus(UUID id, UpdateUserStatusRequest request) {
        User user = findUserOrThrow(id);
        user.update(user.getFullName(), user.getEmail(), user.getPhone(), request.status());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}