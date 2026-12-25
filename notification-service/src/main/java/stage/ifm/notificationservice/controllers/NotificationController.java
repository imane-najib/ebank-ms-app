package stage.ifm.notificationservice.controllers;


import stage.ifm.notificationservice.dto.NotificationResponse;
import stage.ifm.notificationservice.services.NotificationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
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
            @RequestHeader("X-User-Id") String customerId
    ) {
        return ResponseEntity.ok(
                notificationService.getMyNotifications(customerId)
        );
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(
            @RequestHeader("X-User-Id") String customerId
    ) {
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
            @RequestHeader("X-User-Id") String customerId
    ) {
        return ResponseEntity.ok(
                notificationService.markAsRead(id, customerId)
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Map<String, Integer>> markAllAsRead(
            @RequestHeader("X-User-Id") String customerId
    ) {
        int count = notificationService.markAllAsRead(customerId);

        return ResponseEntity.ok(
                Map.of("updatedCount", count)
        );
    }
}
