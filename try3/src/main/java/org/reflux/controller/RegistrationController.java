package org.reflux.controller;

import lombok.extern.slf4j.Slf4j;
import org.reflux.bookstore.document.Account;
import org.reflux.bookstore.service.AccountService;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import reactor.core.publisher.Mono;

import javax.validation.Valid;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Controller
@RequestMapping("/customer/register")
public class RegistrationController {
    private final AccountService accountService;

    public RegistrationController(AccountService accountService) {
        this.accountService = accountService;
    }

    @ModelAttribute("countries")
    public Map<String, String> countries(Locale currentLocale) {
        var countries = new TreeMap<String, String>();
        for (var locale : Locale.getAvailableLocales()) {
            countries.put(locale.getCountry(), locale.getDisplayCountry(currentLocale));
        }
        return countries;
    }

    @GetMapping
    @ModelAttribute
    public Account register(Locale currentLocale) {
        var account = new Account();
        account.getAddress().setCountry(currentLocale.getCountry());
        return account;
    }

    @RequestMapping(method = {RequestMethod.POST, RequestMethod.PUT})
    public String handleRegistration(@Valid @ModelAttribute Account account, BindingResult result) {
        if (result.hasErrors()) {
            return "customer/register";
        }
        this.accountService.save(account).doOnNext(acc -> log.debug("Account saved"))
                .then(Mono.empty()).subscribe();
        return "redirect:/login";
    }
}
