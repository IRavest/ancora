package dev.iravest.gamehub.user.service;

import dev.iravest.gamehub.user.dto.request.CreateUserRequest;
import dev.iravest.gamehub.user.dto.request.UpdateUserRequest;
import dev.iravest.gamehub.user.dto.request.UpdateUserStatusRequest;
import dev.iravest.gamehub.user.dto.response.UserResponse;
import dev.iravest.gamehub.user.entity.User;
import dev.iravest.gamehub.user.entity.UserStatus;
import dev.iravest.gamehub.user.exception.DuplicateResourceException;
import dev.iravest.gamehub.user.exception.UserNotFoundException;
import dev.iravest.gamehub.user.mapper.UserMapper;
import dev.iravest.gamehub.user.repository.UserRepository;
import org.hibernate.sql.Update;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

import static jakarta.persistence.GenerationType.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper){
        this.userMapper = userMapper;
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request){
        String normalizedEmail = normalizeEmail(request.email());
        String normalizedPhone = request.phone();
        //id
        if(userRepository.existsById(request.id())){
            throw new DuplicateResourceException("User already exists with id: "+ request.id());
        }
        //email
        if(userRepository.existsByEmail(normalizedEmail)){
            throw new DuplicateResourceException("User already exists with email: " + normalizedEmail);
        }
        //phone
        if(userRepository.existsByPhone(normalizedPhone)){
            throw new DuplicateResourceException("User already exists with phone: "+ normalizedPhone);
        }

        User user = new User(
                request.id(),
                request.fullName(),
                request.email(),
                request.phone(),
                UserStatus.ACTIVE
        );

        return userMapper.toUserResponse(userRepository.save(user));
    }

    public UserResponse getUserById(UUID id){
        return userMapper.toUserResponse(findUserOrThrow(id));
    }
    public Page<UserResponse> getUsers(UserStatus status, Pageable pageable) {
        Page<User> page = (status !=null)
                ? userRepository.findAllByStatus(status, pageable)
                : userRepository.findAll(pageable);

        return page.map(userMapper::toUserResponse);
    }

    @Transactional
    public UserResponse updateUser(UUID id, UpdateUserRequest request){
        User user = findUserOrThrow(id);

        String fullName = (request.fullName() != null && !request.fullName().isBlank())
                ?request.fullName().trim()
                :user.getFullName();

        String phone = (request.phone() != null && !request.phone().isBlank())
                ?request.phone().trim()
                :user.getPhone();

        String email = (request.email()!= null && !request.email().isBlank())
                ?request.email().trim()
                :user.getEmail();

        if(userRepository.existsByPhoneAndIdNot(phone, id)){
            throw new DuplicateResourceException("Phone is already in use: " + phone);
        }

        if(userRepository.existsByEmailAndIdNot(email, id)){
            throw new DuplicateResourceException("Email is already in use: " + email);
        }

        user.update(fullName, email, phone, user.getStatus());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }

    @Transactional
    public UserResponse updatedUserStatus(UUID id, UpdateUserStatusRequest request){
        User user = findUserOrThrow(id);
        user.update(user.getFullName(), user.getEmail(), user.getPhone(), request.status());
        return userMapper.toUserResponse(userRepository.saveAndFlush(user));
    }


    //Aux methods
    private String normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private User findUserOrThrow(UUID id){
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

}
