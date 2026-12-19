package stage.ifm.creditservice.dtos;


import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CreditDashboardResponse {

    private long pendingCount;

    private long acceptedCount;

    private long rejectedCount;

    private long totalCount;

    private BigDecimal averageProcessingHours;

    private LocalDate from;

    private LocalDate to;
}
