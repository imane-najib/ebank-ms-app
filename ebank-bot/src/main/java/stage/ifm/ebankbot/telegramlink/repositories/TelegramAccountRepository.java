package stage.ifm.ebankbot.telegramlink.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import stage.ifm.ebankbot.telegramlink.entities.TelegramAccount;

import java.util.Optional;

public interface TelegramAccountRepository extends JpaRepository<TelegramAccount, Long> {

    Optional<TelegramAccount> findByClientId(String clientId);

    Optional<TelegramAccount> findByTelegramUserId(Long telegramUserId);

    boolean existsByClientId(String clientId);

    boolean existsByTelegramUserId(Long telegramUserId);
}

