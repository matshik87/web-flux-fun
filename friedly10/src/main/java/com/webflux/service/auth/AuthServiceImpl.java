package com.webflux.service.auth;

import com.webflux.model.MFAUser;
import com.webflux.model.User;
import com.webflux.model.dto.LoginRequest;
import com.webflux.model.dto.LoginResponse;
import com.webflux.model.dto.MFALoginRequest;
import com.webflux.model.dto.MFASignupResponse;
import com.webflux.model.dto.SignupRequest;
import com.webflux.model.dto.SignupResponse;
import com.webflux.repository.MFAUserRepository;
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
    private final UserRepository userRepository;
    private final MFAUserRepository mfaUserRepository;

    public AuthServiceImpl(TokenManager tokenManager, TotpManager totpManager, UserRepository userRepository, MFAUserRepository mfaUserRepository) {
        this.tokenManager = tokenManager;
        this.totpManager = totpManager;
        this.userRepository = userRepository;
        this.mfaUserRepository = mfaUserRepository;
    }

    @Override
    public Mono<SignupResponse> signup(SignupRequest request) {
        String email = request.getEmail().trim();
        String password = request.getPassword();
        String salt = BCrypt.gensalt();
        String hash = BCrypt.hashpw(password, salt);
        return userRepository.findByEmail(email)
                .defaultIfEmpty(User.builder().email(email).hash(hash).salt(salt).build())
                .flatMap(result -> registerNewUser(email, password, result));
    }

    @Override
    public Mono<LoginResponse> login(LoginRequest request) {
        String email = request.getEmail();
        String password = request.getPassword();
        String code = request.getCode();
        Function<User, Mono<LoginResponse>> validateLoginOperation = document -> loginAttempt(document, password);
        return userRepository.findByEmail(email)
                .flatMap(validateLoginOperation)
                .switchIfEmpty(Mono.error(new RuntimeException(String.format("[%s] not registered", email))));
    }

    @Override
    public Mono<MFASignupResponse> signupMFA(SignupRequest request) {
        String email = request.getEmail().trim();
        return mfaUserRepository.findByEmail(email)
                .defaultIfEmpty(MFAUser.builder().build())
                .flatMap(entity -> {
                    if (StringUtils.isBlank(entity.getUserId())) {
                        log.info("Signing up new email: {}", email);
                        String password = request.getPassword();
                        String salt = BCrypt.gensalt();
                        String hash = BCrypt.hashpw(password, salt);
                        String secret = totpManager.generateSecret();
                        MFAUser newMfaUser = MFAUser.builder().email(email).hash(hash).secretKey(secret).salt(salt).build();
                        return mfaUserRepository.save(newMfaUser)
                                .flatMap(newUser -> Mono.just(MFASignupResponse.builder().userId(newUser.getUserId())
                                        .secretKey(secret).build()));
                    } else {
                        log.error("Email [{}] already signed", email);
                        return Mono.error(new AlreadyExistsException(String.format("Email '%s' is already signed", email)));
                    }
                });
    }

    @Override
    public Mono<LoginResponse> loginMFA(MFALoginRequest request) {
        String email = request.getEmail();
        return mfaUserRepository.findByEmail(email)
                .defaultIfEmpty(MFAUser.builder().build())
                .flatMap(entity -> {
                    if (StringUtils.isBlank(entity.getUserId())) {
                        log.error("Email [{}] was not signed up", email);
                        return Mono.error(new LoginDeniedException(String.format("Email %s not signed up", email)));
                    } else {
                        String password = request.getPassword();
                        String code = request.getCode();
                        String hash = entity.getHash();
                        String salt = entity.getSalt();
                        String secret = entity.getSecretKey();
                        if (BCrypt.hashpw(password, salt).equals(hash)
                                && secret.equals(code)) {
                            log.info("Email [{}] was successfully signed", email);
                            String userId = entity.getUserId();
                            return Mono.just(LoginResponse.builder().userId(userId).token(tokenManager.issueToken(userId)).build());
                        } else {
                            log.error("Login finished with failure for email: [{}]", email);
                            String errorMsg = String.format("The signed up %s could not be logged in", email);
                            return Mono.error(new LoginDeniedException(errorMsg));
                        }
                    }
                });
    }

    @Override
    public Mono<String> parseToken(String token) {
        return tokenManager.parse(token);
    }

    private Mono<SignupResponse> registerNewUser(String email, String password, User result) {
        if (StringUtils.isBlank(result.getUserId())) {
            log.info("Registering new user identified by email: {}", email);
            return userRepository.save(result).flatMap(newDoc -> {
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
