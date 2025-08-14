package reactiveapi.repository;

import reactiveapi.model.User;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Long> {

    Mono<User> findByEmail(String email);

    Flux<User> findByNameContainingIgnoreCase(String name);

    @Query("SELECT * FROM users WHERE phone = :phone")
    Mono<User> findByPhone(String phone);

    Mono<Boolean> existsByEmail(String email);
}