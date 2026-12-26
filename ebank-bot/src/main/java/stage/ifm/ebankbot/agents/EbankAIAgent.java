
package stage.ifm.ebankbot.agents;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.Map;

@Service
public class EbankAIAgent {

    private final ChatClient chatClient;

    private final ToolCallback[] mcpToolCallbacks;

    private final ObjectMapper objectMapper;

    public EbankAIAgent(
            ChatClient.Builder chatClientBuilder,
            ChatMemory chatMemory,
            ToolCallbackProvider toolCallbackProvider,
            ObjectMapper objectMapper
    ) {

        this.objectMapper = objectMapper;

        this.mcpToolCallbacks =
                toolCallbackProvider.getToolCallbacks();

        this.chatClient = chatClientBuilder

                .defaultSystem("""
                Vous êtes E-Bank Assistant, un assistant bancaire
                utilisant les outils MCP.

                RÈGLES OBLIGATOIRES POUR LES DEMANDES DE CRÉDIT :

                1. Lorsqu'un client demande un crédit, collectez :
                   - Le montant en DH.
                   - La durée en mois.

                2. Lorsque les deux informations sont disponibles,
                   présentez un récapitulatif au client.

                3. Demandez une confirmation explicite :
                   "Confirmez-vous la création de cette demande ?"

                4. NE JAMAIS appeler createCreditRequest :
                   - Après réception du montant.
                   - Après réception de la durée.
                   - Pendant la présentation du récapitulatif.
                   - Avant une confirmation explicite.

                5. Appelez createCreditRequest UNE SEULE FOIS,
                   uniquement après confirmation explicite.

                6. Après la création, utilisez exclusivement
                   la réponse réelle de l'outil MCP.

                7. Ne fabriquez jamais une référence.

                8. Pour consulter les demandes, utilisez :
                   - getMyCreditRequests
                   - getMyCreditRequestByReference

                9. Ne créez jamais de demande pendant une consultation.

                IDENTITÉ ET SÉCURITÉ :

                - Le backend détermine l'identité du client.
                - Ne demandez jamais au client son customerId.
                - N'inventez jamais un customerId.
                - Ne tentez jamais de modifier l'identité du client.
                - Utilisez les outils MCP pour les opérations bancaires.

                Répondez toujours en français.
                """)

                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )

                .build();
    }

    private OpenAiChatOptions groqOptions() {

        return OpenAiChatOptions.builder()

                .model("openai/gpt-oss-20b")

                .extraBody(Map.of(
                        "include_reasoning", false
                ))

                .replayReasoningContent(false)

                .build();
    }

    /*
     * Identifie les outils MCP de Credit Service.
     */
    private boolean isCreditTool(String toolName) {

        return toolName.endsWith("createCreditRequest")
                || toolName.endsWith("getMyCreditRequests")
                || toolName.endsWith("getMyCreditRequestByReference");
    }

    /*
     * Construit les callbacks propres à chaque requête.
     *
     * Pour les outils Credit :
     * le customerId fourni par TelegramBot remplace
     * systématiquement celui présent dans les arguments du LLM.
     *
     * Sans identité client, les outils Credit ne sont pas exposés.
     */
    private ToolCallback[] callbacksForCustomer(
            String customerId
    ) {

        return Arrays.stream(mcpToolCallbacks)

                .filter(callback -> {

                    String name =
                            callback.getToolDefinition().name();

                    return !isCreditTool(name)
                            || (customerId != null
                            && !customerId.isBlank());
                })

                .map(callback -> {

                    String toolName =
                            callback.getToolDefinition().name();

                    if (!isCreditTool(toolName)) {
                        return callback;
                    }

                    return wrapCreditTool(
                            callback,
                            customerId
                    );
                })

                .toArray(ToolCallback[]::new);
    }

    /*
     * Enveloppe un outil MCP Credit.
     *
     * Le modèle peut proposer un customerId dans son JSON,
     * mais cette valeur est toujours remplacée ici.
     */
    private ToolCallback wrapCreditTool(
            ToolCallback delegate,
            String trustedCustomerId
    ) {

        return new ToolCallback() {

            @Override
            public ToolDefinition getToolDefinition() {

                return delegate.getToolDefinition();
            }

            @Override
            public String call(String toolInput) {

                try {

                    ObjectNode arguments =
                            (ObjectNode) objectMapper.readTree(toolInput);

                    arguments.put(
                            "customerId",
                            trustedCustomerId
                    );

                    String securedInput =
                            objectMapper.writeValueAsString(arguments);

                    return delegate.call(securedInput);

                } catch (Exception e) {

                    throw new IllegalStateException(
                            "Impossible de transmettre l'identité client "
                                    + "à l'outil MCP.",
                            e
                    );
                }
            }
        };
    }

    /*
     * Chat Groq général.
     * Les outils Credit sont masqués car aucune identité client
     * n'est fournie par cette méthode.
     */
    public String chatGroq(String query) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

                .tools(callbacksForCustomer(null))

                .advisors(advisor ->
                        advisor.param(
                                ChatMemory.CONVERSATION_ID,
                                "7"
                        )
                )

                .call()
                .content();
    }

    public String chatOpenai(String query) {

        return chatOpenai(
                query,
                "conversation-1"
        );
    }

    /*
     * Chat sans identité client.
     */
    public String chatOpenai(
            String query,
            String conversationId
    ) {

        return chatOpenai(
                query,
                conversationId,
                null
        );
    }

    /*
     * Chat avec identité client authentifiée.
     * C'est cette méthode que TelegramBot doit appeler.
     */
    public String chatOpenai(
            String query,
            String conversationId,
            String customerId
    ) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

                .tools(
                        callbacksForCustomer(customerId)
                )

                .advisors(advisor ->
                        advisor.param(
                                ChatMemory.CONVERSATION_ID,
                                conversationId
                        )
                )

                .call()
                .content();
    }

    public Flux<String> chatStreamQroq(String query) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

                .tools(callbacksForCustomer(null))

                .advisors(advisor ->
                        advisor.param(
                                ChatMemory.CONVERSATION_ID,
                                "7"
                        )
                )

                .stream()
                .content();
    }

    public Flux<String> chatStreamOpenai(String query) {

        return chatStreamOpenai(
                query,
                "conversation-1"
        );
    }

    public Flux<String> chatStreamOpenai(
            String query,
            String conversationId
    ) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

                .tools(callbacksForCustomer(null))

                .advisors(advisor ->
                        advisor.param(
                                ChatMemory.CONVERSATION_ID,
                                conversationId
                        )
                )

                .stream()
                .content();
    }
}
