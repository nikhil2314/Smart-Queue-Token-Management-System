package com.smartqueue.service;

import com.smartqueue.dto.CreateTokenRequest;
import com.smartqueue.model.User;
import com.smartqueue.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User findOrCreate(CreateTokenRequest request) {
        return userRepository.findByPhoneNumber(request.getPhoneNumber())
                .map(existingUser -> updateExisting(existingUser, request))
                .orElseGet(() -> createNew(request));
    }

    private User updateExisting(User user, CreateTokenRequest request) {
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        return userRepository.save(user);
    }

    private User createNew(CreateTokenRequest request) {
        User user = new User();
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setEmail(request.getEmail());
        return userRepository.save(user);
    }
}
