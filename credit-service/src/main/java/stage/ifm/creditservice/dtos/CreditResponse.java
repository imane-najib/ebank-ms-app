package stage.ifm.creditservice.dtos;


import lombok.Builder;
import lombok.Data;

import stage.ifm.creditservice.enums.CreditChannel;
import stage.ifm.creditservice.enums.CreditStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CreditResponse {

    private Long id;

    private String reference;

    private BigDecimal amount;

    private Integer durationMonths;

    private String customerId;

    private CreditStatus status;

    private LocalDateTime submittedAt;

    private LocalDateTime decisionAt;

    private String decisionReason;

    private CreditChannel channel;
}
