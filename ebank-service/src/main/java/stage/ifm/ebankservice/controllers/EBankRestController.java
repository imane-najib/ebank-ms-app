package stage.ifm.ebankservice.controllers;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import stage.ifm.ebankservice.entities.BankAccount;
import stage.ifm.ebankservice.services.EbankService;

import java.util.List;
import java.util.Objects;

@RestController
public class EBankRestController {

    private final EbankService ebankService;

    public EBankRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAllBankAccount(
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {

        if (hasAdvisorRole(authentication)) {
            return ebankService.getAllBankAccount();
        }

        Long customerId = getCustomerId(jwt);

        return ebankService.getBankAccountsByCustomerId(
                customerId
        );
    }

    @GetMapping("/accounts/{id}")
    public BankAccount getBankAccountById(
            @PathVariable String id,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {

        BankAccount account =
                ebankService.getBankAccountById(id);

        if (!hasAdvisorRole(authentication)) {

            Long customerId = getCustomerId(jwt);

            if (!Objects.equals(
                    account.getCustomerId(),
                    customerId
            )) {
                throw new AccessDeniedException(
                        "Vous ne pouvez pas consulter ce compte."
                );
            }
        }

        return account;
    }

    @PostMapping("/accounts")
    public BankAccount save(
            @RequestBody BankAccount bankAccount
    ) {
        return ebankService.save(bankAccount);
    }

    private boolean hasAdvisorRole(
            Authentication authentication
    ) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ADVISOR")
                                || authority.getAuthority().equals("ADMIN")
                );
    }

    private Long getCustomerId(Jwt jwt) {

        String customerId =
                jwt.getClaimAsString("customer_id");

        if (customerId == null || customerId.isBlank()) {
            throw new AccessDeniedException(
                    "Le claim customer_id est absent du token."
            );
        }

        try {
            return Long.valueOf(customerId);
        } catch (NumberFormatException e) {
            throw new AccessDeniedException(
                    "Le customer_id doit être numérique."
            );
        }
    }
}