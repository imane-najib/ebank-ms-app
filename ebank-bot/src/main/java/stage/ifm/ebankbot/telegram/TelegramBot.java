
package stage.ifm.ebankbot.telegram;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;

import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import stage.ifm.ebankbot.telegramlink.service.TelegramLinkService;
import stage.ifm.ebankbot.agents.EbankAIAgent;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger log =
            LoggerFactory.getLogger(TelegramBot.class);

    private final String telegramBotToken;

    private final EbankAIAgent aiAgent;

    private final TelegramLinkService telegramLinkService;

    public TelegramBot(
            @Value("${telegram.token}") String telegramBotToken,
            EbankAIAgent aiAgent,
            TelegramLinkService telegramLinkService
    ) {

        super(telegramBotToken);

        this.telegramBotToken = telegramBotToken;

        this.aiAgent = aiAgent;

        this.telegramLinkService = telegramLinkService;
    }

    @Override
    public String getBotUsername() {

        return "EbankBot";
    }

    @PostConstruct
    public void registerTelegramBot() {

        try {

            TelegramBotsApi telegramBotsApi =
                    new TelegramBotsApi(DefaultBotSession.class);

            telegramBotsApi.registerBot(this);

            log.info("Telegram Bot registered successfully.");

        } catch (TelegramApiException e) {

            log.error("Error registering Telegram Bot", e);

            throw new RuntimeException(
                    "Unable to register Telegram Bot",
                    e
            );
        }
    }
    @Override
    public void onUpdateReceived(Update update) {

        try {

            if (!update.hasMessage()
                    || !update.getMessage().hasText()) {

                return;
            }

            String messageText =
                    update.getMessage().getText().trim();

            Long chatId =
                    update.getMessage().getChatId();

            Long telegramUserId =
                    update.getMessage().getFrom().getId();

            /*
             * 1. Traiter /start CODE avant toute vérification
             * de l'association.
             */
            if (messageText.startsWith("/start ")) {

                handleLinking(
                        messageText,
                        chatId,
                        telegramUserId
                );

                return;
            }

            /*
             * 2. Commande /start sans code.
             */
            if (messageText.equals("/start")) {

                sendText(
                        chatId,
                        """
                        Bienvenue sur E-Bank Assistant !

                        Pour associer votre compte :
                        1. Connectez-vous à votre espace E-Bank.
                        2. Générez un code d'association Telegram.
                        3. Envoyez-moi /start suivi de ce code.

                        Exemple :
                        /start 12345678
                        """
                );

                return;
            }

            /*
             * 3. Commande /help.
             */
            if (messageText.equals("/help")) {

                sendText(
                        chatId,
                        """
                        Commandes disponibles :

                        /start : démarrer le chatbot
                        /help : afficher cette aide

                        Vous pouvez aussi poser vos questions
                        directement en langage naturel.

                        Pour utiliser les services bancaires,
                        votre compte E-Bank doit être associé.
                        """
                );

                return;
            }

            /*
             * 4. Récupérer l'identité du client associé.
             */
            String customerId;

            try {

                customerId =
                        telegramLinkService.getCustomerIdByTelegramId(
                                telegramUserId
                        );

            } catch (Exception e) {

                sendText(
                        chatId,
                        """
                        Votre compte Telegram n'est pas associé
                        à un compte E-Bank.

                        Connectez-vous à votre espace E-Bank,
                        générez un code d'association puis envoyez :

                        /start VOTRE_CODE
                        """
                );

                return;
            }

            /*
             * 5. Conversation propre à chaque utilisateur.
             */
            String conversationId =
                    "telegram-v2-" + telegramUserId;

            sendTyping(chatId);

            /*
             * 6. Transmettre le customerId réel à l'agent.
             */
            String answer = aiAgent.chatOpenai(
                    messageText,
                    conversationId,
                    customerId
            );

            if (answer == null || answer.isBlank()) {

                answer =
                        "Je n'ai pas pu générer une réponse. "
                                + "Veuillez reformuler votre question.";
            }

            sendText(chatId, answer);

        } catch (Exception e) {

            log.error(
                    "Error while processing Telegram message",
                    e
            );

            try {

                if (update.hasMessage()) {

                    sendText(
                            update.getMessage().getChatId(),
                            """
                            Une erreur est survenue pendant le traitement
                            de votre demande.

                            Veuillez réessayer dans quelques instants.
                            """
                    );
                }

            } catch (Exception sendException) {

                log.error(
                        "Unable to send Telegram error message",
                        sendException
                );
            }
        }
    }

    /*
     * Association du compte Telegram.
     */
    private void handleLinking(
            String messageText,
            Long chatId,
            Long telegramUserId
    ) {

        String code =
                messageText.substring(7).trim();

        if (code.isBlank()) {

            sendText(
                    chatId,
                    "Veuillez fournir un code d'association valide."
            );

            return;
        }

        try {

            var account =
                    telegramLinkService.linkTelegramAccount(
                            code,
                            telegramUserId,
                            chatId
                    );

            sendText(
                    chatId,
                    """
                    Votre compte Telegram a été associé avec succès !

                    Compte E-Bank : %s

                    Vous pouvez maintenant utiliser E-Bank Assistant.
                    """.formatted(account.getClientId())
            );

        } catch (Exception e) {

            log.warn(
                    "Telegram linking failed: {}",
                    e.getMessage()
            );

            sendText(
                    chatId,
                    "Association impossible : " + e.getMessage()
            );
        }
    }

    private void sendTyping(Long chatId) {

        SendChatAction action = new SendChatAction();

        action.setChatId(chatId.toString());

        action.setAction(ActionType.TYPING);

        try {

            execute(action);

        } catch (TelegramApiException e) {

            log.error(
                    "Unable to send typing action",
                    e
            );
        }
    }

    private void sendText(Long chatId, String text) {

        SendMessage message = new SendMessage();

        message.setChatId(chatId.toString());

        message.setText(text);

        try {

            execute(message);

        } catch (TelegramApiException e) {

            log.error(
                    "Unable to send Telegram message",
                    e
            );
        }
    }
}
