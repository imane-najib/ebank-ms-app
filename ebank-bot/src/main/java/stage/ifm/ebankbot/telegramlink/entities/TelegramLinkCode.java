package stage.ifm.ebankbot.telegramlink.entities;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "telegram_link_codes")
public class TelegramLinkCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String clientId;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    public TelegramLinkCode() {
    }

    public TelegramLinkCode(
            String code,
            String clientId,
            LocalDateTime expiresAt
    ) {
        this.code = code;
        this.clientId = clientId;
        this.expiresAt = expiresAt;
        this.used = false;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getClientId() {
        return clientId;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }
}

