package stage.ifm.ebankbot.telegramlink.dto;



import java.time.LocalDateTime;

public record LinkCodeResponse(
        String code,
        String telegramUsername,
        LocalDateTime expiresAt,
        String message
) {
}

