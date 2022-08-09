package com.webflux.service.token;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.webflux.service.auth.InvalidTokenException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class TokenManagerImpl implements TokenManager {
    private final RSAKey key;

    public TokenManagerImpl() throws JOSEException {
        this.key = new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
    }

    @Override
    public String issueToken(String userId) {
        try {
            JWSSigner signer = new RSASSASigner(key);
            JWTClaimsSet cs = new JWTClaimsSet.Builder().subject(userId).build();
            SignedJWT signedJWT = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(key.getKeyID()).build(), cs);
            signedJWT.sign(signer);
            return signedJWT.serialize();

        } catch (Exception ex) {

            return null;

        }
    }

    @Override
    public Mono<String> parse(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            JWSVerifier verifier = new RSASSAVerifier(key.toRSAPublicKey());
            boolean success = signedJWT.verify(verifier);
            if (success) {
                String userId = signedJWT.getJWTClaimsSet().getSubject();
                return Mono.just(userId);
            } else {
                return Mono.error(InvalidTokenException::new);
            }
        } catch (Exception ex) {
            return Mono.error(InvalidTokenException::new);
        }
    }
}
