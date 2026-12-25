package stage.ifm.ebankbot.telegramlink.dto;



public record TelegramLinkStatus(
        boolean linked,
        String clientId,
        Long telegramUserId,
        String message
) {
}

