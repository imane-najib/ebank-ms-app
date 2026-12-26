package stage.ifm.ebankbot.telegramlink.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import stage.ifm.ebankbot.telegramlink.dto.TelegramLinkStatus;
import stage.ifm.ebankbot.telegramlink.service.TelegramLinkService;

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
    public Map<String, String> generateLinkCode(
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getClaimAsString("customer_id");

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalStateException(
                    "Le JWT ne contient pas le claim customer_id."
            );
        }

        String code = linkService.generateCode(customerId);

        return Map.of(
                "code", code,
                "message", "Code d'association généré avec succès."
        );
    }


    @GetMapping("/status")
    public ResponseEntity<TelegramLinkStatus> getStatus(
            @AuthenticationPrincipal Jwt jwt
    ) {

        String clientId = requireCustomerId(jwt);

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

    private String requireCustomerId(Jwt jwt) {

        String customerId =
                jwt.getClaimAsString("customer_id");

        if (customerId == null || customerId.isBlank()) {
            throw new AccessDeniedException(
                    "Le claim customer_id est absent du token."
            );
        }

        return customerId;
    }
    @DeleteMapping("/unlink")
    public ResponseEntity<?> unlinkTelegramAccount(
            @AuthenticationPrincipal Jwt jwt) {

        String customerId = jwt.getClaimAsString("customer_id");

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Identifiant client absent du token.");
        }

        try {
            linkService.unlinkTelegramAccount(customerId);

            return ResponseEntity.ok(
                    "Compte Telegram dissocié avec succès."
            );

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}