package stage.ifm.creditservice.dtos;


import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCreditRequest {

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(
            value = "0.01",
            message = "Le montant doit être supérieur à zéro"
    )
    @Digits(
            integer = 17,
            fraction = 2,
            message = "Le montant accepte au maximum deux décimales"
    )
    private BigDecimal amount;

    @NotNull(message = "La durée est obligatoire")
    @Positive(message = "La durée doit être positive")
    private Integer durationMonths;
}