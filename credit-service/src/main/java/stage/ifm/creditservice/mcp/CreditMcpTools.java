package stage.ifm.creditservice.mcp;


import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${credit.mcp.dev-customer-id:}")
    private String devCustomerId;

    public CreditMcpTools(CreditRequestService creditRequestService) {
        this.creditRequestService = creditRequestService;
    }


    private String requireCustomerId() {

        if (devCustomerId == null || devCustomerId.isBlank()) {
            throw new IllegalStateException(
                    "L'identifiant client MCP n'est pas configuré."
            );
        }

        return devCustomerId.trim();
    }


    @McpTool(
            name = "createCreditRequest",
            description = """
                        Crée une demande de crédit dans Credit Service.
                    
                        ATTENTION :
                        Cet outil effectue une véritable création en base de données
                        et publie un événement Kafka.
                    
                        Conditions obligatoires :
                        - Le client doit avoir fourni le montant.
                        - Le client doit avoir fourni la durée.
                        - Le client doit avoir confirmé explicitement
                          le récapitulatif complet.
                    
                        Ne jamais appeler cet outil pour préparer un récapitulatif.
                        Ne jamais appeler cet outil deux fois pour la même demande.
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
            Integer durationMonths
    ) {

        String customerId = requireCustomerId();

        CreateCreditRequest request = CreateCreditRequest.builder()
                .amount(amount)
                .durationMonths(durationMonths)
                .build();

        return creditRequestService.createRequest(
                request,
                customerId,
                CreditChannel.TELEGRAM
        );
    }


    @McpTool(
            name = "getMyCreditRequests",
            description = """
                    Consulte les demandes de crédit du client de test configuré
                    côté serveur. Ne retourne pas les demandes d'autres clients.
                    """,
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true
            )
    )
    public List<CreditResponse> getMyCreditRequests() {

        String customerId = requireCustomerId();

        return creditRequestService.getMyRequests(customerId);
    }


    @McpTool(
            name = "getMyCreditRequestByReference",
            description = """
                    Consulte une demande de crédit du client configuré
                    à partir de sa référence.
                    """,
            annotations = @McpTool.McpAnnotations(
                    readOnlyHint = true
            )
    )
    public CreditResponse getMyCreditRequestByReference(

            @McpToolParam(
                    description = "Référence de la demande de crédit",
                    required = true
            )
            String reference
    ) {

        String customerId = requireCustomerId();

        return creditRequestService.getMyRequest(
                reference,
                customerId
        );
    }
}
