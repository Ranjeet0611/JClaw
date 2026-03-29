package com.jclaw.channel;

import com.jclaw.agent.Agent;
import com.jclaw.exception.FailedToSendMessageException;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import static java.util.Optional.ofNullable;

public class TelegramChannel implements Channel, SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {
    private String botToken;
    private String allowedUsername;
    private TelegramClient telegramClient;
    private Agent agent;
    private ChannelRegistry channelRegistry;
    private Long chatId;
    private Integer messageThreadId;

    public TelegramChannel(String botToken, String allowedUsername, Agent agent, ChannelRegistry channelRegistry) {
        this(botToken, allowedUsername, new OkHttpTelegramClient(botToken), agent, channelRegistry);
    }

    TelegramChannel(String botToken, String allowedUsername, TelegramClient telegramClient, Agent agent, ChannelRegistry channelRegistry) {
        this.botToken = botToken;
        this.allowedUsername = normalizeUsername(allowedUsername);
        this.telegramClient = telegramClient;
        this.agent = agent;
        this.channelRegistry = channelRegistry;
        channelRegistry.registerChannel(this);
    }

    @Override
    public void sendMessage(String message) {

    }

    @Override
    public String getName() {
        return "telegram";
    }

    @Override
    public String getBotToken() {
        return this.botToken;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!(update.hasMessage() && update.getMessage().hasText())) return;
        Message message = update.getMessage();
        String userName = message.getFrom().getUserName();
        if (!isUsernameAllowed(userName)) {
            sendMessage("Sorry, you are not authorized to use this bot.");
        }
        this.chatId = message.getChatId();
        this.messageThreadId = message.getMessageThreadId();
        channelRegistry.publishMessageReceivedEvent(new TelegramChannelMessageReceiveEvent(getName(), message.getText(), chatId, messageThreadId));
        String response = agent.respondTo(getConversationId(this.chatId, this.messageThreadId), message.getText());
        sendMessage(this.chatId, this.messageThreadId, response);
    }

    private void sendMessage(Long chatId, Integer messageThreadId, String response) {
        try {
            SendMessage message = SendMessage.builder().messageThreadId(messageThreadId).chatId(chatId).text(response).build();
            telegramClient.execute(message);
        } catch (Exception e) {
            throw new FailedToSendMessageException("Failed to send message to Telegram chatId " + chatId + " threadId " + messageThreadId);
        }
    }

    private static String normalizeUsername(String userName) {
        if (userName == null) {
            return null;
        }

        String normalizedUserName = userName.trim();
        if (normalizedUserName.startsWith("@")) {
            normalizedUserName = normalizedUserName.substring(1);
        }

        return normalizedUserName.isBlank() ? null : normalizedUserName;
    }

    boolean isUsernameAllowed(String userName) {
        if (allowedUsername == null) {
            return true;
        }
        return allowedUsername.equalsIgnoreCase(normalizeUsername(userName));
    }

    private String getConversationId(Long chatId, Integer messageThreadId) {
        return "telegram-" + chatId + ofNullable(messageThreadId).map(i -> "-" + i).orElse("");
    }
}
