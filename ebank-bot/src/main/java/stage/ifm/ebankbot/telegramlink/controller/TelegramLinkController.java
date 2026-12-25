package stage.ifm.ebankbot.telegramlink.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import stage.ifm.ebankbot.telegramlink.dto.LinkCodeResponse;
import stage.ifm.ebankbot.telegramlink.dto.TelegramLinkStatus;
import stage.ifm.ebankbot.telegramlink.service.TelegramLinkService;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/telegram")
@CrossOrigin(origins = "http://localhost:4200")
public class TelegramLinkController {

    private final TelegramLinkService linkService;

    public TelegramLinkController(TelegramLinkService linkService) {
        this.linkService = linkService;
    }

    @PostMapping("/link-code")
    public ResponseEntity<?> generateCode(
            @RequestHeader("X-User-Id") String clientId
    ) {
        try {
            String code = linkService.generateCode(clientId);

            return ResponseEntity.ok(
                    new LinkCodeResponse(
                            code,
                            "@EbankBot",
                            LocalDateTime.now().plusMinutes(5),
                            "Code généré avec succès."
                    )
            );

        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    @GetMapping("/status")
    public ResponseEntity<TelegramLinkStatus> getStatus(
            @RequestHeader("X-User-Id") String clientId
    ) {

        return ResponseEntity.ok(
                new TelegramLinkStatus(
                        linkService.isLinked(clientId),
                        clientId,
                        linkService.findByClientId(clientId)
                                .map(a -> a.getTelegramUserId())
                                .orElse(null),
                        linkService.isLinked(clientId)
                                ? "Compte Telegram associé."
                                : "Aucun compte Telegram associé."
                )
        );
    }
}

