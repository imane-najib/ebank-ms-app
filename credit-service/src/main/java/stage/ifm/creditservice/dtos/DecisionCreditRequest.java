package stage.ifm.creditservice.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Data;

import stage.ifm.creditservice.enums.CreditStatus;

@Data
public class DecisionCreditRequest {

    @NotNull(message = "La décision est obligatoire")
    private CreditStatus status;

    @Size(
            max = 1000,
            message = "Le motif ne doit pas dépasser 1000 caractères"
    )
    private String reason;
}
