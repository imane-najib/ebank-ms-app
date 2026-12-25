package stage.ifm.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;

import java.util.Map;

@Service
public class EbankAIAgent {

    private final ChatClient chatClient;


    private OpenAiChatOptions groqOptions() {

        return OpenAiChatOptions.builder()


                .model("openai/gpt-oss-20b")


                .extraBody(Map.of(
                        "include_reasoning", false
                ))


                .replayReasoningContent(false)

                .build();
    }

    public EbankAIAgent(
            ChatClient.Builder chatClientBuilder,
            ChatMemory chatMemory,
            ToolCallbackProvider toolCallbackProvider
    ) {

        this.chatClient = chatClientBuilder

                .defaultSystem("""
                Vous êtes E-Bank Assistant, un assistant bancaire utilisant les outils MCP.
                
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
                   uniquement après la confirmation explicite du client.
                
                6. Après la création, utilisez exclusivement la réponse
                   réelle de l'outil MCP pour communiquer :
                   - La référence.
                   - Le montant.
                   - La durée.
                   - Le statut.
                   - La date de soumission.
                
                7. Après une création réussie, ne rappelez jamais
                   createCreditRequest pour la même demande.
                
                8. Si le client demande une modification avant confirmation,
                   actualisez le récapitulatif sans créer de demande.
                
                9. Si le client refuse ou annule avant confirmation,
                   n'appelez jamais l'outil de création.
                
                CONSULTATION DES CRÉDITS :
                
                - Pour consulter les demandes, utilisez getMyCreditRequests.
                - Ne créez jamais de demande pendant une consultation.
                - Affichez uniquement les données réellement retournées par MCP.
                
                SÉCURITÉ :
                
                - Ne fabriquez jamais une référence.
                - Ne prétendez jamais qu'une demande est créée sans réponse
                  positive du Credit Service.
                - Répondez toujours en français.
                """)

                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .defaultTools(toolCallbackProvider)
                .build();
    }



    public String chatGroq(String query) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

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

        return chatOpenai(query, "conversation-1");
    }

    public String chatOpenai(
            String query,
            String conversationId
    ) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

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

        return chatStreamOpenai(query, "conversation-1");
    }

    public Flux<String> chatStreamOpenai(
            String query,
            String conversationId
    ) {

        return chatClient.prompt(query)

                .options(groqOptions().mutate())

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