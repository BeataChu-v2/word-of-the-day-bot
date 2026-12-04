package com.beata.wordofthedaybot.service.user;

import com.beata.wordofthedaybot.entity.user.User;
import com.beata.wordofthedaybot.entity.user.UserProgress;
import com.beata.wordofthedaybot.exception.UserNotRegisteredException;
import com.beata.wordofthedaybot.exception.UserProgressNotFound;
import com.beata.wordofthedaybot.repository.user.UserProgressRepository;
import com.beata.wordofthedaybot.repository.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserProgressRepository userProgressRepository;

    public UserService(UserRepository userRepository, UserProgressRepository userProgressRepository) {
        this.userRepository = userRepository;
        this.userProgressRepository = userProgressRepository;
    }

    @Transactional
    public User registerUser(Long tgUserId, String username, String firstName) {
        return userRepository.findByTgUserId(tgUserId)
                .map(user -> {
                    user.setUsername(username);
                    user.setFirstName(firstName);
                    user.activate();

                    return userRepository.save(user);
                })
                .orElseGet(() -> {
                    User newUser = new User(tgUserId, username, firstName);
                    User savedUser = userRepository.save(newUser);

                    UserProgress progress = new UserProgress(savedUser);
                    userProgressRepository.save(progress);

                    return savedUser;
                });
    }

    @Transactional
    public boolean deactivateUser(Long tgUserId) {
        return userRepository.findByTgUserId(tgUserId)
                .map(user -> {
                    user.deactivate();
                    return true;
                })
                .orElse(false);
    }

    public boolean isUserActive(Long tgUserId) {
        return userRepository
                .findByTgUserId(tgUserId)
                .map(User::isActive)
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<User> findUserByTgUserId(Long tgUserId) {
        return userRepository.findByTgUserId(tgUserId);
    }

    @Transactional(readOnly = true)
    public UserProgress getUserProgress(Long tgUserId) {
        User user = userRepository.findByTgUserId(tgUserId)
                .orElseThrow(() -> new UserNotRegisteredException(tgUserId));

        return userProgressRepository.findById(user.getId())
                .orElseThrow(() -> new UserProgressNotFound(user.getId()));
    }

    @Transactional(readOnly = true)
    public List<User> getAllActiveUsers() {
        return userRepository.findAllByActiveTrue();
    }
}
