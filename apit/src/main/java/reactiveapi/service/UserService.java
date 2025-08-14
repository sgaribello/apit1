package reactiveapi.service;

import reactiveapi.model.User;
import reactiveapi.model.UserRequest;
import reactiveapi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Mono<User> getUserById(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + id)));
    }

    public Mono<User> createUser(UserRequest userRequest) {
        return userRepository.existsByEmail(userRequest.email())
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new RuntimeException("Email already exists: " + userRequest.email()));
                    }
                    return userRepository.save(userRequest.toUser());
                });
    }

    public Mono<User> updateUser(Long id, UserRequest userRequest) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + id)))
                .flatMap(existingUser -> {
                    if (!existingUser.email().equals(userRequest.email())) {
                        return userRepository.existsByEmail(userRequest.email())
                                .flatMap(emailExists -> {
                                    if (emailExists) {
                                        return Mono.error(new RuntimeException("Email already exists: " + userRequest.email()));
                                    }
                                    return userRepository.save(userRequest.toUser(id));
                                });
                    }
                    return userRepository.save(userRequest.toUser(id));
                });
    }

    public Mono<Void> deleteUser(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with id: " + id)))
                .flatMap(user -> userRepository.deleteById(id));
    }

    public Flux<User> searchUsersByName(String name) {
        return userRepository.findByNameContainingIgnoreCase(name);
    }

    public Mono<User> findByEmail(String email) {
        return userRepository.findByEmail(email)
                .switchIfEmpty(Mono.error(new RuntimeException("User not found with email: " + email)));
    }
}