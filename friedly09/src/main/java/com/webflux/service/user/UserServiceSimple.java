package com.webflux.service.user;

import com.webflux.model.User;
import com.webflux.model.dto.SignUpRequest;
import com.webflux.model.dto.SignUpResponse;
import com.webflux.repository.UserRepository;
import com.webflux.service.token.TokenManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.function.Function;

@Service
@Slf4j
public class UserServiceSimple implements UserService {
    private final UserRepository repository;
    private final TokenManager tokenManager;

    public UserServiceSimple(UserRepository repository, TokenManager tokenManager) {
        this.repository = repository;
        this.tokenManager = tokenManager;
    }

    @Override
    public Mono<SignUpResponse> signUp(SignUpRequest request) {
        String email = request.getEmail().trim();
        String password = request.getPassword();
        String salt = BCrypt.gensalt();
        String hash = BCrypt.hashpw(password, salt);
        return repository.findByEmail(email)
                .defaultIfEmpty(User.builder().email(email).hash(hash).salt(salt).build())
                .flatMap(result -> registerNewUser(email, password, result));
    }

    @Override
    public Mono<SignUpResponse> login(SignUpRequest request) {
        Function<User, Mono<SignUpResponse>> validateLoginOperation = document -> loginAttempt(document, request.getPassword());
        return repository.findByEmail(request.getEmail())
                .flatMap(validateLoginOperation);
    }

    private Mono<SignUpResponse> registerNewUser(String email, String password, User result) {
        if (StringUtils.isBlank(result.getUserId())) {
            log.info("Registering new user identified by email: {}", email);
            return repository.save(result).flatMap(newDoc -> {
                String userId = newDoc.getUserId();
                String token = tokenManager.issueToken(userId);
                return Mono.just(SignUpResponse.builder()
                        .userId(userId).token(token).secret(password).build());
            });
        } else {
            log.error("User [{}] is already registered", email);
            return Mono.error(new AlreadyExistsException(String.format("User '%s' is already registered", email)));
        }
    }

    private Mono<SignUpResponse> loginAttempt(User user, String password) {
        String salt = BCrypt.gensalt();
        String hash = BCrypt.hashpw(password, salt);
        if (!salt.equals(user.getSalt()) || !hash.equals(user.getHash())) {
            return Mono.error(new LoginDeniedException());
        } else {
            String userId = user.getUserId();
            String token = tokenManager.issueToken(userId);
            return Mono.just(SignUpResponse.builder().userId(userId).secret(password).token(token).build());
        }
    }
}
