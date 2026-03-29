package com.jclaw.channel;

public class TelegramChannelMessageReceiveEvent extends ChannelMessageReceivedEvent {
    private final long chatId;
    private final int messageThreadId;

    public TelegramChannelMessageReceiveEvent(String channel, String message, long chatId, Integer messageThreadId) {
        super(channel, message);
        this.messageThreadId = messageThreadId;
        this.chatId = chatId;
    }

    public long getChatId() {
        return chatId;
    }

    public int getMessageThreadId() {
        return messageThreadId;
    }
}
