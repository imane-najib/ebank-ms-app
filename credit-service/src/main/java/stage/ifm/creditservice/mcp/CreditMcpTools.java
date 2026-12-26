
package stage.ifm.creditservice.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import stage.ifm.creditservice.dtos.CreateCreditRequest;
import stage.ifm.creditservice.dtos.CreditResponse;
import stage.ifm.creditservice.enums.CreditChannel;
import stage.ifm.creditservice.service.CreditRequestService;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CreditMcpTools {

    private final CreditRequestService creditRequestService;

    public CreditMcpTools(
            CreditRequestService creditRequestService
    ) {
        this.creditRequestService = creditRequestService;
    }

    private String requireCustomerId(String customerId) {

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire."
            );
        }

        return customerId.trim();
    }

    @McpTool(
            name = "createCreditRequest",
            description = """
                    Crée une demande de crédit dans Credit Service.

                    ATTENTION :
                    Cet outil effectue une véritable création en base
                    de données et publie un événement Kafka.

                    Conditions obligatoires :
                    - Le client doit avoir fourni le montant.
                    - Le client doit avoir fourni la durée.
                    - Le client doit avoir confirmé explicitement
                      le récapitulatif complet.

                    Ne jamais appeler cet outil avant confirmation.
                    Ne jamais appeler cet outil deux fois pour
                    la même demande.

                    Le customerId est fourni et contrôlé par le backend.
                    """
    )
    public CreditResponse createCreditRequest(

            @McpToolParam(
                    description = "Montant du crédit en DH",
                    required = true
            )
            BigDecimal amount,

            @McpToolParam(
                    description = "Durée du crédit en mois",
                    required = true
            )
            Integer durationMonths,

            @McpToolParam(
                    description = "Identifiant client E-Bank fourni par le backend",
                    required = true
            )
            String customerId
    ) {

        String trustedCustomerId =
                requireCustomerId(customerId);

        CreateCreditRequest request =
                CreateCreditRequest.builder()
                        .amount(amount)
                        .durationMonths(durationMonths)
                        .build();

        return creditRequestService.createRequest(
                request,
                trustedCustomerId,
                CreditChannel.TELEGRAM
        );
    }

    @McpTool(
            name = "getMyCreditRequests",
            description = """
                    Consulte les demandes de crédit du client courant.
                    Le customerId est injecté par le backend.
                    """
    )
    public List<CreditResponse> getMyCreditRequests(

            @McpToolParam(
                    description = "Identifiant client E-Bank fourni par le backend",
                    required = true
            )
            String customerId
    ) {

        String trustedCustomerId =
                requireCustomerId(customerId);

        return creditRequestService.getMyRequests(
                trustedCustomerId
        );
    }

    @McpTool(
            name = "getMyCreditRequestByReference",
            description = """
                    Consulte une demande de crédit appartenant au client
                    courant à partir de sa référence.
                    Le customerId est injecté par le backend.
                    """
    )
    public CreditResponse getMyCreditRequestByReference(

            @McpToolParam(
                    description = "Référence de la demande de crédit",
                    required = true
            )
            String reference,

            @McpToolParam(
                    description = "Identifiant client E-Bank fourni par le backend",
                    required = true
            )
            String customerId
    ) {

        String trustedCustomerId =
                requireCustomerId(customerId);

        return creditRequestService.getMyRequest(
                reference,
                trustedCustomerId
        );
    }
}
