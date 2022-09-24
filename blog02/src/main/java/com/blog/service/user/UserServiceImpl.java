package com.blog.service.user;

import com.blog.model.User;
import com.blog.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User save(User user) {
        log.debug("Persisting user: {}", user);
        return userRepository.save(user);
    }

    @Override
    public User getByUserName(String username) {
        log.debug("Retrieving by username: {}", username);
        return userRepository.findByUsername(username);
    }

    @Override
    public void deleteAll() {
        log.debug("Removing all users");
        userRepository.deleteAll();
    }
}
