package stage.ifm.notificationservice.controllers;

import stage.ifm.notificationservice.dto.NotificationResponse;
import stage.ifm.notificationservice.services.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/myNotification")
    public ResponseEntity<List<NotificationResponse>> getMyNotifications(
            @AuthenticationPrincipal Jwt jwt
    ) {

        String customerId = requireCustomerId(jwt);

        return ResponseEntity.ok(
                notificationService.getMyNotifications(customerId)
        );
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @AuthenticationPrincipal Jwt jwt
    ) {

        String customerId = requireCustomerId(jwt);

        return ResponseEntity.ok(
                Map.of(
                        "unreadCount",
                        notificationService.getUnreadCount(customerId)
                )
        );
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {

        String customerId = requireCustomerId(jwt);

        return ResponseEntity.ok(
                notificationService.markAsRead(id, customerId)
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllAsRead(
            @AuthenticationPrincipal Jwt jwt
    ) {

        String customerId = requireCustomerId(jwt);

        int count =
                notificationService.markAllAsRead(customerId);

        return ResponseEntity.ok(
                Map.of("updatedCount", count)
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
}