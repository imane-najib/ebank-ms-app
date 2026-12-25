package stage.ifm.ebankbot.telegramlink.entities;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "telegram_accounts",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "telegramUserId"),
                @UniqueConstraint(columnNames = "clientId")
        }
)
public class TelegramAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String clientId;

    @Column(nullable = false, unique = true)
    private Long telegramUserId;

    @Column(nullable = false)
    private Long telegramChatId;

    @Column(nullable = false)
    private LocalDateTime linkedAt;

    public TelegramAccount() {
    }

    public TelegramAccount(
            String clientId,
            Long telegramUserId,
            Long telegramChatId
    ) {
        this.clientId = clientId;
        this.telegramUserId = telegramUserId;
        this.telegramChatId = telegramChatId;
        this.linkedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getClientId() {
        return clientId;
    }

    public Long getTelegramUserId() {
        return telegramUserId;
    }

    public Long getTelegramChatId() {
        return telegramChatId;
    }

    public LocalDateTime getLinkedAt() {
        return linkedAt;
    }
}
