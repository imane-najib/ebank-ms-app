package stage.ifm.ebankbot.telegramlink.service;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import stage.ifm.ebankbot.telegramlink.entities.TelegramAccount;
import stage.ifm.ebankbot.telegramlink.entities.TelegramLinkCode;
import stage.ifm.ebankbot.telegramlink.repositories.TelegramAccountRepository;
import stage.ifm.ebankbot.telegramlink.repositories.TelegramLinkCodeRepository;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TelegramLinkService {

    private final TelegramAccountRepository accountRepository;
    private final TelegramLinkCodeRepository codeRepository;

    private final SecureRandom random = new SecureRandom();

    public TelegramLinkService(
            TelegramAccountRepository accountRepository,
            TelegramLinkCodeRepository codeRepository
    ) {
        this.accountRepository = accountRepository;
        this.codeRepository = codeRepository;
    }

    @Transactional
    public String generateCode(String clientId) {

        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Client ID invalide.");
        }

        if (accountRepository.existsByClientId(clientId)) {
            throw new IllegalStateException(
                    "Ce compte possède déjà une association Telegram."
            );
        }


        codeRepository.deleteAll(
                codeRepository.findAll().stream()
                        .filter(c -> c.getClientId().equals(clientId))
                        .toList()
        );

        String code;

        do {
            code = String.format("%08d", random.nextInt(100_000_000));
        } while (codeRepository.findByCode(code).isPresent());

        TelegramLinkCode linkCode = new TelegramLinkCode(
                code,
                clientId,
                LocalDateTime.now().plusMinutes(5)
        );

        codeRepository.save(linkCode);

        return code;
    }

    @Transactional
    public TelegramAccount linkTelegramAccount(
            String code,
            Long telegramUserId,
            Long telegramChatId
    ) {

        TelegramLinkCode linkCode = codeRepository.findByCode(code)
                .orElseThrow(() ->
                        new IllegalArgumentException("Code invalide.")
                );

        if (linkCode.isUsed()) {
            throw new IllegalStateException("Ce code a déjà été utilisé.");
        }

        if (LocalDateTime.now().isAfter(linkCode.getExpiresAt())) {
            throw new IllegalStateException("Ce code a expiré.");
        }

        if (accountRepository.existsByClientId(linkCode.getClientId())) {
            throw new IllegalStateException(
                    "Ce compte E-Bank est déjà associé."
            );
        }

        if (accountRepository.existsByTelegramUserId(telegramUserId)) {
            throw new IllegalStateException(
                    "Ce compte Telegram est déjà associé à un compte E-Bank."
            );
        }

        TelegramAccount account = new TelegramAccount(
                linkCode.getClientId(),
                telegramUserId,
                telegramChatId
        );

        accountRepository.save(account);

        linkCode.setUsed(true);
        codeRepository.save(linkCode);

        return account;
    }

    public Optional<TelegramAccount> findByTelegramUserId(
            Long telegramUserId
    ) {
        return accountRepository.findByTelegramUserId(telegramUserId);
    }

    public Optional<TelegramAccount> findByClientId(String clientId) {
        return accountRepository.findByClientId(clientId);
    }
    public String getCustomerIdByTelegramId(Long telegramUserId) {

        TelegramAccount account = accountRepository
                .findByTelegramUserId(telegramUserId)
                .orElseThrow(() -> new IllegalStateException(
                        "Ce compte Telegram n'est pas associé à un compte E-Bank."
                ));

        return account.getClientId();
    }

    public boolean isLinked(String clientId) {
        return accountRepository.existsByClientId(clientId);
    }
    @Transactional
    public void unlinkTelegramAccount(String clientId) {

        TelegramAccount account = accountRepository
                .findByClientId(clientId)
                .orElseThrow(() -> new IllegalStateException(
                        "Aucun compte Telegram n'est associé à ce compte E-Bank."
                ));

        accountRepository.delete(account);

        System.out.println("Compte Telegram dissocié du client {} " +clientId);
    }
}

