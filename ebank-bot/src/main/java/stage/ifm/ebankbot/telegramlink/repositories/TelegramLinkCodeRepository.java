package stage.ifm.ebankbot.telegramlink.repositories;



import org.springframework.data.jpa.repository.JpaRepository;
import stage.ifm.ebankbot.telegramlink.entities.TelegramLinkCode;

import java.util.Optional;

public interface TelegramLinkCodeRepository extends JpaRepository<TelegramLinkCode, Long> {

    Optional<TelegramLinkCode> findByCode(String code);
}

