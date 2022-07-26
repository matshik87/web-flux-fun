package org.reflux.bookstore.service;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.document.Account;
import org.reflux.bookstore.repository.AccountRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Mono<Account> save(Account account) {
        log.debug("saving account");
        return accountRepository.save(account);
    }

    @Override
    public Mono<Account> getAccount(String username) {
        log.debug("Retrieving account by username: {}", username);
        return accountRepository.findByUsername(username);
    }

    @Override
    public Mono<Account> getAccountLight(String username) {
        log.debug("Retrieving light account by username: {}", username);
        return accountRepository.findLightByUsername(username);
    }
}
