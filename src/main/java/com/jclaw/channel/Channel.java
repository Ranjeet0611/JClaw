package com.jclaw.channel;

public interface Channel {
    void sendMessage(String message);
    String getName();
}
