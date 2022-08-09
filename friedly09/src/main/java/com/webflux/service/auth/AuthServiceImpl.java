package com.webflux.service.auth;

import com.webflux.model.User;
import com.webflux.model.dto.*;
import com.webflux.repository.UserRepository;
import com.webflux.service.token.TokenManager;
import com.webflux.service.token.TotpManager;
import com.webflux.service.user.AlreadyExistsException;
import com.webflux.service.user.LoginDeniedException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.function.Function;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {
    private final TokenManager tokenManager;
    private final TotpManager totpManager;
    private final UserRepository repository;

    public AuthServiceImpl(TokenManager tokenManager, TotpManager totpManager, UserRepository repository) {
        this.tokenManager = tokenManager;
        this.totpManager = totpManager;
        this.repository = repository;
    }

    @Override
    public Mono<SignupResponse> signup(SignupRequest request) {
        String email = request.getEmail().trim();
        String password = request.getPassword();
        String salt = BCrypt.gensalt();
        String hash = BCrypt.hashpw(password, salt);
        return repository.findByEmail(email)
                .defaultIfEmpty(User.builder().email(email).hash(hash).salt(salt).build())
                .flatMap(result -> registerNewUser(email, password, result));
    }

    @Override
    public Mono<LoginResponse> login(LoginRequest request) {
        String email = request.getEmail();
        String password = request.getPassword();
        String code = request.getCode();
        Function<User, Mono<LoginResponse>> validateLoginOperation = document -> loginAttempt(document, password);
        return repository.findByEmail(email)
                .flatMap(validateLoginOperation)
                .switchIfEmpty(Mono.error(new RuntimeException(String.format("[%s] not registered", email))));
    }

    @Override
    public Mono<MFASignupResponse> signupMFA(SignupRequest request) {
        return null;
    }

    @Override
    public Mono<LoginResponse> loginMFA(MFALoginRequest request) {
        return null;
    }

    @Override
    public Mono<String> parseToken(String token) {
        return tokenManager.parse(token);
    }

    private Mono<SignupResponse> registerNewUser(String email, String password, User result) {
        if (StringUtils.isBlank(result.getUserId())) {
            log.info("Registering new user identified by email: {}", email);
            return repository.save(result).flatMap(newDoc -> {
                String userId = newDoc.getUserId();
                String token = tokenManager.issueToken(userId);
                return Mono.just(SignupResponse.builder()
                        .userId(userId).token(token).secret(password).build());
            });
        } else {
            log.error("User [{}] is already registered", email);
            return Mono.error(new AlreadyExistsException(String.format("User '%s' is already registered", email)));
        }
    }

    private Mono<LoginResponse> loginAttempt(User user, String password) {
        if (user.getHash().equals(BCrypt.hashpw(password, user.getSalt()))) {
            String userId = user.getUserId();
            String token = tokenManager.issueToken(userId);
            return Mono.just(LoginResponse.builder().userId(userId).token(token).build());
        } else {
            return Mono.error(new LoginDeniedException());
        }
    }
}
