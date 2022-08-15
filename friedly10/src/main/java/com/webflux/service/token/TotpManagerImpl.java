package com.webflux.service.token;

import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import org.springframework.stereotype.Service;

@Service
public class TotpManagerImpl implements TotpManager {
    @Override
    public String generateSecret() {
        return new DefaultSecretGenerator().generate();
    }

    @Override
    public boolean validateCode(String code, String secret) {
        SystemTimeProvider systemTimeProvider = new SystemTimeProvider();
        DefaultCodeGenerator codeGenerator = new DefaultCodeGenerator();
        DefaultCodeVerifier codeVerifier = new DefaultCodeVerifier(codeGenerator, systemTimeProvider);
        return codeVerifier.isValidCode(secret, code);
    }
}
